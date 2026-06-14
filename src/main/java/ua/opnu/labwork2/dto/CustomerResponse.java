package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CustomerResponse(
        @Schema(description = "Ідентифікатор клієнта", example = "3") Long id,
        @Schema(description = "Ім'я клієнта", example = "Іван") String firstName,
        @Schema(description = "Прізвище клієнта", example = "Петренко") String lastName,
        @Schema(description = "Email клієнта", example = "ivan.petrenko@example.com") String email,
        @Schema(description = "Телефон клієнта", example = "+380 67 123 45 67") String phone
) {
}
