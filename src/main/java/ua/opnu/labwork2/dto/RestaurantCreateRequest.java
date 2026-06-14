package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RestaurantCreateRequest {
    @Schema(description = "Назва ресторану", example = "Trattoria Napoli",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 150, message = "name length must be between 2 and 150")
    private String name;

    @Schema(description = "Місто розташування ресторану", example = "Одеса",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "city is required")
    @Size(min = 2, max = 150, message = "city length must be between 2 and 150")
    private String city;

    @Schema(description = "Повна адреса ресторану", example = "вул. Дерибасівська, 12",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "address is required")
    @Size(min = 5, max = 200, message = "address length must be between 5 and 200")
    private String address;

    @Schema(description = "Рейтинг ресторану від 0 до 5", example = "4.7",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "rating is required")
    @DecimalMin(value = "0.0", message = "rating must be >= 0")
    @DecimalMax(value = "5.0", message = "rating must be <= 5")
    private Double rating;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}
