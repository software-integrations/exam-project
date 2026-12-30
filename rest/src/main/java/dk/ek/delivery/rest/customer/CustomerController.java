package dk.ek.delivery.rest.customer;

import dk.ek.delivery.rest.common.PageModels;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// Endpoints for the "customers" resource. "v1" in the URL is the API version.
@RestController
@RequestMapping(CustomerController.PATH)
public class CustomerController {

    public static final String PATH = "/api/v1/customers";

    private final CustomerRepository customers;
    private final CustomerModelAssembler assembler;

    public CustomerController(CustomerRepository customers, CustomerModelAssembler assembler) {
        this.customers = customers;
        this.assembler = assembler;
    }

    // GET /api/v1/customers?search=anna&page=1&size=10 -> several customers
    @GetMapping
    public PagedModel<EntityModel<Customer>> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        List<EntityModel<Customer>> items = customers.search(search, page, size).stream()
                .map(assembler::toModel)
                .toList();
        // null leaves "search" out of the page links when there is no search.
        String searchParam = search.isBlank() ? null : search;
        return PageModels.of(items, page, size, customers.count(search),
                p -> linkTo(methodOn(CustomerController.class).list(searchParam, p, size)));
    }

    // GET /api/v1/customers/1 -> one customer, or 404 if it does not exist
    @GetMapping("/{id}")
    public EntityModel<Customer> getById(@PathVariable long id) {
        Customer customer = customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found"));
        return assembler.toModel(customer);
    }
}
