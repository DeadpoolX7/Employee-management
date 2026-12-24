package com.mr2k.employee.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Employee Management",
        version = "1.0.0",
        description = "REST API for employee management application"
    )
)
public class OpenApiConfig {

}
