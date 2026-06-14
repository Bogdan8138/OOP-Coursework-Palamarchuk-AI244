package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import ua.opnu.labwork2.model.ReservationStatus;

public class ReservationUpdateRequest {
    @Schema(description = "Оновлені дата і час бронювання", example = "2026-06-11T20:00:00",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "reservationTime is required")
    @FutureOrPresent(message = "reservationTime must be in the present or future")
    private LocalDateTime reservationTime;

    @Schema(description = "Оновлена кількість гостей", example = "5",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "guestsCount is required")
    @Min(value = 1, message = "guestsCount must be positive")
    private Integer guestsCount;

    @Schema(description = "Оновлений статус бронювання", example = "CONFIRMED",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "status is required")
    private ReservationStatus status;

    @Schema(description = "ID клієнта", example = "3",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "customerId is required")
    private Long customerId;

    @Schema(description = "ID ресторану", example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;

    @Schema(description = "ID столика", example = "7",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "tableId is required")
    private Long tableId;

    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { this.reservationTime = reservationTime; }
    public Integer getGuestsCount() { return guestsCount; }
    public void setGuestsCount(Integer guestsCount) { this.guestsCount = guestsCount; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
}
