package com.vertyll.fastprod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.http.ProblemDetail;
import org.springframework.util.ClassUtils;

import com.vertyll.fastprod.employee.service.EmployeeError;
import com.vertyll.fastprod.sharedinfrastructure.exception.CommonError;
import com.vertyll.fastprod.sharedinfrastructure.exception.ErrorCode;
import com.vertyll.fastprod.sharedinfrastructure.exception.Problems;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemsTest {

    private static final String HEADING = "## ";

    @Test
    void aKindOfProblemHasTheAddressOfItsDescription() {
        ProblemDetail problem = Problems.of(EmployeeError.ALREADY_DELETED);

        assertThat(problem.getType())
            .hasToString("https://github.com/vertyll/fastprod/blob/main/docs/problems.md#employee-already-deleted");
        assertThat(problem.getTitle()).isEqualTo("Employee already deleted");
    }

    @Test
    void whatTheStatusSaysHasNoTypeOfItsOwn() {
        ProblemDetail problem = Problems.of(CommonError.FORBIDDEN);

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

        assertThat(described).containsExactlyInAnyOrderElementsOf(
            errorCodes().filter(errorCode -> !errorCode.ofStatus()).map(Problems::titleOf).toList()
        );
    }

    @Test
    void everyRefusalHasAText() throws IOException {
        Map<String, String> catalog = JsonMapper.shared()
            .readValue(new ClassPathResource("i18n/en.json").getInputStream(), new TypeReference<>() {
            });

        assertThat(catalog.keySet()).containsAll(errorCodes().map(ErrorCode::key).toList());
    }

    /** The values of the enum of every module, also of one added later. */
    private static Stream<ErrorCode> errorCodes() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(ErrorCode.class));
        return scanner.findCandidateComponents("com.vertyll.fastprod")
            .stream()
            .map(found -> ClassUtils.resolveClassName(String.valueOf(found.getBeanClassName()), null))
            .flatMap(type -> Stream.of(type.getEnumConstants()))
            .map(ErrorCode.class::cast);
    }
}
