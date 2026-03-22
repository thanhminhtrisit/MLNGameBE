package com.mln.cnh_hdh_vietnam_2045.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Cấu hình Swagger / OpenAPI 3
 *
 * Truy cập tại: http://localhost:8080/swagger-ui.html
 * JSON spec:    http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CNH-HĐH Việt Nam 2045 — Game API")
                        .description("""
                                Backend cho game mô phỏng kinh tế chính trị Mác-Lênin.

                                **Công thức cốt lõi:**
                                - `Gap = |T_urban - T_agri|`
                                - `E   = 100 - (Gap × Gap_Factor) - Environmental_Damage`
                                - `S   = (E × 0.7) - (Gap × 0.3)`
                                - `P   = (T × 0.4) + (I × 0.4) - (SU × 0.2)`
                                - `B+  = P × 10`

                                **Game Over ngay nếu S < -20 (Ending 4)**
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("MLN Game Team")
                                .email("team@mlngame.dev"))
                        .license(new License()
                                .name("MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server")
                ));
    }
}
