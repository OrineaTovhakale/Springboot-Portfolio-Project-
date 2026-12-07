package com.orineatovhakale.portfolio.contact;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

class ResendContactEmailServiceTest {

    @Test
    void sendsNotificationAndVisitorConfirmationThroughResend() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ResendContactEmailService service = new ResendContactEmailService(
                builder,
                "re_test_key",
                "Orinea <hello@example.com>",
                "owner@example.com"
        );
        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer re_test_key"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "from": "Orinea <hello@example.com>",
                          "to": ["owner@example.com"],
                          "subject": "New portfolio message from Alex",
                          "reply_to": "alex@example.com",
                          "text": "You received a new message through your portfolio contact form.\\n\\nName: Alex\\nEmail: alex@example.com\\n\\nMessage:\\nLet us discuss this project.\\n"
                        }
                        """))
                .andRespond(withSuccess("{\"id\":\"email-notification\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer re_test_key"))
                .andExpect(content().json("""
                        {
                          "from": "Orinea <hello@example.com>",
                          "to": ["alex@example.com"],
                          "subject": "Thanks for reaching out",
                          "text": "Hi Alex,\\n\\nThanks for reaching out through my portfolio. I’ve received your message and will be in touch.\\n\\nOrinea Tovhakale\\n"
                        }
                        """))
                .andRespond(withSuccess("{\"id\":\"email-confirmation\"}", MediaType.APPLICATION_JSON));

        service.sendContactEmails(new ContactRequest(
                "Alex",
                "alex@example.com",
                "Let us discuss this project."
        ));

        server.verify();
    }

    @Test
    void reportsProviderRejectionAsMailDeliveryFailure() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ResendContactEmailService service = new ResendContactEmailService(
                builder,
                "re_test_key",
                "Orinea <hello@example.com>",
                "owner@example.com"
        );
        server.expect(requestTo("https://api.resend.com/emails"))
                .andRespond(withUnauthorizedRequest());

        assertThatThrownBy(() -> service.sendContactEmails(new ContactRequest(
                "Alex",
                "alex@example.com",
                "Let us discuss this project."
        ))).isInstanceOf(MailSendException.class)
                .hasMessageContaining("Resend email delivery failed");

        server.verify();
    }
}
