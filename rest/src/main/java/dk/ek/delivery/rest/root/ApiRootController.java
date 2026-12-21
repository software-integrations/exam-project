package dk.ek.delivery.rest.root;

import dk.ek.delivery.rest.auth.AuthController;
import dk.ek.delivery.rest.common.Link;
import dk.ek.delivery.rest.courier.CourierController;
import dk.ek.delivery.rest.customer.CustomerController;
import dk.ek.delivery.rest.delivery.DeliveryController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// Endpoints for the root of the API. A client starts here and follows the links,
// so it never has to build the URLs itself (HATEOAS).
@RestController
@RequestMapping(ApiRootController.PATH)
public class ApiRootController {

    // The base path of version 1 of the API.
    public static final String PATH = "/api/v1";

    // GET /api/v1 -> links to the collections and to login
    @GetMapping
    public ApiRoot root() {
        Map<String, Link> links = new LinkedHashMap<>();
        links.put("self", Link.get(PATH));
        links.put("customers", Link.get(CustomerController.PATH));
        links.put("couriers", Link.get(CourierController.PATH));
        links.put("deliveries", Link.get(DeliveryController.PATH));
        links.put("login", new Link(AuthController.PATH + "/login", "POST"));
        return new ApiRoot(links);
    }
}
