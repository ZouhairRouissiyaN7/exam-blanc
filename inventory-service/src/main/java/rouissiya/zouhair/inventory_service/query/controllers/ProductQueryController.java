package rouissiya.zouhair.inventory_service.query.controllers;

import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.common_api.dtos.ProductDTO;
import rouissiya.zouhair.common_api.queries.GetProductByIdQuery;
import rouissiya.zouhair.inventory_service.query.entities.Product;
import rouissiya.zouhair.inventory_service.query.queries.GetAllProductsQuery;
import rouissiya.zouhair.inventory_service.query.queries.GetProductsByCategoryQuery;

@RestController
@RequestMapping("/query/products")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class ProductQueryController {

    private final QueryGateway queryGateway;

    public ProductQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<Product[]> allProducts() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.instanceOf(Product[].class));
    }

    @GetMapping("/category/{categoryId}")
    public CompletableFuture<Product[]> productsByCategory(@PathVariable String categoryId) {
        return queryGateway.query(new GetProductsByCategoryQuery(categoryId), ResponseTypes.instanceOf(Product[].class));
    }

    @GetMapping("/{productId}")
    public CompletableFuture<ProductDTO> productById(@PathVariable String productId) {
        return queryGateway.query(new GetProductByIdQuery(productId), ResponseTypes.instanceOf(ProductDTO.class));
    }
}
