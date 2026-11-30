package rouissiya.zouhair.order_service.query.controllers;

import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.order_service.query.entities.Order;
import rouissiya.zouhair.order_service.query.queries.GetAllOrdersQuery;
import rouissiya.zouhair.order_service.query.queries.GetOrderByIdQuery;
import rouissiya.zouhair.order_service.query.queries.GetOrdersByCustomerQuery;

@RestController
@RequestMapping("/query/orders")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<Order[]> allOrders() {
        return queryGateway.query(new GetAllOrdersQuery(), ResponseTypes.instanceOf(Order[].class));
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<Order[]> ordersByCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetOrdersByCustomerQuery(customerId), ResponseTypes.instanceOf(Order[].class));
    }

    @GetMapping("/{orderId}")
    public CompletableFuture<Order> orderById(@PathVariable String orderId) {
        return queryGateway.query(new GetOrderByIdQuery(orderId), ResponseTypes.instanceOf(Order.class));
    }
}
