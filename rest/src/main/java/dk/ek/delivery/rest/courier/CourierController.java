package dk.ek.delivery.rest.courier;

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

// Endpoints for the "couriers" resource.
@RestController
@RequestMapping(CourierController.PATH)
public class CourierController {

    public static final String PATH = "/api/v1/couriers";

    private final CourierRepository couriers;
    private final CourierModelAssembler assembler;

    public CourierController(CourierRepository couriers, CourierModelAssembler assembler) {
        this.couriers = couriers;
        this.assembler = assembler;
    }

    // GET /api/v1/couriers?search=van&page=1&size=10 -> several couriers
    @GetMapping
    public PagedModel<EntityModel<Courier>> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        List<EntityModel<Courier>> items = couriers.search(search, page, size).stream()
                .map(assembler::toModel)
                .toList();
        String searchParam = search.isBlank() ? null : search;
        return PageModels.of(items, page, size, couriers.count(search),
                p -> linkTo(methodOn(CourierController.class).list(searchParam, p, size)));
    }

    // GET /api/v1/couriers/1 -> one courier, or 404 if it does not exist
    @GetMapping("/{id}")
    public EntityModel<Courier> getById(@PathVariable long id) {
        Courier courier = couriers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Courier " + id + " not found"));
        return assembler.toModel(courier);
    }
}
