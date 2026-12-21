package com.pragma.plazoleta.foodcourt.infrastructure.configuration;

import com.pragma.plazoleta.foodcourt.infrastructure.out.client.interceptor.BearerTokenPropagationInterceptor;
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
                .requestInterceptor(new BearerTokenPropagationInterceptor())
                .build();
    }

    @Bean
    public RestClient messagingRestClient(RestClient.Builder builder,
                                          @Value("${app.clients.messaging.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl)
                .requestInterceptor(new BearerTokenPropagationInterceptor())
                .build();
    }

    @Bean
    public RestClient traceabilityRestClient(RestClient.Builder builder,
                                             @Value("${app.clients.traceability.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl)
                .requestInterceptor(new BearerTokenPropagationInterceptor())
                .build();
    }
}
