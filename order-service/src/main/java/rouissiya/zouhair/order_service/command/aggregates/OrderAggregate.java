package rouissiya.zouhair.order_service.command.aggregates;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import rouissiya.zouhair.common_api.dtos.OrderLineDTO;
import rouissiya.zouhair.common_api.enums.OrderStatus;
import rouissiya.zouhair.common_api.events.OrderCreatedEvent;
import rouissiya.zouhair.common_api.events.OrderStatusChangedEvent;
import rouissiya.zouhair.order_service.command.commands.ChangeOrderStatusCommand;
import rouissiya.zouhair.order_service.command.commands.CreateOrderCommand;

@Aggregate
@Slf4j
public class OrderAggregate {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.CREATED, Set.of(OrderStatus.ACTIVATED, OrderStatus.CANCELED),
            OrderStatus.ACTIVATED, Set.of(OrderStatus.IN_PREPARATION, OrderStatus.CANCELED),
            OrderStatus.IN_PREPARATION, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(),
            OrderStatus.CANCELED, Set.of());

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineDTO> lines;

    protected OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        log.info("CreateOrderCommand received");
        if (command.lines() == null || command.lines().isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one line");
        }
        if (command.deliveryAddress() == null || command.deliveryAddress().isBlank()) {
            throw new IllegalArgumentException("The delivery address is required");
        }
        if (command.deliveryDate() == null || !command.deliveryDate().isAfter(command.orderDate())) {
            throw new IllegalArgumentException("The delivery date must be after the order date");
        }
        for (OrderLineDTO line : command.lines()) {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("The quantity must be positive");
            }
            if (line.discount() < 0 || line.discount() > 1) {
                throw new IllegalArgumentException("The discount must be between 0 and 1");
            }
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.id(), command.customerId(), command.orderDate(), command.deliveryDate(),
                command.deliveryAddress(), command.lines(), OrderStatus.CREATED));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        log.info("OrderCreatedEvent occurred");
        this.orderId = event.orderId();
        this.customerId = event.customerId();
        this.status = event.status();
        this.lines = event.lines();
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        log.info("ChangeOrderStatusCommand received");
        if (!ALLOWED_TRANSITIONS.get(status).contains(command.status())) {
            throw new RuntimeException("Transition not allowed from " + status + " to " + command.status());
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(command.id(), command.status()));
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        log.info("OrderStatusChangedEvent occurred");
        this.status = event.status();
    }
}
