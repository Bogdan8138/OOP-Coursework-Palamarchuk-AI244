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
import ua.opnu.labwork2.dto.RestaurantCreateRequest;
import ua.opnu.labwork2.dto.RestaurantResponse;
import ua.opnu.labwork2.dto.RestaurantUpdateRequest;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.exception.ApiErrorResponse;
import ua.opnu.labwork2.service.RestaurantService;

@RestController
@RequestMapping("/restaurants")
@Tag(name = "Ресторани", description = "Операції для керування ресторанами та отримання пов'язаних столиків")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    @Operation(summary = "Створити ресторан",
            description = "Створює новий ресторан. Перевіряються обов'язкові поля, довжина текстових значень і межі рейтингу (0..5).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ресторан успішно створено",
                    content = @Content(schema = @Schema(implementation = RestaurantResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт даних (дублікат або порушення бізнес-правил)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.create(request));
    }

    @GetMapping
    @Operation(summary = "Отримати всі ресторани",
            description = "Повертає повний список ресторанів системи.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список ресторанів отримано",
                    content = @Content(schema = @Schema(implementation = RestaurantResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати ресторан за id",
            description = "Повертає інформацію про конкретний ресторан за його ідентифікатором.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ресторан знайдено",
                    content = @Content(schema = @Schema(implementation = RestaurantResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний параметр запиту",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити ресторан",
            description = "Оновлює дані ресторану за id. Перевіряються обмеження DTO та існування ресторану.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Дані ресторану оновлено",
                    content = @Content(schema = @Schema(implementation = RestaurantResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт даних",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<RestaurantResponse> updateRestaurant(@PathVariable Long id,
                                                               @Valid @RequestBody RestaurantUpdateRequest request) {
        return ResponseEntity.ok(restaurantService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити ресторан",
            description = "Видаляє ресторан за id. Якщо є пов'язані активні записи, повертається помилка конфлікту.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ресторан видалено"),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Неможливо видалити через пов'язані дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tables")
    @Operation(summary = "Отримати столики ресторану",
            description = "Повертає список столиків, що належать конкретному ресторану.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список столиків отримано",
                    content = @Content(schema = @Schema(implementation = TableResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ресторан не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getTables(id));
    }
}
