package ua.opnu.labwork2.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.dto.CustomerCreateRequest;
import ua.opnu.labwork2.dto.CustomerResponse;
import ua.opnu.labwork2.dto.CustomerUpdateRequest;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.exception.ApiErrorResponse;
import ua.opnu.labwork2.service.CustomerService;

@RestController
@RequestMapping("/customers")
@Tag(name = "Клієнти", description = "Операції для керування клієнтами та перегляду їхніх бронювань")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Створити клієнта",
            description = "Створює нового клієнта з перевіркою ПІБ, email і телефону.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Клієнта успішно створено",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт даних (наприклад, дублікат email)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request));
    }

    @GetMapping
    @Operation(summary = "Отримати всіх клієнтів",
            description = "Повертає список усіх клієнтів системи.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список клієнтів отримано",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати клієнта за id",
            description = "Повертає інформацію про конкретного клієнта.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клієнта знайдено",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити клієнта",
            description = "Оновлює дані клієнта за id із перевіркою полів та бізнес-обмежень.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Дані клієнта оновлено",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт даних",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Long id,
                                                           @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити клієнта",
            description = "Видаляє клієнта. Якщо є пов'язані активні бронювання, повертається конфлікт.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Клієнта видалено"),
            @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Неможливо видалити через пов'язані дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/reservations")
    @Operation(summary = "Отримати бронювання клієнта",
            description = "Повертає список бронювань для вибраного клієнта.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список бронювань отримано",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getReservations(id));
    }
}
