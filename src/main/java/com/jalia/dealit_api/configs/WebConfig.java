package com.jalia.dealit_api.configs;

import com.google.api.client.util.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${dossier-sauvegarde")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Redirige les requêtes HTTP commençant par /uploads/** vers le dossier réel
        registry.addResourceHandler("/IDEAL_FILES/**", "/ideal/ws/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}

