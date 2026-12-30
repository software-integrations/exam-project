package dk.ek.delivery.rest.common;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.LinkRelation;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

// Builds one page of a collection in HAL format: the items in "_embedded",
// the paging numbers in "page", and links to the other pages in "_links".
public class PageModels {

    // linkToPage gives the link to page n, e.g. /api/v1/customers?page=2&size=5
    public static <T> PagedModel<EntityModel<T>> of(List<EntityModel<T>> items, int page, int size,
                                                     long totalItems, IntFunction<WebMvcLinkBuilder> linkToPage) {
        int totalPages = (int) Math.ceil((double) totalItems / size);

        List<Link> links = new ArrayList<>();
        links.add(pageLink(linkToPage, page, IanaLinkRelations.SELF));
        links.add(pageLink(linkToPage, 1, IanaLinkRelations.FIRST));
        // Contextual links: "prev" and "next" only exist when there is such a page.
        if (page > 1) {
            links.add(pageLink(linkToPage, page - 1, IanaLinkRelations.PREV));
        }
        if (page < totalPages) {
            links.add(pageLink(linkToPage, page + 1, IanaLinkRelations.NEXT));
        }
        if (totalPages > 0) {
            links.add(pageLink(linkToPage, totalPages, IanaLinkRelations.LAST));
        }

        // "number" is our page number, and it starts at 1 (page=1 is the first page).
        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(size, page, totalItems, totalPages);
        return PagedModel.of(items, metadata, links);
    }

    // expand() removes an unused optional parameter: without a search, Spring would
    // otherwise write a URI template like "...?page=2&size=5{&search}".
    private static Link pageLink(IntFunction<WebMvcLinkBuilder> linkToPage, int page, LinkRelation rel) {
        return linkToPage.apply(page).withRel(rel).expand();
    }
}
