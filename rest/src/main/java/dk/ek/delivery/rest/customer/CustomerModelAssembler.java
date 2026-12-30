package dk.ek.delivery.rest.customer;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// HATEOAS: turns a customer into a HAL resource with the links that tell the client what it can do next.
// linkTo(methodOn(...)) builds the URL from the controller method, so a URL is never written as text.
@Component
public class CustomerModelAssembler implements RepresentationModelAssembler<Customer, EntityModel<Customer>> {

    @Override
    public EntityModel<Customer> toModel(Customer customer) {
        return EntityModel.of(customer,
                linkTo(methodOn(CustomerController.class).getById(customer.id())).withSelfRel(),
                linkTo(CustomerController.class).withRel(IanaLinkRelations.COLLECTION));
    }
}
