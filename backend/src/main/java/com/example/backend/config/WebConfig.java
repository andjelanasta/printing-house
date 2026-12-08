package com.example.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

        //kada neko trazi odredjeni url, pronadji fajl na ovoj lokaciji
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Paths.get("uploads/profile-images").toAbsolutePath().toString();
        System.out.println("========================================");
        System.out.println("TRAŽIM SLIKE OVDE: " + uploadPath);
        System.out.println("========================================");
        registry.addResourceHandler("/uploads/profile-images/**")
                .addResourceLocations("file:" + uploadPath + "/");

        String uploadPathProizvodi = Paths.get("uploads/product-images").toAbsolutePath().toString();
        registry.addResourceHandler("/uploads/product-images/**")
                .addResourceLocations("file:" + uploadPathProizvodi + "/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }


    //znaci da slika sacuvana kao uploads/profile-images/pera123.jpg
    //ce biti sacuvana na http://localhost:8080/uploads/profile-images/pera123.jpg


}