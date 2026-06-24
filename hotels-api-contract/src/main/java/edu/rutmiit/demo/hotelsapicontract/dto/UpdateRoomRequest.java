package edu.rutmiit.demo.hotelsapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Запрос для полного обновления комнаты (PUT).
 * <p>
 * Все обязательные поля должны быть переданы.
 * Клиента изменить нельзя — для смены клиента создайте новую комнату.
 * Для изменения только отдельных полей используйте PATCH (PatchRoomRequest).
 */
@Schema(description = "Полное обновление комнаты (PUT). Все обязательные поля должны присутствовать. "
        + "Постоялец комнаты не меняется.")
public record UpdateRoomRequest(

        @Schema(description = "Номер комнаты", example = "777", requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = 1, message = "Номер комнаты должен быть положительным")
        @NotNull
        Integer seqNumber,

        @Schema(description = "Стоимость комнаты", example = "15000", requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = 1, message = "Стоимость комнаты должна быть положительной")
        @NotNull
        Integer price,

        @Schema(description = "Площадь комнаты, м²", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = 1, message = "Площадь комнаты должна быть положительной")
        @NotNull
        Integer area
) {
}