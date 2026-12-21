package dk.ek.delivery.rest.root;

import dk.ek.delivery.rest.common.Link;

import java.util.Map;

// The root resource: the entry point of the API. It has no data of its own, only links.
// JSON result: { "_links": { "self": {...}, "customers": {...}, ... } }
public record ApiRoot(Map<String, Link> _links) {
}
