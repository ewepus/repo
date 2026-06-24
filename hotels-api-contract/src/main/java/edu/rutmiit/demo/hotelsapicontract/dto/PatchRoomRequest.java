package edu.rutmiit.demo.hotelsapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Запрос для частичного обновления комнаты (PATCH, семантика JSON Merge Patch).
 * <p>
 * Передайте только те поля, которые нужно изменить.
 * Поля, отсутствующие в запросе, десериализуются как null — сервис их не трогает.
 * <p>
 * Ограничение: стандартный Jackson не различает «поле не пришло» и «пришло явно null».
 * В этом контракте оба случая означают «не менять». Для точного различения
 * можно использовать JsonNullable из библиотеки jackson-databind-nullable.
 * <p>
 * Сменить клиента через PATCH нельзя — для этого создайте новую комнату.
 */
@Schema(description = "Частичное обновление комнаты (PATCH). Передайте только те поля, которые нужно изменить. "
        + "Непереданные поля остаются без изменений.")
public record PatchRoomRequest(

        @Schema(description = "Номер комнаты", example = "777")
        @Min(value = 1, message = "Номер комнаты должен быть положительным")
        @NotNull
        Integer seqNumber,

        @Schema(description = "Стоимость комнаты", example = "15000")
        @Min(value = 1, message = "Стоимость комнаты должна быть положительной")
        @NotNull
        Integer price,

        @Schema(description = "Площадь комнаты, м²", example = "50")
        @Min(value = 1, message = "Площадь комнаты должна быть положительной")
        @NotNull
        Integer area
) {
}
