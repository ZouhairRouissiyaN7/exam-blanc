package rouissiya.zouhair.inventory_service.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import rouissiya.zouhair.common_api.dtos.ProductDTO;
import rouissiya.zouhair.common_api.queries.GetProductByIdQuery;
import rouissiya.zouhair.inventory_service.query.entities.Product;
import rouissiya.zouhair.inventory_service.query.queries.GetAllProductsQuery;
import rouissiya.zouhair.inventory_service.query.queries.GetProductsByCategoryQuery;
import rouissiya.zouhair.inventory_service.query.repositories.ProductRepository;

@Component
public class ProductQueryHandler {

    private final ProductRepository productRepository;

    public ProductQueryHandler(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @QueryHandler
    public Product[] on(GetAllProductsQuery query) {
        return productRepository.findAll().toArray(new Product[0]);
    }

    @QueryHandler
    public Product[] on(GetProductsByCategoryQuery query) {
        return productRepository.findByCategoryId(query.categoryId()).toArray(new Product[0]);
    }

    @QueryHandler
    public ProductDTO on(GetProductByIdQuery query) {
        Product product = productRepository.findById(query.productId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + query.productId()));
        return new ProductDTO(product.getId(), product.getName(), product.getPrice(), product.getQuantity(),
                product.getState(), product.getCategory().getId());
    }
}
