package edu.rutmiit.demo.hotelsapicontract.endpoints;

import edu.rutmiit.demo.hotelsapicontract.config.HotelsApiContractConfig;
import edu.rutmiit.demo.hotelsapicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контракт API для управления комнатами.
 * Реализующий контроллер в сервисе должен имплементировать этот интерфейс.
 */
@Tag(name = "Rooms", description = "Управление комнатами в каталоге")
@RequestMapping(
        value = "/api/rooms",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface RoomApi {

    @Operation(
            summary = "Получить комнату по ID",
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната найдена")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<RoomResponse> getRoomById(
            @Parameter(description = "ID комнаты", required = true, example = "1") @PathVariable Long id
    );

    @Operation(
            summary = "Список комнат",
            description = """
                    Возвращает постраничный список комнат с HATEOAS-ссылками.
                    Поддерживает комбинирование фильтров: clientId, seqNumber, price, area
                    можно передавать одновременно.
                    """,
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Постраничный список комнат")
    @GetMapping
    PagedModel<EntityModel<RoomResponse>> getAllRooms(
            @Parameter(description = "Фильтр по ID постояльца") @RequestParam(required = false) Long clientId,
            @Parameter(description = "Фильтр по номеру комнаты", example = "777") @RequestParam(required = false) Integer seqNumber,
            @Parameter(description = "Фильтр по стоимости комнаты", example = "15000") @RequestParam(required = false) Integer price,
            @Parameter(description = "Фильтр по площади комнаты", example = "50") @RequestParam(required = false) Integer area,
            @Parameter(description = "Номер страницы (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(
            summary = "Создать комнату",
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201", description = "Комната создана. Location header содержит URI нового ресурса.")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Клиент с указанным clientId не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Комната с таким seqNumber уже существует",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest request);

    @Operation(
            summary = "Полное обновление комнаты (PUT)",
            description = "Заменяет все поля комнаты. Клиента изменить нельзя. "
                    + "Для обновления отдельных полей используйте PATCH.",
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Комната с таким seqNumber уже существует",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> updateRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody UpdateRoomRequest request
    );

    @Operation(
            summary = "Частичное обновление комнаты (PATCH)",
            description = """
                    Обновляет только переданные поля (семантика JSON Merge Patch, RFC 7396).
                    Непереданные поля остаются без изменений. Постояльца комнаты изменить нельзя.
                    """,
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Комната с таким seqNumber уже существует",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> patchRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody PatchRoomRequest request
    );

    @Operation(
            summary = "Удалить комнату",
            security = @SecurityRequirement(name = HotelsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Комната удалена")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1") @PathVariable Long id
    );
}

  