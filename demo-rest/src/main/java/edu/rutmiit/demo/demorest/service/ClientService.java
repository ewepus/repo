package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.hotelsapicontract.dto.*;
import edu.rutmiit.demo.hotelsapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.demorest.event.ClientEventPublisher;
import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    private final InMemoryStorage storage;
    private final RoomService roomService;
    private final ClientEventPublisher eventPublisher;

    public ClientService(InMemoryStorage storage,
                         @Lazy RoomService roomService,
                         ClientEventPublisher eventPublisher) {
        this.storage = storage;
        this.roomService = roomService;
        this.eventPublisher = eventPublisher;
    }

    public PagedResponse<ClientResponse> findAll(int page, int size) {
        List<ClientResponse> all = storage.clients.values().stream()
                .sorted(Comparator.comparingLong(ClientResponse::getId))
                .toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<ClientResponse> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public ClientResponse findById(Long id) {
        return Optional.ofNullable(storage.clients.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    public ClientResponse create(ClientRequest request) {
        long id = storage.clientSequence.incrementAndGet();
        String fullName = request.firstName() + " " + request.lastName();
        ClientResponse client = ClientResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .fullName(fullName)
                .email(request.email())
                .roomsCount(0)
                .build();
        storage.clients.put(id, client);
        eventPublisher.publishCreated(client);
        return client;
    }

    public ClientResponse update(Long id, ClientRequest request) {
        ClientResponse existing = findById(id); // Проверяем, что клиент существует
        String fullName = request.firstName() + " " + request.lastName();
        ClientResponse updatedClient = ClientResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .fullName(fullName)
                .email(request.email())
                .roomsCount(existing.getRoomsCount())
                .build();
        storage.clients.put(id, updatedClient);
        return updatedClient;
    }

    public ClientResponse patchClient(Long id, PatchClientRequest request) {
        ClientResponse existing = findById(id);
        String newFirstName = request.firstName() != null ? request.firstName() : existing.getFirstName();
        String newLastName = request.lastName() != null ? request.lastName() : existing.getLastName();
        ClientResponse updated = ClientResponse.builder()
                .id(id)
                .firstName(newFirstName)
                .lastName(newLastName)
                .fullName(newFirstName + " " + newLastName)
                .email(request.email() != null ? request.email() : existing.getEmail())
                .roomsCount(existing.getRoomsCount())
                .build();
        storage.clients.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        ClientResponse client = findById(id);

        // Считаем книги до каскадного удаления — для события аудита
        int roomsCount = (int) storage.rooms.values().stream()
                .filter(b -> b.getClient() != null && b.getClient().getId().equals(id))
                .count();

        roomService.deleteRoomsByClientId(id);
        storage.clients.remove(id);
        eventPublisher.publishDeleted(client, roomsCount);
    }
}
