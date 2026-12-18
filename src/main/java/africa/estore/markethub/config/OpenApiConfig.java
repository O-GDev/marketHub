package africa.estore.markethub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI marketHubOpenAPI(@Value("${app.public-base-url:}") String publicBaseUrl) {
        final String scheme = "bearerAuth";
        OpenAPI api = new OpenAPI()
                .info(new Info().title("MarketHub API").version("v1").description("MarketHub MVP backend"))
                .addSecurityItem(new SecurityRequirement().addList(scheme))
                .components(new Components().addSecuritySchemes(scheme,
                        new SecurityScheme().name(scheme).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
        if (publicBaseUrl != null && !publicBaseUrl.isBlank()) {
            api.servers(List.of(new Server().url(publicBaseUrl)));
        }
        return api;
    }
}
