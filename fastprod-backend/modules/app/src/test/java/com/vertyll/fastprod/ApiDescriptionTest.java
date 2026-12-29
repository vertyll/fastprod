package com.vertyll.fastprod;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

/** The API's description names paths, parameters and fields as the API itself does. */
@SpringBootTest(properties = "springdoc.api-docs.enabled=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ApiDescriptionTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void isInSnakeCaseAndWithoutThePrefixOfTheProxy() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk()
            .bodyText()
            .contains(
                "\"/employees/{id}\"",
                "\"first_name\"",
                "\"is_verified\"",
                "\"picture_url\"",
                "\"x-api-id\"",
                "\"x-audience\"",
                "Extensible enum."
            )
            .doesNotContain("\"/api/", "\"firstName\"", "\"isVerified\"", "\"pictureUrl\"");
    }
}
