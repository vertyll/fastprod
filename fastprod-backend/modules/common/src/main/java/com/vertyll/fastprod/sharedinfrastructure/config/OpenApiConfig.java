package com.vertyll.fastprod.sharedinfrastructure.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * What the description of the API says of the API itself. Its {@code x-api-id} is never changed, and never copied to
 * another API; its version is raised with every change of the API.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "FastProd API",
        version = "2.1.0",
        description = "The employees, the roles, the files and the translations of a production company",
        contact = @Contact(name = "Vertyll", url = "https://github.com/vertyll/fastprod"),
        extensions = @Extension(
            properties = {
                @ExtensionProperty(name = "x-api-id", value = "59df2134-64f8-479f-98ee-aec8031845e7"),
                @ExtensionProperty(name = "x-audience", value = "component-internal")
            }
        )
    )
)
@SecurityScheme(
    name = "bearerAuth",
    description = "An access token of Keycloak; the browser is signed in by its session cookie instead",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
