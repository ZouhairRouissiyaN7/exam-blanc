package rouissiya.zouhair.order_service.command.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.common_api.dtos.CustomerDTO;
import rouissiya.zouhair.common_api.dtos.OrderLineDTO;
import rouissiya.zouhair.common_api.dtos.ProductDTO;
import rouissiya.zouhair.common_api.enums.ProductState;
import rouissiya.zouhair.common_api.queries.GetCustomerByIdQuery;
import rouissiya.zouhair.common_api.queries.GetProductByIdQuery;
import rouissiya.zouhair.order_service.command.commands.ChangeOrderStatusCommand;
import rouissiya.zouhair.order_service.command.commands.CreateOrderCommand;
import rouissiya.zouhair.order_service.command.dto.ChangeOrderStatusRequestDTO;
import rouissiya.zouhair.order_service.command.dto.CreateOrderRequestDTO;
import rouissiya.zouhair.order_service.command.dto.OrderLineRequestDTO;

@RestController
@RequestMapping("/commands/orders")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class OrderCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, QueryGateway queryGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(@RequestBody CreateOrderRequestDTO request) {
        queryGateway.query(new GetCustomerByIdQuery(request.customerId()),
                ResponseTypes.instanceOf(CustomerDTO.class)).join();
        List<OrderLineDTO> lines = request.lines().stream().map(this::toOrderLine).toList();
        return commandGateway.send(new CreateOrderCommand(
                UUID.randomUUID().toString(), request.customerId(), LocalDate.now(),
                request.deliveryDate(), request.deliveryAddress(), lines));
    }

    @PutMapping("/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    public CompletableFuture<String> changeStatus(@RequestBody ChangeOrderStatusRequestDTO request) {
        return commandGateway.send(new ChangeOrderStatusCommand(request.orderId(), request.status()));
    }

    @GetMapping("/events/{orderId}")
    public Stream<?> eventsByOrder(@PathVariable String orderId) {
        return eventStore.readEvents(orderId).asStream();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> accessDeniedHandler(AccessDeniedException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        return new ResponseEntity<>(cause.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private OrderLineDTO toOrderLine(OrderLineRequestDTO line) {
        ProductDTO product = queryGateway.query(new GetProductByIdQuery(line.productId()),
                ResponseTypes.instanceOf(ProductDTO.class)).join();
        if (product.state() != ProductState.AVAILABLE) {
            throw new IllegalArgumentException("Product " + product.name() + " is not available");
        }
        if (product.quantity() < line.quantity()) {
            throw new IllegalArgumentException("Insufficient stock for product " + product.name());
        }
        return new OrderLineDTO(UUID.randomUUID().toString(), product.id(), line.quantity(),
                product.price(), line.discount());
    }
}
