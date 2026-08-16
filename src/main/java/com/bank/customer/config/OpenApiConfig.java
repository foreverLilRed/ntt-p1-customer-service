package com.bank.customer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI documentation configuration for the customer service.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the OpenAPI descriptor.
     *
     * @return OpenAPI bean
     */
    @Bean
    public OpenAPI customerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Customer Service API")
                        .description("CRUD API for bank customers (personal and business)")
                        .version("1.0.0"));
    }
}
