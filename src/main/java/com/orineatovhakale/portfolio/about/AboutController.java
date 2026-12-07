package com.orineatovhakale.portfolio.about;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/about")
public class AboutController {

    @GetMapping
    public AboutResponse getAbout() {
        return new AboutResponse(
                "I’m a software developer who enjoys turning ideas into useful products. My journey has taken me from a strong foundation in computer science to building collaborative platforms, mobile applications, and production websites.",
                List.of(
                        new Education(
                                "Tshwane University of Technology",
                                "Computer Science",
                                "March 2021 – July 2025 (Graduated)",
                                List.of(
                                        "Top Academic Achievement: Object-Oriented Programming",
                                        "Top Academic Achievement: Advanced Object-Oriented Programming"
                                ),
                                List.of(
                                        "Object-oriented programming with Java and Kotlin",
                                        "Advanced OOP principles: encapsulation, inheritance, polymorphism, and abstraction using Java",
                                        "Database programming with Oracle, SQL, and PL/SQL",
                                        "Full-stack web development with JEE, MVC, Servlets, JSP, JDBC, PHP, Bootstrap, and JavaScript",
                                        "Software engineering, Agile methodologies, SDLC, and collaborative team projects",
                                        "Computer architecture, system performance, memory management, Ubuntu, Kali Linux, and Assembly",
                                        "Mobile application development with Kotlin"
                                )
                        ),
                        new Education(
                                "The Kings School",
                                "National Senior Certificate (Bachelor’s pass)",
                                "January 2015 – December 2020",
                                List.of(
                                        "Matriculated with a Bachelor’s pass",
                                        "Served as Head Boy and participated in the public speaking and Eisteddfod committee",
                                        "Majored in Mathematics, Physical Sciences, and Information Technology"
                                ),
                                List.of()
                        )
                ),
                List.of(
                        new Experience(
                                "Software Developer / Java Backend Developer",
                                "Geeks4Learning",
                                "April 2026 – Present",
                                "",
                                "Building modular Java services and backend applications with a focus on secure, event-driven systems.",
                                List.of(
                                        "Built Java microservices for a modular, scalable backend",
                                        "Implemented Spring Security authentication and authorization",
                                        "Used Apache Kafka for event-driven communication between services",
                                        "Containerised applications with Docker for consistent deployment",
                                        "Managed relational data using PostgreSQL",
                                        "Used GitHub for version control and collaboration"
                                )
                        ),
                        new Experience(
                                "Junior Software Developer",
                                "TechnoByteSolutions — Student Industry Project",
                                "March 2025 – June 2025",
                                "Pretoria, GP",
                                "Built Team Sync, a full-stack collaboration application designed to make team communication and task management easier.",
                                List.of(
                                        "Developed the React frontend with Supabase services and a PostgreSQL database, including real-time synchronization, authentication, and CRUD workflows",
                                        "Created ERDs, use case diagrams, and detailed use case descriptions to support implementation and team communication",
                                        "Added secure chat attachments with Supabase Storage, PostgreSQL message metadata, and upload, preview, and download flows"
                                )
                        ),
                        new Experience(
                                "Junior Software Engineer",
                                "Job Connect — Student Project",
                                "January 2025 – June 2025",
                                "Pretoria, GP",
                                "Engineered a cross-platform mobile job-matching application to connect clients and technicians.",
                                List.of(
                                        "Built an Android and iOS experience with Expo and TypeScript (TSX)",
                                        "Developed FastAPI REST endpoints for authentication, job listings, profiles, and real-time client-technician communication",
                                        "Designed PostgreSQL schemas for users, job categories, applications, and service histories"
                                )
                        )
                ),
                List.of(
                        "Python", "Java", "JavaScript", "TypeScript", "Kotlin", "HTML", "CSS", "SQL",
                        "JEE", "FastAPI"
                ),
                List.of(
                        "React", "Next.js", "Angular", "Node.js", "Spring Boot",
                        "Spring Security", "Microservices", "REST APIs", "PostgreSQL", "MySQL", "Oracle", "Docker",
                        "Kubernetes", "Apache Kafka", "Supabase", "Cloudflare R2", "PayFast",
                        "Tailwind CSS", "Vite", "Expo", "React Router", "PHP", "Bootstrap", "JSP",
                        "Servlets", "EJB", "JPA", "PL/SQL", "Postman", "Git", "GitHub", "EmailJS",
                        "VS Code", "NetBeans", "Xcode", "Claude", "ChatGPT", "Vercel"
                )
        );
    }

    public record AboutResponse(
            String summary,
            List<Education> education,
            List<Experience> experience,
            List<String> languages,
            List<String> tools
    ) {
    }

    public record Education(
            String institution,
            String qualification,
            String period,
            List<String> highlights,
            List<String> coursework
    ) {
    }

    public record Experience(
            String title,
            String organisation,
            String period,
            String location,
            String description,
            List<String> highlights
    ) {
    }
}
