package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.hotelsapicontract.dto.*;
import edu.rutmiit.demo.hotelsapicontract.endpoints.RoomApi;
import edu.rutmiit.demo.demorest.assemblers.RoomModelAssembler;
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
public class RoomController implements RoomApi {

    private final RoomService roomService;
    private final RoomModelAssembler roomModelAssembler;
    private final PagedResourcesAssembler<RoomResponse> pagedResourcesAssembler;

    public RoomController(RoomService roomService, RoomModelAssembler roomModelAssembler,
                          PagedResourcesAssembler<RoomResponse> pagedResourcesAssembler) {
        this.roomService = roomService;
        this.roomModelAssembler = roomModelAssembler;
        this.pagedResourcesAssembler = pagedResourcesAssembler;
    }

    @Override
    public EntityModel<RoomResponse> getRoomById(Long id) {
        return roomModelAssembler.toModel(roomService.findRoomById(id));
    }

    @Override
    public PagedModel<EntityModel<RoomResponse>> getAllRooms(Long clientId, Integer seqNumber, Integer price, Integer area,
                                                             int page, int size) {
        PagedResponse<RoomResponse> paged = roomService.findAllRooms(clientId, seqNumber, price, area, page, size);
        Page<RoomResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedResourcesAssembler.toModel(springPage, roomModelAssembler);
    }

    @Override
    public ResponseEntity<EntityModel<RoomResponse>> createRoom(RoomRequest request) {
        RoomResponse created = roomService.createRoom(request);
        EntityModel<RoomResponse> model = roomModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<RoomResponse> updateRoom(Long id, UpdateRoomRequest request) {
        return roomModelAssembler.toModel(roomService.updateRoom(id, request));
    }

    @Override
    public EntityModel<RoomResponse> patchRoom(Long id, PatchRoomRequest request) {
        return roomModelAssembler.toModel(roomService.patchRoom(id, request));
    }

    @Override
    public void deleteRoom(Long id) {
        roomService.deleteRoom(id);
    }
}