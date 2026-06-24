package edu.rutmiit.demo.grpcenrichment.publisher;

import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация событий обогащения (book.enriched) в RabbitMQ.
 * <p>
 * Аналогичен BookEventPublisher в demo-rest, но публикует другой тип события.
 * Паттерн fire-and-forget: если RabbitMQ недоступен, ошибка логируется,
 * но gRPC-вызов уже выполнен — результат не теряется полностью.
 */
@Component
public class EnrichmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentEventPublisher.class);
    private static final String SOURCE = "grpc-enrichment-client";

    private final RabbitTemplate rabbitTemplate;

    public EnrichmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие book.enriched с результатами gRPC-аналитики.
     */
    public void publishEnriched(RoomEvent.Enriched enrichedEvent) {
        try {
            EventEnvelope<RoomEvent> envelope = EventEnvelope.wrap(
                    enrichedEvent, SOURCE, RoutingKeys.ROOM_ENRICHED);

            rabbitTemplate.convertAndSend(
                    RoutingKeys.EXCHANGE,
                    RoutingKeys.ROOM_ENRICHED,
                    envelope);

            log.info("Событие отправлено: {} [roomId={}, eventId={}]",
                    RoutingKeys.ROOM_ENRICHED,
                    enrichedEvent.roomId(),
                    envelope.metadata().eventId());

        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}",
                    RoutingKeys.ROOM_ENRICHED, e.getMessage());
        }
    }
}
