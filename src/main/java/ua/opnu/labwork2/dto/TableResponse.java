package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TableResponse(
        @Schema(description = "Ідентифікатор столика", example = "7") Long id,
        @Schema(description = "Номер столика", example = "A12") String number,
        @Schema(description = "Місткість столика", example = "4") Integer capacity
) {
}
