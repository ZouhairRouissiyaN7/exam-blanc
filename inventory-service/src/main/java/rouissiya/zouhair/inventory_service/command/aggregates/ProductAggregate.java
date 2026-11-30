package rouissiya.zouhair.inventory_service.command.aggregates;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import rouissiya.zouhair.common_api.enums.ProductState;
import rouissiya.zouhair.common_api.events.ProductCreatedEvent;
import rouissiya.zouhair.common_api.events.ProductStateChangedEvent;
import rouissiya.zouhair.common_api.events.ProductStockUpdatedEvent;
import rouissiya.zouhair.common_api.events.ProductUpdatedEvent;
import rouissiya.zouhair.inventory_service.command.commands.ChangeProductStateCommand;
import rouissiya.zouhair.inventory_service.command.commands.CreateProductCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateProductCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateProductStockCommand;

@Aggregate
@Slf4j
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    protected ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        log.info("CreateProductCommand received");
        validate(command.name(), command.price());
        if (command.quantity() < 0) {
            throw new IllegalArgumentException("The quantity must not be negative");
        }
        ProductState initialState = command.quantity() > 0 ? ProductState.AVAILABLE : ProductState.OUT_OF_STOCK;
        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.id(), command.name(), command.price(), command.quantity(), initialState, command.categoryId()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        log.info("ProductCreatedEvent occurred");
        this.productId = event.productId();
        this.name = event.name();
        this.price = event.price();
        this.quantity = event.quantity();
        this.state = event.state();
        this.categoryId = event.categoryId();
    }

    @CommandHandler
    public void handle(UpdateProductCommand command) {
        log.info("UpdateProductCommand received");
        validate(command.name(), command.price());
        AggregateLifecycle.apply(new ProductUpdatedEvent(
                command.id(), command.name(), command.price(), command.categoryId()));
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        log.info("ProductUpdatedEvent occurred");
        this.name = event.name();
        this.price = event.price();
        this.categoryId = event.categoryId();
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand command) {
        log.info("UpdateProductStockCommand received");
        if (command.quantity() < 0) {
            throw new IllegalArgumentException("The quantity must not be negative");
        }
        if (state == ProductState.ABANDONED) {
            throw new RuntimeException("Product " + command.id() + " is abandoned");
        }
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(command.id(), command.quantity()));
        if (command.quantity() == 0 && state == ProductState.AVAILABLE) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), ProductState.OUT_OF_STOCK));
        }
        if (command.quantity() > 0 && state == ProductState.OUT_OF_STOCK) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), ProductState.AVAILABLE));
        }
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("ProductStockUpdatedEvent occurred");
        this.quantity = event.quantity();
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        log.info("ChangeProductStateCommand received");
        if (state == ProductState.ABANDONED) {
            throw new RuntimeException("Product " + command.id() + " is abandoned");
        }
        if (command.state() == ProductState.AVAILABLE && quantity == 0) {
            throw new RuntimeException("Product " + command.id() + " has no stock");
        }
        AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), command.state()));
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        log.info("ProductStateChangedEvent occurred");
        this.state = event.state();
    }

    private void validate(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The product name is required");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("The price must be positive");
        }
    }
}
