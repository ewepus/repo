package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import edu.rutmiit.demo.demorest.controllers.ClientController;
import edu.rutmiit.demo.demorest.controllers.RoomController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RoomModelAssembler implements RepresentationModelAssembler<RoomResponse, EntityModel<RoomResponse>> {

    @Override
    public EntityModel<RoomResponse> toModel(RoomResponse room) {
        EntityModel<RoomResponse> model = EntityModel.of(room,
                linkTo(methodOn(RoomController.class).getRoomById(room.getId())).withSelfRel(),
                linkTo(methodOn(RoomController.class).getAllRooms(null, null, null, null, 0, 20)).withRel("collection")
        );
        if (room.getClient() != null) {
            model.add(linkTo(methodOn(ClientController.class)
                    .getClientById(room.getClient().getId())).withRel("client"));
        }
        return model;
    }
}
