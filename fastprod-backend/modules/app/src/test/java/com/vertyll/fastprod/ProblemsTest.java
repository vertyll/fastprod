package com.vertyll.fastprod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import com.vertyll.fastprod.sharedinfrastructure.exception.Problems;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemsTest {

    private static final String HEADING = "## ";

    /** What the front end says itself: of a page, and of a refusal no problem document came with. */
    private static final List<String> OF_THE_FRONT_END =
            List.of("errors.page.", "errors.auth.signInFailed", "errors.common.unavailable");

    /** The codes of the import that speak of the whole file; the others speak of a row, within its problem. */
    private static final List<String> OF_A_WHOLE_FILE = List.of("rejected", "invalidFile", "invalidHeader");

    @Test
    void aKindOfProblemHasTheAddressOfItsDescription() {
        ProblemDetail problem = Problems.of(HttpStatus.BAD_REQUEST, "errors.employee.alreadyDeleted");

        assertThat(problem.getType())
            .hasToString("https://github.com/vertyll/fastprod/blob/main/docs/problems.md#employee-already-deleted");
        assertThat(problem.getTitle()).isEqualTo("Employee already deleted");
    }

    @Test
    void whatTheStatusSaysHasNoTypeOfItsOwn() {
        ProblemDetail problem = Problems.of(HttpStatus.FORBIDDEN, "errors.auth.forbidden");

        assertThat(problem.getType()).isNull();
        assertThat(problem.getTitle()).isEqualTo("Forbidden");
    }

    @Test
    void everyKindOfProblemIsDescribed() throws IOException {
        List<String> described = Files.readAllLines(Path.of("../../../docs/problems.md"))
            .stream()
            .filter(line -> line.startsWith(HEADING))
            .map(line -> line.substring(HEADING.length()))
            .toList();

        assertThat(described).containsExactlyInAnyOrderElementsOf(kindsInTheCatalog().toList());
    }

    private static Stream<String> kindsInTheCatalog() throws IOException {
        Map<String, String> catalog = JsonMapper.shared()
            .readValue(new ClassPathResource("i18n/en.json").getInputStream(), new TypeReference<>() {
            });
        return Stream.concat(Stream.of("validation.invalid"), catalog.keySet().stream().filter(ProblemsTest::isProblem))
            .map(code -> Problems.of(HttpStatus.BAD_REQUEST, code))
            .filter(problem -> problem.getType() != null)
            .map(ProblemDetail::getTitle);
    }

    private static boolean isProblem(String key) {
        return key.startsWith("errors.") && OF_THE_FRONT_END.stream().noneMatch(key::startsWith)
                && (!key.contains(".import.") || OF_A_WHOLE_FILE.stream().anyMatch(key::endsWith));
    }
}
