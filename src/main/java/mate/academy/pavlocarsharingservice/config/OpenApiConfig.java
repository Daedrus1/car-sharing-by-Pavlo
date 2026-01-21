package mate.academy.pavlocarsharingservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";
    private static final String AUTHORIZATION_SCHEME_NAME = "Authorization";
    private static final String AUTHORIZATION_BEARER_SCHEME_NAME = "Bearer";
    private static final String JWT = "JWT";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(AUTHORIZATION_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme(AUTHORIZATION_BEARER_SCHEME_NAME)
                                        .bearerFormat(JWT)));
    }
}
