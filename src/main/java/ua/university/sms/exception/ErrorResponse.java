package ua.university.sms.exception;

import java.time.LocalDateTime;

/** Уніфіковане тіло помилки API. */
public record ErrorResponse(
        LocalDateTime timestamp,
        Integer status,
        String error,
        String message
) {
}
