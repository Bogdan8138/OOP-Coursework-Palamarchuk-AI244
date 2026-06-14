package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TableTypeCreateRequest {
    @Schema(description = "Назва типу столика", example = "VIP",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 150, message = "name length must be between 2 and 150")
    private String name;

    @Schema(description = "Опис типу столика", example = "Підвищений комфорт, окрема зона",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "description is required")
    @Size(min = 10, max = 2000, message = "description length must be between 10 and 2000")
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
