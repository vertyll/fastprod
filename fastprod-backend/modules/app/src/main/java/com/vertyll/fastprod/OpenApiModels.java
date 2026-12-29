package com.vertyll.fastprod;

import java.util.Set;

import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;
import com.vertyll.fastprod.sharedinfrastructure.enums.RoleType;
import com.vertyll.fastprod.sharedinfrastructure.paging.PageCursor;

import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.jackson.ModelResolver;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

/** Names the fields in the API's description as the API writes them; springdoc reads the models with its own mapper. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty("springdoc.api-docs.enabled")
class OpenApiModels {

    /** A cursor is written as an address and read from a text. */
    OpenApiModels() {
        SpringDocUtils.getConfig()
            .replaceWithClass(PageCursor.class, String.class)
            .addSimpleTypesForParameterObject(PageCursor.class);
    }

    @Bean
    ModelResolver modelResolver() {
        return new ModelResolver(
            JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build()
        ).openapi31(true);
    }

    /** The values of these may grow without the API being broken; a client has a default for one it does not know. */
    @Bean
    ModelConverter openEnumerations() {
        return new OpenEnumerations(Set.of(Language.class, RoleType.class));
    }

    @Bean
    ModelConverter identifiersAsStrings() {
        return new IdentifiersAsStrings();
    }

    @Bean
    OperationDescriptions operationDescriptions() {
        return new OperationDescriptions();
    }
}
