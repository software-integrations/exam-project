package dk.ek.delivery.rest.root;

import dk.ek.delivery.rest.auth.AuthController;
import dk.ek.delivery.rest.courier.CourierController;
import dk.ek.delivery.rest.customer.CustomerController;
import dk.ek.delivery.rest.delivery.DeliveryController;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// Endpoints for the root of the API. A client starts here and follows the links,
// so it never has to build the URLs itself (HATEOAS).
@RestController
@RequestMapping(ApiRootController.PATH)
public class ApiRootController {

    // The base path of version 1 of the API.
    public static final String PATH = "/api/v1";

    // GET /api/v1 -> links to the collections and to login. No data of its own, only links.
    @GetMapping
    public RepresentationModel<?> root() {
        return new RepresentationModel<>(List.of(
                linkTo(ApiRootController.class).withSelfRel(),
                linkTo(CustomerController.class).withRel("customers"),
                linkTo(CourierController.class).withRel("couriers"),
                linkTo(DeliveryController.class).withRel("deliveries"),
                linkTo(methodOn(AuthController.class).login(null)).withRel("login")));
    }
}
