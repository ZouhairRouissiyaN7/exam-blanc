package rouissiya.zouhair.order_service.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import rouissiya.zouhair.order_service.query.entities.Order;
import rouissiya.zouhair.order_service.query.queries.GetAllOrdersQuery;
import rouissiya.zouhair.order_service.query.queries.GetOrderByIdQuery;
import rouissiya.zouhair.order_service.query.queries.GetOrdersByCustomerQuery;
import rouissiya.zouhair.order_service.query.repositories.OrderRepository;

@Component
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    public OrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryHandler
    public Order[] on(GetAllOrdersQuery query) {
        return orderRepository.findAll().toArray(new Order[0]);
    }

    @QueryHandler
    public Order on(GetOrderByIdQuery query) {
        return orderRepository.findById(query.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + query.orderId()));
    }

    @QueryHandler
    public Order[] on(GetOrdersByCustomerQuery query) {
        return orderRepository.findByCustomerId(query.customerId()).toArray(new Order[0]);
    }
}
