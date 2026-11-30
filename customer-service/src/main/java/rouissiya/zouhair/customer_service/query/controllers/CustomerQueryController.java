package rouissiya.zouhair.customer_service.query.controllers;

import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rouissiya.zouhair.common_api.dtos.CustomerDTO;
import rouissiya.zouhair.common_api.queries.GetCustomerByIdQuery;
import rouissiya.zouhair.customer_service.query.entities.Customer;
import rouissiya.zouhair.customer_service.query.queries.GetAllCustomersQuery;

@RestController
@RequestMapping("/query/customers")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<Customer[]> allCustomers() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.instanceOf(Customer[].class));
    }

    @GetMapping("/{customerId}")
    public CompletableFuture<CustomerDTO> customerById(@PathVariable String customerId) {
        return queryGateway.query(new GetCustomerByIdQuery(customerId), ResponseTypes.instanceOf(CustomerDTO.class));
    }
}
