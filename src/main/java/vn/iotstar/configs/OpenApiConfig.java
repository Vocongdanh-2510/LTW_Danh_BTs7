package vn.iotstar.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "LTWeb - Category & Product RESTful API",
                version = "3.0",
                description = "API CRUD Category & Product trên Spring Boot 3, cấu hình Swagger 3 (OpenAPI 3) và AJAX",
                contact = @Contact(
                        name = "Võ Công Danh - 24110010",
                        email = "vocongdanh01w2@gmail.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8091", description = "Local Development Server")
        }
)
public class OpenApiConfig {
}
