package rouissiya.zouhair.order_service.query.handlers;

import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import rouissiya.zouhair.common_api.events.OrderCreatedEvent;
import rouissiya.zouhair.common_api.events.OrderStatusChangedEvent;
import rouissiya.zouhair.order_service.query.entities.Order;
import rouissiya.zouhair.order_service.query.entities.OrderLine;
import rouissiya.zouhair.order_service.query.repositories.OrderRepository;

@Service
@Slf4j
public class OrderEventHandler {

    private final OrderRepository orderRepository;

    public OrderEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("QUERY SIDE: OrderCreatedEvent received");
        Order order = Order.builder()
                .id(event.orderId())
                .customerId(event.customerId())
                .orderDate(event.orderDate())
                .deliveryDate(event.deliveryDate())
                .deliveryAddress(event.deliveryAddress())
                .status(event.status())
                .build();
        List<OrderLine> lines = new ArrayList<>();
        event.lines().forEach(line -> lines.add(OrderLine.builder()
                .id(line.id())
                .productId(line.productId())
                .quantity(line.quantity())
                .unitPrice(line.unitPrice())
                .discount(line.discount())
                .order(order)
                .build()));
        order.setLines(lines);
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        log.info("QUERY SIDE: OrderStatusChangedEvent received");
        Order order = orderRepository.findById(event.orderId()).orElseThrow();
        order.setStatus(event.status());
        orderRepository.save(order);
    }
}
