package dk.ek.delivery.rest.customer;

import org.springframework.hateoas.server.core.Relation;

// One row of the "customers" table.
// @Relation names the list in HAL: { "_embedded": { "customers": [ ... ] } }
@Relation(itemRelation = "customer", collectionRelation = "customers")
public record Customer(long id, String name, String email, String city) {
}
