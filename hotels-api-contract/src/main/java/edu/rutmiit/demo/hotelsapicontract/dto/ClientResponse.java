package edu.rutmiit.demo.hotelsapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

/**
 * Данные клиента в ответе API.
 * Расширяет RepresentationModel для поддержки HATEOAS-ссылок — поэтому здесь
 * обычный класс с Lombok, а не record (record не может расширять классы).
 * Поля со значением null не попадают в JSON ответа.
 */
@Getter
@Builder
@EqualsAndHashCode(callSuper = false) // не включаем HATEOAS-ссылки в сравнение equals
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "clients", itemRelation = "client")
@Schema(description = "Информация о клиента")
public class ClientResponse extends RepresentationModel<ClientResponse> {

    @Schema(description = "Уникальный идентификатор клиента", example = "1")
    private final Long id;

    @Schema(description = "Имя клиента", example = "Лев")
    private final String firstName;

    @Schema(description = "Фамилия клиента", example = "Толстой")
    private final String lastName;

    @Schema(description = "Полное имя (firstName + lastName)", example = "Лев Толстой")
    private final String fullName;

    @Schema(description = "Email клиента", example = "tolstoy@example.com")
    private final String email;

    @Schema(description = "Общее количество комнат клиента в каталоге", example = "3")
    private final Integer roomsCount;
}