package com.example.excelapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${excel.validation.title}")
    private String title;

    @Value("${excel.validation.description}")
    private String description;

    @Value("${excel.validation.version}")
    private String version;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(title + " API")
                        .description(description + " - Automated validation and section columns parsing REST API.")
                        .version(version));
    }
}
