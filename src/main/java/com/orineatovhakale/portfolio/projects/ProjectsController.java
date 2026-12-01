package com.orineatovhakale.portfolio.projects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectsController {

    private final List<ProjectResponse> projects = List.of(
            new ProjectResponse(
                    "Paleko Holdings",
                    "Paleko Holdings provides electrical services and certificates of compliance to residential, commercial, and industrial clients, with a focus on safe, efficient work and customer satisfaction.",
                    "Software Developer",
                    List.of("React", "Node.js"),
                    List.of(
                            "Built and maintained the website frontend",
                            "Built the backend",
                            "Developed and maintained the SEO setup"
                    ),
                    "https://palekoholdings.co.za"
            ),
            new ProjectResponse(
                    "CodeTribe Hotel Management System",
                    "A team-built hotel management application featuring a dedicated hotel details experience.",
                    "Team project",
                    List.of(),
                    List.of("Hotel details and management-focused user experience"),
                    "https://jose-ido.github.io/Mlab_Hotel_Team_Delta/?/hotel-details"
            ),
            new ProjectResponse(
                    "Official Scottyuzi E-Commerce Website",
                    "The official Scottyuzi online storefront, bringing the brand and its products together in one shopping experience.",
                    "E-commerce website",
                    List.of(),
                    List.of("Online storefront for the Scottyuzi brand"),
                    "https://www.scottyuzi.com"
            ),
            new ProjectResponse(
                    "Links Vault Web App",
                    "A web app for gathering and organizing useful links in one convenient place.",
                    "Web application",
                    List.of(),
                    List.of("Centralized link-organizing experience"),
                    "https://links-vault.netlify.app"
            ),
            new ProjectResponse(
                    "Lift Media Solutions Portfolio",
                    "The Lift Media Solutions portfolio website, presenting the startup and its digital work.",
                    "Company portfolio",
                    List.of(),
                    List.of("Digital presence for Lift Media Solutions"),
                    "https://lift-media-portfolio.vercel.app"
            )
    );

    @GetMapping
    public List<ProjectResponse> getProjects() {
        return projects;
    }

    public record ProjectResponse(
            String name,
            String description,
            String role,
            List<String> technologies,
            List<String> contributions,
            String liveUrl
    ) {
    }
}
