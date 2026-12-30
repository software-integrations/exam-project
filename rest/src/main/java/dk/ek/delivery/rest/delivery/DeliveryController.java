package dk.ek.delivery.rest.delivery;

import dk.ek.delivery.rest.common.PageModels;
import dk.ek.delivery.rest.common.Sanitizer;
import dk.ek.delivery.rest.courier.CourierRepository;
import dk.ek.delivery.rest.customer.CustomerRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// Endpoints for the "deliveries" resource: full CRUD.
@RestController
@RequestMapping(DeliveryController.PATH)
public class DeliveryController {

    public static final String PATH = "/api/v1/deliveries";

    private final DeliveryRepository deliveries;
    private final CustomerRepository customers;
    private final CourierRepository couriers;
    private final DeliveryModelAssembler assembler;

    public DeliveryController(DeliveryRepository deliveries, CustomerRepository customers,
                              CourierRepository couriers, DeliveryModelAssembler assembler) {
        this.deliveries = deliveries;
        this.customers = customers;
        this.couriers = couriers;
        this.assembler = assembler;
    }

    // GET /api/v1/deliveries?search=pending&page=1&size=10 -> several deliveries
    @GetMapping
    public PagedModel<EntityModel<Delivery>> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        List<EntityModel<Delivery>> items = deliveries.search(search, page, size).stream()
                .map(assembler::toModel)
                .toList();
        String searchParam = search.isBlank() ? null : search;
        return PageModels.of(items, page, size, deliveries.count(search),
                p -> linkTo(methodOn(DeliveryController.class).list(searchParam, p, size)));
    }

    // GET /api/v1/deliveries/1 -> one delivery
    @GetMapping("/{id}")
    public EntityModel<Delivery> getById(@PathVariable long id) {
        return assembler.toModel(find(id));
    }

    // POST /api/v1/deliveries -> creates a delivery. Answers 201 Created + Location header.
    @PostMapping
    public ResponseEntity<EntityModel<Delivery>> create(@Valid @RequestBody DeliveryRequest request) {
        checkReferences(request);
        long id = deliveries.insert(request.customerId(), request.courierId(),
                Sanitizer.clean(request.address()), request.status());
        EntityModel<Delivery> model = assembler.toModel(find(id));
        // The Location header is the new delivery's "self" link.
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    // PUT /api/v1/deliveries/1 -> replaces the delivery with the data in the body
    @PutMapping("/{id}")
    public EntityModel<Delivery> update(@PathVariable long id, @Valid @RequestBody DeliveryRequest request) {
        checkNotDelivered(find(id));
        checkReferences(request);
        deliveries.update(id, request.customerId(), request.courierId(),
                Sanitizer.clean(request.address()), request.status());
        return assembler.toModel(find(id));
    }

    // DELETE /api/v1/deliveries/1 -> removes the delivery. Answers 204 No Content.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        checkNotDelivered(find(id));
        deliveries.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Finds a delivery or answers 404 Not Found.
    private Delivery find(long id) {
        return deliveries.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery " + id + " not found"));
    }

    // Business rule: a delivered delivery is history and cannot be changed (409 Conflict).
    private void checkNotDelivered(Delivery delivery) {
        if (delivery.status().equals("DELIVERED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A delivered delivery cannot be changed");
        }
    }

    // The customer and the courier in the body must exist (400 Bad Request if not).
    private void checkReferences(DeliveryRequest request) {
        if (customers.findById(request.customerId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer does not exist");
        }
        if (request.courierId() != null && couriers.findById(request.courierId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Courier does not exist");
        }
    }
}
