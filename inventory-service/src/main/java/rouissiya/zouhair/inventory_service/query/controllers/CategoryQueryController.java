package rouissiya.zouhair.inventory_service.query.controllers;

import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.inventory_service.query.entities.Category;
import rouissiya.zouhair.inventory_service.query.queries.GetAllCategoriesQuery;
import rouissiya.zouhair.inventory_service.query.queries.GetCategoryByIdQuery;

@RestController
@RequestMapping("/query/categories")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class CategoryQueryController {

    private final QueryGateway queryGateway;

    public CategoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<Category[]> allCategories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.instanceOf(Category[].class));
    }

    @GetMapping("/{categoryId}")
    public CompletableFuture<Category> categoryById(@PathVariable String categoryId) {
        return queryGateway.query(new GetCategoryByIdQuery(categoryId), ResponseTypes.instanceOf(Category.class));
    }
}
