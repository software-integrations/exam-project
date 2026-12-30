package dk.ek.delivery.rest.courier;

import org.springframework.hateoas.server.core.Relation;

// One row of the "couriers" table.
// @Relation names the list in HAL: { "_embedded": { "couriers": [ ... ] } }
@Relation(itemRelation = "courier", collectionRelation = "couriers")
public record Courier(long id, String name, String vehicle, String phone) {
}
