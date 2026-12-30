package dk.ek.delivery.rest.delivery;

import dk.ek.delivery.rest.courier.CourierController;
import dk.ek.delivery.rest.customer.CustomerController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// HATEOAS: the links depend on the state of the delivery (contextual links).
// HAL links have no HTTP method: the relation name ("update", "delete") says what the link is for,
// and a link that is missing means the action is not allowed right now.
@Component
public class DeliveryModelAssembler implements RepresentationModelAssembler<Delivery, EntityModel<Delivery>> {

    @Override
    public EntityModel<Delivery> toModel(Delivery delivery) {
        EntityModel<Delivery> model = EntityModel.of(delivery,
                linkTo(methodOn(DeliveryController.class).getById(delivery.id())).withSelfRel(),
                linkTo(DeliveryController.class).withRel(IanaLinkRelations.COLLECTION),
                linkTo(methodOn(CustomerController.class).getById(delivery.customerId())).withRel("customer"));

        // Only link to a courier if one is assigned.
        if (delivery.courierId() != null) {
            model.add(linkTo(methodOn(CourierController.class).getById(delivery.courierId())).withRel("courier"));
        }
        // Only offer update (PUT) and delete (DELETE) while the delivery can still be changed.
        if (!delivery.status().equals("DELIVERED")) {
            model.add(linkTo(methodOn(DeliveryController.class).update(delivery.id(), null)).withRel("update"));
            model.add(linkTo(methodOn(DeliveryController.class).delete(delivery.id())).withRel("delete"));
        }
        return model;
    }
}
