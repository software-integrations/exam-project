package dk.ek.delivery.rest.courier;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// HATEOAS: turns a courier into a HAL resource with its links.
@Component
public class CourierModelAssembler implements RepresentationModelAssembler<Courier, EntityModel<Courier>> {

    @Override
    public EntityModel<Courier> toModel(Courier courier) {
        return EntityModel.of(courier,
                linkTo(methodOn(CourierController.class).getById(courier.id())).withSelfRel(),
                linkTo(CourierController.class).withRel(IanaLinkRelations.COLLECTION));
    }
}
