package com.louay.animaux.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
public class RestConfiguration implements RepositoryRestConfigurer {

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        // Désactiver l'auto-exposition des repositories
        config.setBasePath("/disabled-rest-api");
        // Ou on peut complètement désactiver l'exposition automatique
        config.disableDefaultExposure();
    }
}