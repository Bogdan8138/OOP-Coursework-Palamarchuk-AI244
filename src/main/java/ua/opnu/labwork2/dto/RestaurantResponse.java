package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record RestaurantResponse(
        @Schema(description = "Ідентифікатор ресторану", example = "1") Long id,
        @Schema(description = "Назва ресторану", example = "Trattoria Napoli") String name,
        @Schema(description = "Місто розташування", example = "Одеса") String city,
        @Schema(description = "Адреса ресторану", example = "вул. Дерибасівська, 12") String address,
        @Schema(description = "Рейтинг ресторану", example = "4.7") Double rating
) {
}
