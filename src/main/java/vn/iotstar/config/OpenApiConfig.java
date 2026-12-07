package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AJAX RESTful API & GraphQL (Category & Product)")
                        .version("1.0")
                        .description("Mục 4 (REST API + AJAX CRUD) & Mục 5 (GraphQL + AJAX Thymeleaf)"));
    }
}
