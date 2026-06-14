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
import ua.opnu.labwork2.dto.ReservationCreateRequest;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.dto.ReservationUpdateRequest;
import ua.opnu.labwork2.exception.ApiErrorResponse;
import ua.opnu.labwork2.service.ReservationService;

@RestController
@RequestMapping("/reservations")
@Tag(name = "Бронювання", description = "Операції для створення, зміни, скасування та перегляду бронювань столиків")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Створити бронювання",
            description = "Створює нове бронювання з перевіркою часу, кількості гостей, статусу і зв'язків з клієнтом, рестораном та столиком.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Бронювання успішно створено",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пов'язана сутність не знайдена",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт бронювання або порушення бізнес-правил",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(request));
    }

    @GetMapping
    @Operation(summary = "Отримати всі бронювання",
            description = "Повертає список усіх бронювань у системі.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список бронювань отримано",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати бронювання за id",
            description = "Повертає детальну інформацію про бронювання за ідентифікатором.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бронювання знайдено",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "404", description = "Бронювання не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний параметр запиту",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити бронювання",
            description = "Оновлює бронювання за id з перевіркою всіх бізнес-обмежень та валідності зв'язаних ідентифікаторів.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бронювання оновлено",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Бронювання або пов'язана сутність не знайдені",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт бізнес-правил",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
                                                                 @Valid @RequestBody ReservationUpdateRequest request) {
        return ResponseEntity.ok(reservationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Скасувати бронювання",
            description = "Скасовує бронювання та повертає оновлений стан запису.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бронювання скасовано",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "404", description = "Бронювання не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Скасування неможливе через поточний стан",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ReservationResponse> deleteReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancel(id));
    }

    @GetMapping("/active")
    @Operation(summary = "Отримати активні бронювання",
            description = "Повертає список бронювань зі статусами, які вважаються активними.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список активних бронювань отримано",
                    content = @Content(schema = @Schema(implementation = ReservationResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<ReservationResponse>> getActiveReservations() {
        return ResponseEntity.ok(reservationService.getActive());
    }
}
