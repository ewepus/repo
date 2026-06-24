package edu.rutmiit.demo.notificationservice.listener;

import edu.rutmiit.demo.events.*;
import edu.rutmiit.demo.notificationservice.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Слушатель всех доменных событий из RabbitMQ.
 * <p>
 * Получает события из очереди q.notifications.all (binding "#"),
 * формирует человекочитаемое JSON-уведомление и рассылает
 * всем подключённым WebSocket-клиентам через NotificationWebSocketHandler.
 * <p>
 * Дедупликация — по eventId (на случай повторной доставки RabbitMQ).
 */
@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final NotificationWebSocketHandler webSocketHandler;
    private final JsonMapper jsonMapper;

    /**
     * Набор обработанных eventId для дедупликации.
     */
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler,
                                     JsonMapper jsonMapper) {
        this.webSocketHandler = webSocketHandler;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.notifications.all", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            // Парсим метаданные
            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            // Дедупликация по eventId 
            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }

            // Формируем уведомление
            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType());
            String description = buildDescription(metadata.eventType(), payloadNode);
            String icon = resolveIcon(metadata.eventType());
            String level = resolveLevel(metadata.eventType());

            // JSON для WebSocket-клиента 
            String notificationJson = jsonMapper.writeValueAsString(
                    new NotificationPayload(
                            "NOTIFICATION",
                            metadata.eventId(),
                            metadata.eventType(),
                            title,
                            description,
                            icon,
                            level,
                            metadata.source(),
                            metadata.timestamp().toString(),
                            Instant.now().toString()
                    )
            );

            // Broadcast в WebSocket
            webSocketHandler.broadcast(notificationJson);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    // Формирование заголовка уведомления

    private String buildTitle(String eventType) {
        return switch (eventType) {
            case "room.created" -> "Новая комната";
            case "room.updated" -> "Комната обновлена";
            case "room.deleted" -> "Комната удалена";
            case "room.enriched" -> "Аналитика комнаты";
            case "client.created" -> "Новый клиент";
            case "client.deleted" -> "Клиент удалён";
            default -> "Событие: " + eventType;
        };
    }

    // Формирование описания

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            return switch (eventType) {
                case "room.created" -> {
                    RoomEvent.Created e = jsonMapper.treeToValue(payload, RoomEvent.Created.class);
                    yield "Создана комната id=%d (номер: %s), клиент: %s".formatted(
                            e.roomId(), e.seqNumber(), e.clientFullName());
                }
                case "room.updated" -> {
                    RoomEvent.Updated e = jsonMapper.treeToValue(payload, RoomEvent.Updated.class);
                    yield "Обновлена комната id=%d «%s»".formatted(e.roomId(), e.seqNumber());
                }
                case "room.deleted" -> {
                    RoomEvent.Deleted e = jsonMapper.treeToValue(payload, RoomEvent.Deleted.class);
                    yield "Удалена комната id=%d «%s»".formatted(e.roomId(), e.seqNumber());
                }
                case "room.enriched" -> {
                    RoomEvent.Enriched e = jsonMapper.treeToValue(payload, RoomEvent.Enriched.class);
                    yield "Комната id=%d «%s» — посещение: %dмин, балл: %.1f".formatted(
                            e.roomId(), e.seqNumber(), e.estimatedStayMinutes(),
                            e.recommendationScore());
                }
                case "client.created" -> {
                    ClientEvent.Created e = jsonMapper.treeToValue(payload, ClientEvent.Created.class);
                    yield "Создан клиент «%s» (почта: %s)".formatted(
                            e.fullName(), e.email());
                }
                case "client.deleted" -> {
                    ClientEvent.Deleted e = jsonMapper.treeToValue(payload, ClientEvent.Deleted.class);
                    yield "Удалён клиент «%s» (удалено комнат: %d)".formatted(
                            e.fullName(), e.deletedRoomsCount());
                }
                default -> "Неизвестное событие: " + eventType;
            };
        } catch (Exception e) {
            return "Событие " + eventType + " (ошибка парсинга)";
        }
    }

    // Иконка по типу события

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case "room.created" -> "book-plus";
            case "room.updated" -> "book-edit";
            case "room.deleted" -> "book-remove";
            case "room.enriched" -> "analytics";
            case "client.created" -> "user-plus";
            case "client.deleted" -> "user-remove";
            default -> "bell";
        };
    }

    // Уровень уведомления

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case "room.deleted", "client.deleted" -> "warning";
            case "room.enriched" -> "info";
            default -> "success";
        };
    }

    /**
     * Payload уведомления для WebSocket.
     */
    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {
    }
}
