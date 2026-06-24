package edu.rutmiit.demo.demorest.storage;

import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, ClientResponse> clients = new ConcurrentHashMap<>();
    public final Map<Long, RoomResponse> rooms = new ConcurrentHashMap<>();

    public final AtomicLong clientSequence = new AtomicLong(0);
    public final AtomicLong roomSequence = new AtomicLong(0);

    @PostConstruct
    public void init() {
        // Создаем клиентов с полным набором полей (демонстрация Lombok @Builder)
        ClientResponse client1 = ClientResponse.builder()
                .id(clientSequence.incrementAndGet())
                .firstName("Лев")
                .lastName("Толстой")
                .fullName("Лев Толстой")
                .email("tolstoy@example.com")
                .roomsCount(2)
                .build();

        ClientResponse client2 = ClientResponse.builder()
                .id(clientSequence.incrementAndGet())
                .firstName("Фёдор")
                .lastName("Достоевский")
                .fullName("Фёдор Достоевский")
                .email("dostoevsky@example.com")
                .roomsCount(0)
                .build();

        clients.put(client1.getId(), client1);
        clients.put(client2.getId(), client2);

        // Создаем комнаты с полным набором полей
        long roomId1 = roomSequence.incrementAndGet();
        rooms.put(roomId1, RoomResponse.builder()
                .id(roomId1)
                .seqNumber(123)
                .price(15000)
                .area(50)
                .client(client1)
                .createdAt(OffsetDateTime.now())
                .build());

        long roomId2 = roomSequence.incrementAndGet();
        rooms.put(roomId2, RoomResponse.builder()
                .id(roomId2)
                .seqNumber(256)
                .price(25000)
                .area(75)
                .client(client1)
                .createdAt(OffsetDateTime.now())
                .build());

        long roomId3 = roomSequence.incrementAndGet();
        rooms.put(roomId3, RoomResponse.builder()
                .id(roomId3)
                .seqNumber(777)
                .price(5000)
                .area(25)
                .createdAt(OffsetDateTime.now())
                .build());
    }
}