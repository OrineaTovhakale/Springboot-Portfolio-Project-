package com.orineatovhakale.portfolio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.orineatovhakale.portfolio.contact.ContactMessageRepository;
import org.mockito.ArgumentCaptor;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.mail.username=portfolio-test@gmail.com",
        "spring.mail.password=test-password",
        "portfolio.contact.notification-recipient=tovhakaleo@gmail.com",
        "management.health.mail.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PortfolioApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @MockitoBean
    private JavaMailSender mailSender;

    @BeforeEach
    void clearContactMessages() {
        contactMessageRepository.deleteAll();
    }

    @Test
    void healthEndpointReportsApplicationIsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void apiAllowsRequestsFromTheFrontendOrigin() throws Exception {
        mockMvc.perform(get("/api/profile").header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void profileEndpointReturnsPublicProfile() throws Exception {
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.name").value("Orinea Tovhakale"))
                .andExpect(jsonPath("$.title").value("Software Developer / Data Scientist"))
                .andExpect(jsonPath("$.tagline").value(
                        "Building Technology. Understanding Data. Creating Impact."
                ))
                .andExpect(jsonPath("$.biography").value(
                        """
                                I am a Software Developer passionate about engineering intelligent, scalable and meaningful digital solutions. My interests span Java development and the Spring ecosystem, including OOP, IoC, DI, Spring Boot, RESTful APIs, JWT authentication, Spring Security, microservices and asynchronous communication using Apache Kafka, alongside containerization and orchestration with Docker and Kubernetes.

                                Alongside software engineering, I work in Data Analytics, Research and Business Intelligence, exploring datasets, analysing leads, tracking business growth, identifying trends and transforming raw data into actionable insights that support informed decision-making.

                                Driven by curiosity and continuous learning, I strive to bridge technology and data to solve problems, build with purpose and create meaningful impact.
                                """
                ));
    }

    @Test
    void aboutEndpointReturnsEducationExperienceAndTechnologies() throws Exception {
        mockMvc.perform(get("/api/about"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.summary").value(
                        org.hamcrest.Matchers.containsString("software developer")
                ))
                .andExpect(jsonPath("$.education.length()").value(2))
                .andExpect(jsonPath("$.education[0].institution")
                        .value("Tshwane University of Technology"))
                .andExpect(jsonPath("$.education[0].qualification").value("Computer Science"))
                .andExpect(jsonPath("$.education[0].coursework.length()").value(7))
                .andExpect(jsonPath("$.education[0].highlights[0]")
                        .value("Top Academic Achievement: Object-Oriented Programming"))
                .andExpect(jsonPath("$.education[1].institution").value("The Kings School"))
                .andExpect(jsonPath("$.education[1].highlights[0]")
                        .value("Matriculated with a Bachelor’s pass"))
                .andExpect(jsonPath("$.experience.length()").value(3))
                .andExpect(jsonPath("$.experience[0].organisation")
                        .value("Geeks4Learning"))
                .andExpect(jsonPath("$.experience[0].title")
                        .value("Software Developer / Java Backend Developer"))
                .andExpect(jsonPath("$.experience[0].period")
                        .value("April 2026 – Present"))
                .andExpect(jsonPath("$.experience[0].highlights.length()").value(6))
                .andExpect(jsonPath("$.experience[1].organisation")
                        .value("TechnoByteSolutions — Student Industry Project"))
                .andExpect(jsonPath("$.experience[1].highlights.length()").value(3))
                .andExpect(jsonPath("$.experience[2].organisation")
                        .value("Job Connect — Student Project"))
                .andExpect(jsonPath("$.languages").isArray())
                .andExpect(jsonPath("$.languages").value(
                        org.hamcrest.Matchers.hasItems("Python", "Java", "TypeScript", "FastAPI")
                ))
                .andExpect(jsonPath("$.tools").value(
                        org.hamcrest.Matchers.hasItems("Spring Boot", "Angular", "PostgreSQL", "ChatGPT")
                ));
    }

    @Test
    void projectsEndpointReturnsPalekoHoldingsProject() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Paleko Holdings"))
                .andExpect(jsonPath("$[0].role").value("Software Developer"))
                .andExpect(jsonPath("$[0].technologies[0]").value("React"))
                .andExpect(jsonPath("$[0].technologies[1]").value("Node.js"))
                .andExpect(jsonPath("$[0].contributions.length()").value(3))
                .andExpect(jsonPath("$[0].contributions[0]").value("Built and maintained the website frontend"))
                .andExpect(jsonPath("$[0].contributions[1]").value("Built the backend"))
                .andExpect(jsonPath("$[0].contributions[2]").value("Developed and maintained the SEO setup"))
                .andExpect(jsonPath("$[0].liveUrl").value("https://palekoholdings.co.za"))
                .andExpect(jsonPath("$[1].name").value("CodeTribe Hotel Management System"))
                .andExpect(jsonPath("$[1].role").value("Database Administrator"))
                .andExpect(jsonPath("$[1].description").value(org.hamcrest.Matchers.containsString("PostgreSQL architecture")))
                .andExpect(jsonPath("$[1].contributions.length()").value(4))
                .andExpect(jsonPath("$[1].liveUrl")
                        .value("https://jose-ido.github.io/Mlab_Hotel_Team_Delta/?/hotel-details"))
                .andExpect(jsonPath("$[2].name").value("ScottyUzi Clothing"))
                .andExpect(jsonPath("$[2].description").value(org.hamcrest.Matchers.containsString("React and Vite")))
                .andExpect(jsonPath("$[2].contributions.length()").value(4))
                .andExpect(jsonPath("$[2].contributions[0]")
                        .value(org.hamcrest.Matchers.containsString("Cloudflare R2")))
                .andExpect(jsonPath("$[2].contributions[1]")
                        .value(org.hamcrest.Matchers.containsString("PayFast")))
                .andExpect(jsonPath("$[2].liveUrl").value("https://www.scottyuzi.com"))
                .andExpect(jsonPath("$[3].name").value("Links Vault Web App"))
                .andExpect(jsonPath("$[3].liveUrl").value("https://links-vault.netlify.app"))
                .andExpect(jsonPath("$[4].name").value("Lift Media Solutions Portfolio"))
                .andExpect(jsonPath("$[4].role").value("Co-Founder & Lead Developer"))
                .andExpect(jsonPath("$[4].contributions.length()").value(4))
                .andExpect(jsonPath("$[4].contributions[0]")
                        .value(org.hamcrest.Matchers.containsString("IntersectionObserver")))
                .andExpect(jsonPath("$[4].contributions[3]")
                        .value(org.hamcrest.Matchers.containsString("Vite asset-path issue")))
                .andExpect(jsonPath("$[4].liveUrl").value("https://lift-media-portfolio.vercel.app"));
    }

    @Test
    void contactEndpointValidatesAndStoresMessage() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Alex Example  ",
                                  "email": "  alex@example.com  ",
                                  "message": "I would like to discuss a project."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.receivedAt").isNotEmpty());

        ArgumentCaptor<SimpleMailMessage> emailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(2)).send(emailCaptor.capture());
        var emails = emailCaptor.getAllValues();
        org.assertj.core.api.Assertions.assertThat(emails.get(0).getTo())
                .containsExactly("tovhakaleo@gmail.com");
        org.assertj.core.api.Assertions.assertThat(emails.get(0).getReplyTo()).isEqualTo("alex@example.com");
        org.assertj.core.api.Assertions.assertThat(emails.get(0).getText())
                .contains("I would like to discuss a project.");
        org.assertj.core.api.Assertions.assertThat(emails.get(1).getTo()).containsExactly("alex@example.com");
        org.assertj.core.api.Assertions.assertThat(emails.get(1).getText())
                .contains("Thanks for reaching out");

        var savedMessage = contactMessageRepository.findAll().getFirst();
        org.assertj.core.api.Assertions.assertThat(savedMessage.getId()).isNotNull();
    }

    @Test
    void contactEndpointDoesNotReportSuccessWhenEmailDeliveryFails() throws Exception {
        doThrow(new MailSendException("SMTP unavailable"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/contact")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Example",
                                  "email": "alex@example.com",
                                  "message": "I would like to discuss a project."
                                }
                                """))
                .andExpect(status().isServiceUnavailable());

        org.assertj.core.api.Assertions.assertThat(contactMessageRepository.count()).isZero();
    }

    @Test
    void contactEndpointRejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Example",
                                  "email": "not-an-email",
                                  "message": "I would like to discuss a project."
                                }
                                """))
                .andExpect(status().isBadRequest());

        org.assertj.core.api.Assertions.assertThat(contactMessageRepository.count()).isZero();
    }
}
