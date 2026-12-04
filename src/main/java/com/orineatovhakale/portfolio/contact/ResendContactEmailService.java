package com.orineatovhakale.portfolio.contact;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
@Profile("render")
public class ResendContactEmailService implements ContactEmailSender {

    private final RestClient restClient;
    private final String apiKey;
    private final String senderAddress;
    private final String notificationRecipient;

    public ResendContactEmailService(
            RestClient.Builder restClientBuilder,
            @Value("${portfolio.contact.resend-api-key:}") String apiKey,
            @Value("${portfolio.contact.sender-email:}") String senderAddress,
            @Value("${portfolio.contact.notification-recipient}") String notificationRecipient
    ) {
        this.restClient = restClientBuilder.baseUrl("https://api.resend.com").build();
        this.apiKey = apiKey;
        this.senderAddress = senderAddress;
        this.notificationRecipient = notificationRecipient;
    }

    @Override
    public void sendContactEmails(ContactRequest request) {
        if (apiKey.isBlank() || senderAddress.isBlank()) {
            throw new MailSendException(
                    "Resend is not configured. Set RESEND_API_KEY and CONTACT_SENDER_EMAIL."
            );
        }

        sendEmail(
                notificationRecipient,
                "New portfolio message from " + request.name(),
                request.email(),
                """
                        You received a new message through your portfolio contact form.

                        Name: %s
                        Email: %s

                        Message:
                        %s
                        """.formatted(request.name(), request.email(), request.message())
        );
        sendEmail(
                request.email(),
                "Thanks for reaching out",
                null,
                """
                        Hi %s,

                        Thanks for reaching out through my portfolio. I’ve received your message and will be in touch.

                        Orinea Tovhakale
                        """.formatted(request.name())
        );
    }

    private void sendEmail(String recipient, String subject, String replyTo, String text) {
        ResendEmail email = new ResendEmail(
                senderAddress,
                List.of(recipient),
                subject,
                replyTo,
                text
        );

        try {
            restClient.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(email)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new MailSendException("Resend email delivery failed.", exception);
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record ResendEmail(
            String from,
            List<String> to,
            String subject,
            @JsonProperty("reply_to") String replyTo,
            String text
    ) {
    }
}
