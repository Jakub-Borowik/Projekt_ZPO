package pl.zpo.muzeum.exception;

import java.time.Instant;
import java.util.Map;

/** Jednolity format błędu zwracany przez API. fieldErrors jest wypełnione tylko przy błędach walidacji. */
public record ErrorResponse(
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message, Map.of(), Instant.now());
    }
}
