package com.example.demo.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI demoOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("23_SWAGGER 실습 API")
                        .description("Spring Boot 3.x + springdoc-openapi 로 만든 사용자(User) CRUD 예제 API")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("개발자")
                                .email("dev@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
