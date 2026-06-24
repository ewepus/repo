package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.demorest.controllers.ClientController;
import edu.rutmiit.demo.demorest.controllers.RoomController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ClientModelAssembler implements RepresentationModelAssembler<ClientResponse, EntityModel<ClientResponse>> {

    @Override
    public EntityModel<ClientResponse> toModel(ClientResponse client) {
        return EntityModel.of(client,
                linkTo(methodOn(ClientController.class).getClientById(client.getId())).withSelfRel(),
                linkTo(methodOn(RoomController.class).getAllRooms(client.getId(), null, null, null, 0, 20)).withRel("books"),
                linkTo(methodOn(ClientController.class).getAllClients(0, 20)).withRel("collection")
        );
    }
}