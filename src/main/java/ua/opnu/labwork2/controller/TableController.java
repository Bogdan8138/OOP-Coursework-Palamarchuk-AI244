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
import ua.opnu.labwork2.dto.TableCreateRequest;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.dto.TableUpdateRequest;
import ua.opnu.labwork2.exception.ApiErrorResponse;
import ua.opnu.labwork2.service.TableService;

@RestController
@RequestMapping("/tables")
@Tag(name = "Столики", description = "Операції для керування столиками ресторанів")
public class TableController {
    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping
    @Operation(summary = "Створити столик",
            description = "Додає новий столик до ресторану з перевіркою місткості та зв'язаного ресторану.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Столик створено",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableResponse> createTable(@Valid @RequestBody TableCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableService.create(request));
    }

    @GetMapping
    @Operation(summary = "Отримати всі столики",
            description = "Повертає список усіх столиків.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список столиків отримано",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<TableResponse>> getAllTables() {
        return ResponseEntity.ok(tableService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати столик за id",
            description = "Повертає інформацію про столик за ідентифікатором.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Столик знайдено",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "404", description = "Столик не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити столик",
            description = "Оновлює параметри столика та перевіряє коректність зв'язків.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Столик оновлено",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Столик або ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableResponse> updateTable(@PathVariable Long id, @Valid @RequestBody TableUpdateRequest request) {
        return ResponseEntity.ok(tableService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити столик",
            description = "Видаляє столик за id, якщо немає пов'язаних активних бронювань.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Столик видалено"),
            @ApiResponse(responseCode = "404", description = "Столик не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Неможливо видалити через пов'язані бронювання",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Отримати столики ресторану",
            description = "Повертає столики, що належать вказаному ресторану.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список столиків ресторану отримано",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(tableService.getByRestaurant(restaurantId));
    }
}
