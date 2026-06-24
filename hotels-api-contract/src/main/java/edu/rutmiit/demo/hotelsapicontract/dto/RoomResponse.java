package edu.rutmiit.demo.hotelsapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.OffsetDateTime;

/**
 * Данные комнаты в ответе API.
 * Расширяет RepresentationModel для поддержки HATEOAS-ссылок — поэтому здесь
 * обычный класс с Lombok, а не record.
 * Поля со значением null не попадают в JSON ответа.
 */
@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "rooms", itemRelation = "room")
@Schema(description = "Информация о комнате")
public class RoomResponse extends RepresentationModel<RoomResponse> {

    @Schema(description = "Уникальный идентификатор комнаты", example = "1")
    private final Long id;

    @Schema(description = "Номер комнаты", example = "777")
    private final Integer seqNumber;

    @Schema(description = "Стоимость комнаты", example = "15000")
    private final Integer price;

    @Schema(description = "Площадь комнаты, м²", example = "50")
    private final Integer area;

    @Schema(description = "Постоялец комнаты")
    private final ClientResponse client;

    @Schema(description = "Момент создания записи в каталоге")
    private final OffsetDateTime createdAt;

    @Schema(description = "Момент последнего обновления записи")
    private final OffsetDateTime updatedAt;
}
