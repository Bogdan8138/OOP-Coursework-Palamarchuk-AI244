package ua.opnu.labwork2.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
        @Schema(description = "Час виникнення помилки", example = "2026-06-01T12:30:15")
        LocalDateTime timestamp,
        @Schema(description = "HTTP-статус помилки", example = "400")
        int status,
        @Schema(description = "Назва HTTP-помилки", example = "Bad Request")
        String error,
        @Schema(description = "Загальне повідомлення про помилку", example = "Validation failed")
        String message,
        @Schema(description = "Шлях запиту", example = "/reservations")
        String path,
        @Schema(description = "Деталі помилок валідації полів (ключ=поле, значення=опис)", example = "{\"guestsCount\":\"must be positive\"}")
        Map<String, String> errors
) {
}
