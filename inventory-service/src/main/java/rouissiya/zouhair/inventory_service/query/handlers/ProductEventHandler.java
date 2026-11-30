package rouissiya.zouhair.inventory_service.query.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import rouissiya.zouhair.common_api.events.ProductCreatedEvent;
import rouissiya.zouhair.common_api.events.ProductStateChangedEvent;
import rouissiya.zouhair.common_api.events.ProductStockUpdatedEvent;
import rouissiya.zouhair.common_api.events.ProductUpdatedEvent;
import rouissiya.zouhair.inventory_service.query.entities.Category;
import rouissiya.zouhair.inventory_service.query.entities.Product;
import rouissiya.zouhair.inventory_service.query.repositories.CategoryRepository;
import rouissiya.zouhair.inventory_service.query.repositories.ProductRepository;

@Service
@Slf4j
public class ProductEventHandler {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductEventHandler(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("QUERY SIDE: ProductCreatedEvent received");
        Category category = categoryRepository.findById(event.categoryId()).orElseThrow();
        productRepository.save(Product.builder()
                .id(event.productId())
                .name(event.name())
                .price(event.price())
                .quantity(event.quantity())
                .state(event.state())
                .category(category)
                .build());
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        log.info("QUERY SIDE: ProductUpdatedEvent received");
        Product product = productRepository.findById(event.productId()).orElseThrow();
        Category category = categoryRepository.findById(event.categoryId()).orElseThrow();
        product.setName(event.name());
        product.setPrice(event.price());
        product.setCategory(category);
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("QUERY SIDE: ProductStockUpdatedEvent received");
        Product product = productRepository.findById(event.productId()).orElseThrow();
        product.setQuantity(event.quantity());
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        log.info("QUERY SIDE: ProductStateChangedEvent received");
        Product product = productRepository.findById(event.productId()).orElseThrow();
        product.setState(event.state());
        productRepository.save(product);
    }
}
