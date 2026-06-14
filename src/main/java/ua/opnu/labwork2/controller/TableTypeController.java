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
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.dto.TableTypeCreateRequest;
import ua.opnu.labwork2.dto.TableTypeResponse;
import ua.opnu.labwork2.dto.TableTypeUpdateRequest;
import ua.opnu.labwork2.exception.ApiErrorResponse;
import ua.opnu.labwork2.service.TableTypeService;

@RestController
@Tag(name = "Типи столиків", description = "Операції для керування типами столиків та їх призначенням")
public class TableTypeController {
    private final TableTypeService tableTypeService;

    public TableTypeController(TableTypeService tableTypeService) {
        this.tableTypeService = tableTypeService;
    }

    @PostMapping("/table-types")
    @Operation(summary = "Створити тип столика",
            description = "Створює новий тип столика з назвою та описом.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Тип столика створено",
                    content = @Content(schema = @Schema(implementation = TableTypeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт даних (дублікат типу)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableTypeResponse> createTableType(@Valid @RequestBody TableTypeCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableTypeService.create(request));
    }

    @GetMapping("/table-types")
    @Operation(summary = "Отримати всі типи столиків",
            description = "Повертає список типів столиків.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список типів отримано",
                    content = @Content(schema = @Schema(implementation = TableTypeResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<TableTypeResponse>> getAllTableTypes() {
        return ResponseEntity.ok(tableTypeService.getAll());
    }

    @GetMapping("/table-types/{id}")
    @Operation(summary = "Отримати тип столика за id",
            description = "Повертає тип столика за ідентифікатором.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тип столика знайдено",
                    content = @Content(schema = @Schema(implementation = TableTypeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Тип столика не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableTypeResponse> getTableTypeById(@PathVariable Long id) {
        return ResponseEntity.ok(tableTypeService.getById(id));
    }

    @PutMapping("/table-types/{id}")
    @Operation(summary = "Оновити тип столика",
            description = "Оновлює назву та опис типу столика.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тип столика оновлено",
                    content = @Content(schema = @Schema(implementation = TableTypeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Тип столика не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableTypeResponse> updateTableType(@PathVariable Long id,
                                                             @Valid @RequestBody TableTypeUpdateRequest request) {
        return ResponseEntity.ok(tableTypeService.update(id, request));
    }

    @DeleteMapping("/table-types/{id}")
    @Operation(summary = "Видалити тип столика",
            description = "Видаляє тип столика, якщо він не порушує бізнес-обмеження.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Тип столика видалено"),
            @ApiResponse(responseCode = "404", description = "Тип столика не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Неможливо видалити через пов'язані дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteTableType(@PathVariable Long id) {
        tableTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/tables/{id}/types/{typeId}")
    @Operation(summary = "Призначити тип столику",
            description = "Додає тип до столика за їхніми ідентифікаторами.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тип успішно призначено",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "404", description = "Столик або тип не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Тип уже призначено або конфлікт операції",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableResponse> assignTypeToTable(@PathVariable Long id, @PathVariable Long typeId) {
        return ResponseEntity.ok(tableTypeService.assignTypeToTable(id, typeId));
    }

    @DeleteMapping("/tables/{id}/types/{typeId}")
    @Operation(summary = "Видалити тип у столика",
            description = "Видаляє призначений тип у столика.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тип успішно видалено зі столика",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "404", description = "Столик або тип не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Операція суперечить бізнес-правилам",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TableResponse> removeTypeFromTable(@PathVariable Long id, @PathVariable Long typeId) {
        return ResponseEntity.ok(tableTypeService.removeTypeFromTable(id, typeId));
    }
}
