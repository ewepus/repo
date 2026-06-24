package edu.rutmiit.demo.hotelsapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * DTO для создания новой комнаты.
 */
@Schema(description = "Запрос на создание комнаты")
public record RoomRequest(

        @Schema(description = "ID постояльца комнаты", example = "1")
        Long clientId,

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