package rouissiya.zouhair.inventory_service.command.controllers;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.inventory_service.command.commands.ChangeProductStateCommand;
import rouissiya.zouhair.inventory_service.command.commands.CreateProductCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateProductCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateProductStockCommand;
import rouissiya.zouhair.inventory_service.command.dto.ChangeProductStateRequestDTO;
import rouissiya.zouhair.inventory_service.command.dto.CreateProductRequestDTO;
import rouissiya.zouhair.inventory_service.command.dto.UpdateProductRequestDTO;
import rouissiya.zouhair.inventory_service.command.dto.UpdateProductStockRequestDTO;
import rouissiya.zouhair.inventory_service.query.entities.Category;
import rouissiya.zouhair.inventory_service.query.queries.GetCategoryByIdQuery;

@RestController
@RequestMapping("/commands/products")
@PreAuthorize("hasAuthority('ADMIN')")
public class ProductCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public ProductCommandController(CommandGateway commandGateway, QueryGateway queryGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createProduct(@RequestBody CreateProductRequestDTO request) {
        return ensureCategoryExists(request.categoryId()).thenCompose(category ->
                commandGateway.<String>send(new CreateProductCommand(
                        UUID.randomUUID().toString(), request.name(), request.price(),
                        request.quantity(), request.categoryId())));
    }

    @PutMapping("/update")
    public CompletableFuture<String> updateProduct(@RequestBody UpdateProductRequestDTO request) {
        return ensureCategoryExists(request.categoryId()).thenCompose(category ->
                commandGateway.<String>send(new UpdateProductCommand(
                        request.productId(), request.name(), request.price(), request.categoryId())));
    }

    @PutMapping("/stock")
    public CompletableFuture<String> updateStock(@RequestBody UpdateProductStockRequestDTO request) {
        return commandGateway.send(new UpdateProductStockCommand(request.productId(), request.quantity()));
    }

    @PutMapping("/state")
    public CompletableFuture<String> changeState(@RequestBody ChangeProductStateRequestDTO request) {
        return commandGateway.send(new ChangeProductStateCommand(request.productId(), request.state()));
    }

    @GetMapping("/events/{productId}")
    public Stream<?> eventsByProduct(@PathVariable String productId) {
        return eventStore.readEvents(productId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private CompletableFuture<Category> ensureCategoryExists(String categoryId) {
        return queryGateway.query(new GetCategoryByIdQuery(categoryId), ResponseTypes.instanceOf(Category.class));
    }
}
