package edu.rutmiit.demo.hotelsapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * DTO для создания или полного обновления клиента (POST / PUT).
 * Все обязательные поля должны присутствовать.
 */
@Schema(description = "Запрос на создание или полное обновление клиента")
public record ClientRequest(

        @Schema(description = "Имя клиента", example = "Лев", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Имя клиента не может быть пустым")
        @Size(max = 100, message = "Имя не может превышать 100 символов")
        String firstName,

        @Schema(description = "Фамилия клиента", example = "Толстой", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Фамилия клиента не может быть пустой")
        @Size(max = 100, message = "Фамилия не может превышать 100 символов")
        String lastName,

        @Schema(description = "Email клиента", example = "tolstoy@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @Email(message = "Некорректный формат email")
        @NotBlank(message = "Email клиента не может быть пустой")
        @Size(max = 255, message = "Email не может превышать 255 символов")
        String email
) {
}