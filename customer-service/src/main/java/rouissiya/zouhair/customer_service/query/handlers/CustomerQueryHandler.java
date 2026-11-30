package rouissiya.zouhair.customer_service.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import rouissiya.zouhair.common_api.dtos.CustomerDTO;
import rouissiya.zouhair.common_api.queries.GetCustomerByIdQuery;
import rouissiya.zouhair.customer_service.query.entities.Customer;
import rouissiya.zouhair.customer_service.query.queries.GetAllCustomersQuery;
import rouissiya.zouhair.customer_service.query.repositories.CustomerRepository;

@Component
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public Customer[] on(GetAllCustomersQuery query) {
        return customerRepository.findAll().toArray(new Customer[0]);
    }

    @QueryHandler
    public CustomerDTO on(GetCustomerByIdQuery query) {
        Customer customer = customerRepository.findById(query.customerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + query.customerId()));
        return new CustomerDTO(customer.getId(), customer.getName(), customer.getAddress(),
                customer.getEmail(), customer.getPhone());
    }
}
