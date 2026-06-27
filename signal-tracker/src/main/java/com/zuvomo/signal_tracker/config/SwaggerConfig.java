package com.zuvomo.signal_tracker.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trading Signal Tracker API")
                        .description("Track and evaluate crypto trading signals using Binance live prices")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Zuvomo")
                                .email("dev@zuvomo.com")));
    }
}