package com.vertyll.fastprod.sharedinfrastructure.exception;

import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.util.StringUtils;

/**
 * Builds the problem document (RFC 9457) of a refusal. A kind of problem has a type, the address of its description in
 * {@code docs/problems.md}, and a title, both made from its code. A problem that says no more than its status has
 * neither: its type is then {@code about:blank}.
 */
public final class Problems {

    static final String UNEXPECTED = "errors.common.unexpected";
    static final String NOT_FOUND = "errors.common.notFound";
    static final String FILE_TOO_LARGE = "errors.common.fileTooLarge";
    static final String FORBIDDEN = "errors.auth.forbidden";
    static final String ACCESS_DENIED = "errors.auth.accessDenied";
    static final String AUTHENTICATION_REQUIRED = "errors.auth.authenticationRequired";

    /** The codes that say what their status does. */
    private static final Set<String> OF_STATUSES =
            Set.of(UNEXPECTED, NOT_FOUND, FILE_TOO_LARGE, FORBIDDEN, ACCESS_DENIED, AUTHENTICATION_REQUIRED);

    private static final String CODE = "code";
    private static final String ARGS = "args";
    private static final String DESCRIPTIONS = "https://github.com/vertyll/fastprod/blob/main/docs/problems.md#";
    private static final Pattern CATALOG = Pattern.compile("^(errors|validation)\\.(common\\.)?");
    private static final Pattern WORD_BOUNDARY = Pattern.compile("\\.|(?<=[a-z0-9])(?=[A-Z])");

    private Problems() {
    }

    public static ProblemDetail of(HttpStatusCode status, String code) {
        return of(status, code, Map.of());
    }

    public static ProblemDetail of(HttpStatusCode status, String code, Map<String, ?> args) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        if (!OF_STATUSES.contains(code)) {
            String title = titleOf(code);
            problem.setType(URI.create(DESCRIPTIONS + title.toLowerCase(Locale.ROOT).replace(' ', '-')));
            problem.setTitle(title);
        }
        problem.setProperty(CODE, code);
        if (!args.isEmpty()) {
            problem.setProperty(ARGS, args);
        }
        return problem;
    }

    /** {@code Employee already deleted} of {@code errors.employee.alreadyDeleted}. */
    private static String titleOf(String code) {
        String words = WORD_BOUNDARY.matcher(CATALOG.matcher(code).replaceFirst("")).replaceAll(" ");
        return StringUtils.capitalize(words.toLowerCase(Locale.ROOT));
    }
}
