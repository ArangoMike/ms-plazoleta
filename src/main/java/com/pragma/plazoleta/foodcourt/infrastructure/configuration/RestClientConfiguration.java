package com.pragma.plazoleta.foodcourt.infrastructure.configuration;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfiguration {
    @Bean
    public RestClient usersRestClient(RestClient.Builder builder,
                                      @Value("${app.clients.users.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl)
                .build();
    }
}