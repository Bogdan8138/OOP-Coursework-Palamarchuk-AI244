package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TableCreateRequest {
    @Schema(description = "Номер столика", example = "A12",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "number is required")
    @Size(min = 2, max = 30, message = "number length must be between 2 and 30")
    private String number;

    @Schema(description = "Місткість столика", example = "4",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "capacity is required")
    @Min(value = 1, message = "capacity must be positive")
    private Integer capacity;

    @Schema(description = "ID ресторану, до якого належить столик", example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}
