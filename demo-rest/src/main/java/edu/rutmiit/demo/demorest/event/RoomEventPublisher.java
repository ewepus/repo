package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация доменных событий книг в RabbitMQ.
 * <p>
 * Паттерн: BookService вызывает publish-метод ПОСЛЕ успешного завершения
 * бизнес-операции. Если RabbitMQ недоступен — событие логируется как ошибка,
 * но основная операция (создание/удаление книги) НЕ откатывается.
 * <p>
 * Это паттерн «fire-and-forget» — допустимая потеря события лучше,
 * чем отказ бизнес-операции из-за недоступности брокера.
 * <p>
 * В промышленных системах для гарантированной доставки используют:
 * - Transactional Outbox (запись события в БД в одной транзакции с данными),
 * - Change Data Capture (Debezium/Kafka Connect).
 */
@Component
public class RoomEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RoomEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public RoomEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие «книга создана».
     */
    public void publishCreated(RoomResponse room) {
        var event = new RoomEvent.Created(
                room.getId(),
                room.getSeqNumber(),
                room.getPrice(),
                room.getArea(),
                room.getClient() != null ? room.getClient().getFullName() : "Неизвестен"
        );
        send(RoutingKeys.ROOM_CREATED, event);
    }

    /**
     * Публикует событие «книга обновлена».
     */
    public void publishUpdated(RoomResponse room) {
        var event = new RoomEvent.Updated(
                room.getId(),
                room.getSeqNumber(),
                room.getPrice(),
                room.getArea()
        );
        send(RoutingKeys.ROOM_UPDATED, event);
    }

    /**
     * Публикует событие «книга удалена».
     */
    public void publishDeleted(Long roomId, Integer seqNumber) {
        var event = new RoomEvent.Deleted(roomId, seqNumber);
        send(RoutingKeys.ROOM_DELETED, event);
    }

    /**
     * Отправляет событие в RabbitMQ, обёрнутое в EventEnvelope.
     * <p>
     * convertAndSend:
     * - 1й аргумент: имя exchange
     * - 2й аргумент: routing key (определяет, в какие очереди попадёт сообщение)
     * - 3й аргумент: объект, который Jackson сериализует в JSON
     * <p>
     * try-catch гарантирует, что ошибка публикации не сломает основной бизнес-поток.
     */
    private void send(String routingKey, RoomEvent event) {
        try {
            EventEnvelope<RoomEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}
