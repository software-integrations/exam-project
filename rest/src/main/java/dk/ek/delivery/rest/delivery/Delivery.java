package dk.ek.delivery.rest.delivery;

import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

// One row of the "deliveries" table. courierId is null until a courier is assigned.
// @Relation names the list in HAL: { "_embedded": { "deliveries": [ ... ] } }
@Relation(itemRelation = "delivery", collectionRelation = "deliveries")
public record Delivery(long id, long customerId, Long courierId, String address, String status,
                       LocalDateTime createdAt) {
}
