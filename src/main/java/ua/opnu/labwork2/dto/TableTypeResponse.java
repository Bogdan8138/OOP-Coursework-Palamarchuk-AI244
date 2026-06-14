package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TableTypeResponse(
        @Schema(description = "Ідентифікатор типу столика", example = "5") Long id,
        @Schema(description = "Назва типу столика", example = "VIP") String name,
        @Schema(description = "Опис типу столика", example = "Окрема зона з підвищеним комфортом") String description
) {
}
