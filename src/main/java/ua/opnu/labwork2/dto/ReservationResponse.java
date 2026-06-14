package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import ua.opnu.labwork2.model.ReservationStatus;

public record ReservationResponse(
        @Schema(description = "Ідентифікатор бронювання", example = "10") Long id,
        @Schema(description = "Дата і час бронювання", example = "2026-06-10T19:30:00") LocalDateTime reservationTime,
        @Schema(description = "Кількість гостей", example = "4") Integer guestsCount,
        @Schema(description = "Статус бронювання", example = "CREATED") ReservationStatus status,
        @Schema(description = "ID клієнта", example = "3") Long customerId,
        @Schema(description = "ID ресторану", example = "2") Long restaurantId,
        @Schema(description = "ID столика", example = "7") Long tableId
) {
}
