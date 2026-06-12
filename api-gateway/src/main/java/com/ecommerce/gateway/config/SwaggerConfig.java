package com.ecommerce.gateway.config;

import org.springdoc.core.properties.AbstractSwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class SwaggerConfig {

    @Bean
    @Lazy(false)
    public Set<AbstractSwaggerUiConfigProperties.SwaggerUrl> urls(RouteLocator routeLocator,
                                                                    SwaggerUiConfigProperties swaggerUiConfigProperties) {
        Set<AbstractSwaggerUiConfigProperties.SwaggerUrl> urls = new HashSet<>();
        routeLocator.getRoutes()
                .filter(route -> route.getId() != null && !route.getId().startsWith("ReactiveCompositeDiscoveryClient"))
                .subscribe(route -> {
                    String name = route.getId();
                    AbstractSwaggerUiConfigProperties.SwaggerUrl url = new AbstractSwaggerUiConfigProperties.SwaggerUrl();
                    url.setName(name);
                    url.setUrl("/" + name + "/v3/api-docs");
                    urls.add(url);
                });
        swaggerUiConfigProperties.setUrls(urls);
        return urls;
    }
}