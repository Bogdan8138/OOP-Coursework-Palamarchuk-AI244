package ua.opnu.labwork2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerUpdateRequest {
    @Schema(description = "Оновлене ім'я клієнта", example = "Іван",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "firstName is required")
    @Size(min = 2, max = 50, message = "firstName length must be between 2 and 50")
    private String firstName;

    @Schema(description = "Оновлене прізвище клієнта", example = "Петренко",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "lastName is required")
    @Size(min = 2, max = 50, message = "lastName length must be between 2 and 50")
    private String lastName;

    @Schema(description = "Оновлений email клієнта", example = "ivan.petrenko@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "email is required")
    @Email(message = "email must have valid format")
    @Size(max = 100, message = "email max length is 100")
    private String email;

    @Schema(description = "Оновлений телефон клієнта", example = "+380 67 123 45 67",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "phone is required")
    @Size(min = 10, max = 20, message = "phone length must be between 10 and 20")
    @Pattern(regexp = "^[0-9+ ]+$", message = "phone can contain digits, spaces and + only")
    private String phone;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
