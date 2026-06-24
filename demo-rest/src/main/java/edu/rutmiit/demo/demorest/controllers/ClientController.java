package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.hotelsapicontract.dto.*;
import edu.rutmiit.demo.hotelsapicontract.endpoints.ClientApi;
import edu.rutmiit.demo.demorest.assemblers.ClientModelAssembler;
import edu.rutmiit.demo.demorest.assemblers.RoomModelAssembler;
import edu.rutmiit.demo.demorest.service.ClientService;
import edu.rutmiit.demo.demorest.service.RoomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClientController implements ClientApi {

    private final ClientService clientService;
    private final RoomService roomService;
    private final ClientModelAssembler clientModelAssembler;
    private final RoomModelAssembler roomModelAssembler;
    private final PagedResourcesAssembler<ClientResponse> pagedClientsAssembler;
    private final PagedResourcesAssembler<RoomResponse> pagedRoomsAssembler;

    public ClientController(ClientService clientService,
                            RoomService roomService,
                            ClientModelAssembler clientModelAssembler,
                            RoomModelAssembler roomModelAssembler,
                            PagedResourcesAssembler<ClientResponse> pagedClientsAssembler,
                            PagedResourcesAssembler<RoomResponse> pagedRoomsAssembler) {
        this.clientService = clientService;
        this.roomService = roomService;
        this.clientModelAssembler = clientModelAssembler;
        this.roomModelAssembler = roomModelAssembler;
        this.pagedClientsAssembler = pagedClientsAssembler;
        this.pagedRoomsAssembler = pagedRoomsAssembler;
    }

    @Override
    public PagedModel<EntityModel<ClientResponse>> getAllClients(int page, int size) {
        PagedResponse<ClientResponse> paged = clientService.findAll(page, size);
        Page<ClientResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedClientsAssembler.toModel(springPage, clientModelAssembler);
    }

    @Override
    public EntityModel<ClientResponse> getClientById(Long id) {
        return clientModelAssembler.toModel(clientService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<ClientResponse>> createClient(ClientRequest request) {
        ClientResponse created = clientService.create(request);
        EntityModel<ClientResponse> model = clientModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<ClientResponse> updateClient(Long id, ClientRequest request) {
        return clientModelAssembler.toModel(clientService.update(id, request));
    }

    @Override
    public EntityModel<ClientResponse> patchClient(Long id, PatchClientRequest request) {
        return clientModelAssembler.toModel(clientService.patchClient(id, request));
    }

    @Override
    public void deleteClient(Long id) {
        clientService.delete(id);
    }

    @Override
    public PagedModel<EntityModel<RoomResponse>> getRoomsByClient(Long id, int page, int size) {
        // Проверяем что автор существует (выбросит 404 если нет)
        clientService.findById(id);
        PagedResponse<RoomResponse> paged = roomService.findAllRooms(id, null, null, null, page, size);
        Page<RoomResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedRoomsAssembler.toModel(springPage, roomModelAssembler);
    }
}
