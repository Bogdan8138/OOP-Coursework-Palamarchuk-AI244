package ua.opnu.labwork2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Backend-сервіс управління системою бронювання столиків у ресторанах")
                        .version("1.0.0")
                        .description("REST API для системи бронювання столиків у ресторанах.")
                        .contact(new Contact()
                                .name("Кафедра інформаційних систем")
                                .email("is.department@opnu.ua")));
    }
}
