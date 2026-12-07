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
                        .title("Category & Product CRUD API")
                        .version("1.0")
                        .description("API CRUD Category & Product trên Spring Boot với Swagger 3 (OpenAPI 3)"));
    }
}
