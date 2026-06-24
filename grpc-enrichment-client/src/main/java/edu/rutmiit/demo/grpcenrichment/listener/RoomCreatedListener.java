package edu.rutmiit.demo.grpcenrichment.listener;

import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.grpc.AnalyzeRoomRequest;
import edu.rutmiit.demo.grpc.RoomAnalysisResponse;
import edu.rutmiit.demo.grpc.RoomAnalyticsGrpc;
import edu.rutmiit.demo.grpcenrichment.publisher.EnrichmentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Слушатель событий room.created из RabbitMQ.
 * <p>
 * Десериализация — ручная (как в audit-service), потому что EventEnvelope<T>
 * является generic-типом, и Jackson не может определить конкретный подтип T.
 */
@Component
public class RoomCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(RoomCreatedListener.class);

    private final RoomAnalyticsGrpc.RoomAnalyticsBlockingStub analyticsStub;
    private final EnrichmentEventPublisher enrichmentPublisher;
    private final JsonMapper jsonMapper;

    public RoomCreatedListener(RoomAnalyticsGrpc.RoomAnalyticsBlockingStub analyticsStub,
                               EnrichmentEventPublisher enrichmentPublisher,
                               JsonMapper jsonMapper) {
        this.analyticsStub = analyticsStub;
        this.enrichmentPublisher = enrichmentPublisher;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Обрабатывает событие room.created:
     * 1. Десериализует событие из JSON
     * 2. Формирует gRPC-запрос
     * 3. Вызывает gRPC-сервер (синхронно)
     * 4. Публикует результат как событие room.enriched
     */
    @RabbitListener(queues = "q.enrichment.room-created", messageConverter = "")
    public void handleBookCreated(Message message) {
        try {
            // 1. Парсим JSON-конверт
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            JsonNode payloadNode = root.get("payload");
            RoomEvent.Created roomCreated = jsonMapper.treeToValue(payloadNode, RoomEvent.Created.class);

            log.info("Получено событие room.created: roomId={}, «{}» [eventId={}]",
                    roomCreated.roomId(), roomCreated.seqNumber(), metadata.eventId());

            // 2. Формируем gRPC-запрос
            AnalyzeRoomRequest grpcRequest = AnalyzeRoomRequest.newBuilder()
                    .setRoomId(roomCreated.roomId())
                    .setSeqNumber(roomCreated.seqNumber())
                    .setPrice(roomCreated.price() != null ? roomCreated.price() : 0)
                    .setArea(roomCreated.area() != null ? roomCreated.area() : 0)
                    .setClientName(roomCreated.clientFullName() != null ? roomCreated.clientFullName() : "")
                    .build();

            // 3. Вызываем gRPC-сервер (синхронно)
            log.info("Вызов gRPC: RoomAnalytics.AnalyzeRoom(roomId={})", roomCreated.roomId());
            RoomAnalysisResponse grpcResponse = analyticsStub.analyzeRoom(grpcRequest);

            log.info("gRPC ответ получен: roomId={}, время={}мин, балл={}",
                    grpcResponse.getRoomId(),
                    grpcResponse.getEstimatedStayMinutes(),
                    grpcResponse.getRecommendationScore());

            // 4. Публикуем событие room.enriched
            RoomEvent.Enriched enrichedEvent = new RoomEvent.Enriched(
                    grpcResponse.getRoomId(),
                    roomCreated.seqNumber(),
                    grpcResponse.getEstimatedStayMinutes(),
                    grpcResponse.getRecommendationScore()
            );

            enrichmentPublisher.publishEnriched(enrichedEvent);

            log.info("Комната обогащена: roomId={}, «{}» → room.enriched отправлено",
                    roomCreated.roomId(), roomCreated.seqNumber());

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC ошибка при обогащении комнаты: {} ({})",
                    e.getStatus().getDescription(), e.getStatus().getCode());
            throw new RuntimeException("gRPC-вызов завершился ошибкой", e);

        } catch (Exception e) {
            log.error("Ошибка обработки события room.created: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие room.created", e);
        }
    }
}
