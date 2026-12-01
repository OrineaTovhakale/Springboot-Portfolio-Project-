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
                    "A full-stack hotel booking team project. As Database Administrator, I designed and documented its PostgreSQL architecture, aligning the data model with booking, payment, security, and operational requirements.",
                    "Database Administrator",
                    List.of("PostgreSQL", "PostGIS", "Database Design"),
                    List.of(
                            "Designed and documented a PostgreSQL and PostGIS architecture for users, accommodations, room types, bookings, payments, reviews, and admin workflows",
                            "Created a production-ready ERD, normalized 3NF schema, indexes, constraints, and security model",
                            "Defined role-based access control, audit logging, encryption, backup and recovery, and performance targets",
                            "Aligned database design with conversion, security, compliance, and the needs of a multi-role team"
                    ),
                    "https://jose-ido.github.io/Mlab_Hotel_Team_Delta/?/hotel-details"
            ),
            new ProjectResponse(
                    "ScottyUzi Clothing",
                    "A production React and Vite e-commerce store for a South African streetwear brand, with a product catalogue, cart, checkout, authentication, and admin tools.",
                    "E-commerce development",
                    List.of("React", "Vite", "PayFast", "Cloudflare R2", "Supabase Storage", "Vercel"),
                    List.of(
                            "Migrated product media from Supabase Storage to Cloudflare R2 to reduce egress costs, using a shared asset URL layer with no downtime for live product images",
                            "Built commerce flows for PayFast, colour variants, free stickers, timed drops, and promotional pricing across the home page, product pages, cart, and checkout",
                            "Shipped a responsive, brand-led experience with a hero, collections, image comparisons, and product galleries",
                            "Deployed on Vercel and maintained the live catalogue and campaign updates"
                    ),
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
                    "A responsive, multi-page agency website built with React, Vite, Tailwind CSS v4, and React Router for the home and packages pages. Its cream-and-orange design pairs serif and sans-serif typography and is deployed on Vercel with GitHub CI/CD and SPA rewrites.",
                    "Co-Founder & Lead Developer",
                    List.of("React", "Vite", "Tailwind CSS v4", "React Router", "EmailJS", "Vercel"),
                    List.of(
                            "Created scroll reveals with IntersectionObserver, mouse-driven parallax, and staggered multi-panel mobile-menu transitions that reverse on close, using CSS and React state",
                            "Built a reusable data-driven modal gallery for images, HTML5 video, embedded PDFs, and live website previews in a browser frame; the filterable portfolio and per-service SVG illustrations use the same data-driven approach",
                            "Added Open Graph and Twitter metadata, a sitemap, robots.txt, local geo metadata, and EmailJS contact submissions",
                            "Fixed a production-only Vite asset-path issue by moving media to public/ so images and videos load correctly"
                    ),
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
