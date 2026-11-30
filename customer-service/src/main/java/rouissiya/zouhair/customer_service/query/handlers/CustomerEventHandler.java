package rouissiya.zouhair.customer_service.query.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import rouissiya.zouhair.common_api.events.CustomerCreatedEvent;
import rouissiya.zouhair.common_api.events.CustomerUpdatedEvent;
import rouissiya.zouhair.customer_service.query.entities.Customer;
import rouissiya.zouhair.customer_service.query.repositories.CustomerRepository;

@Service
@Slf4j
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("QUERY SIDE: CustomerCreatedEvent received");
        customerRepository.save(Customer.builder()
                .id(event.customerId())
                .name(event.name())
                .address(event.address())
                .email(event.email())
                .phone(event.phone())
                .build());
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("QUERY SIDE: CustomerUpdatedEvent received");
        Customer customer = customerRepository.findById(event.customerId()).orElseThrow();
        customer.setName(event.name());
        customer.setAddress(event.address());
        customer.setEmail(event.email());
        customer.setPhone(event.phone());
        customerRepository.save(customer);
    }
}
