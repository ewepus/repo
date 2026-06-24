package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.events.ClientEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация доменных событий авторов в RabbitMQ.
 *
 * Аналогичен BookEventPublisher — тот же fire-and-forget паттерн.
 */
@Component
public class ClientEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClientEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public ClientEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие «автор создан».
     */
    public void publishCreated(ClientResponse client) {
        var event = new ClientEvent.Created(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getFullName(),
                client.getEmail()
        );
        send(RoutingKeys.CLIENT_CREATED, event);
    }

    /**
     * Публикует событие «автор удалён» с количеством каскадно удалённых книг.
     */
    public void publishDeleted(ClientResponse client, int deletedRoomsCount) {
        var event = new ClientEvent.Deleted(
                client.getId(),
                client.getFullName(),
                deletedRoomsCount
        );
        send(RoutingKeys.CLIENT_DELETED, event);
    }

    private void send(String routingKey, ClientEvent event) {
        try {
            EventEnvelope<ClientEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}
