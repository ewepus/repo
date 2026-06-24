package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.hotelsapicontract.dto.*;
import edu.rutmiit.demo.hotelsapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.demorest.event.RoomEventPublisher;
import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class RoomService {

    private final InMemoryStorage storage;
    private final ClientService clientService;
    private final RoomEventPublisher eventPublisher;

    public RoomService(InMemoryStorage storage,
                       @Lazy ClientService clientService,
                       RoomEventPublisher eventPublisher) {
        this.storage = storage;
        this.clientService = clientService;
        this.eventPublisher = eventPublisher;
    }

    public RoomResponse findRoomById(Long id) {
        return Optional.ofNullable(storage.rooms.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
    }

    public PagedResponse<RoomResponse> findAllRooms(Long clientId, Integer seqNumber, Integer price, Integer area,
                                                    int page, int size) {
        Stream<RoomResponse> stream = storage.rooms.values().stream()
                .sorted((b1, b2) -> b1.getId().compareTo(b2.getId()));

        if (clientId != null) {
            stream = stream.filter(b -> b.getClient() != null && b.getClient().getId().equals(clientId));
        }
        stream = stream.filter(b -> Objects.equals(seqNumber, b.getSeqNumber()));
        stream = stream.filter(b -> Objects.equals(price, b.getPrice()));
        stream = stream.filter(b -> Objects.equals(area, b.getArea()));

        List<RoomResponse> allRooms = stream.toList();
        int totalElements = allRooms.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<RoomResponse> content = (from >= totalElements) ? List.of() : allRooms.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }


    public RoomResponse createRoom(RoomRequest request) {
        ClientResponse client = clientService.findById(request.clientId());

        long id = storage.roomSequence.incrementAndGet();
        RoomResponse room = RoomResponse.builder()
                .id(id)
                .seqNumber(request.seqNumber())
                .price(request.price())
                .area(request.area())
                .client(client)
                .createdAt(OffsetDateTime.now())
                .build();
        storage.rooms.put(id, room);
        // Публикуем доменное событие ПОСЛЕ успешного сохранения.
        // Если RabbitMQ недоступен — книга всё равно создана, событие просто потеряется.
        eventPublisher.publishCreated(room);
        return room;
    }

    public RoomResponse updateRoom(Long id, UpdateRoomRequest request) {
        RoomResponse existing = findRoomById(id);

        RoomResponse updated = RoomResponse.builder()
                .id(id)
                .seqNumber(request.seqNumber())
                .price(request.price())
                .area(request.area())
                .client(existing.getClient())
                .createdAt(existing.getCreatedAt())
                .updatedAt(OffsetDateTime.now())
                .build();
        storage.rooms.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public RoomResponse patchRoom(Long id, PatchRoomRequest request) {
        RoomResponse existing = findRoomById(id);

        RoomResponse updated = RoomResponse.builder()
                .id(id)
                .seqNumber(request.seqNumber() != null ? request.seqNumber() : existing.getSeqNumber())
                .price(request.price() != null ? request.price() : existing.getPrice())
                .area(request.area() != null ? request.area() : existing.getArea())
                .client(existing.getClient())
                .createdAt(existing.getCreatedAt())
                .updatedAt(OffsetDateTime.from(LocalDateTime.now()))
                .build();
        storage.rooms.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public void deleteRoom(Long id) {
        RoomResponse room = findRoomById(id);
        storage.rooms.remove(id);
        eventPublisher.publishDeleted(id, room.getSeqNumber());
    }

    public void deleteRoomsByClientId(Long clientId) {
        List<Long> toDelete = storage.rooms.values().stream()
                .filter(b -> b.getClient() != null && b.getClient().getId().equals(clientId))
                .map(RoomResponse::getId)
                .toList();
        toDelete.forEach(storage.rooms::remove);
    }
}
