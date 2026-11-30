package rouissiya.zouhair.customer_service.command.aggregates;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import rouissiya.zouhair.common_api.events.CustomerCreatedEvent;
import rouissiya.zouhair.common_api.events.CustomerUpdatedEvent;
import rouissiya.zouhair.customer_service.command.commands.CreateCustomerCommand;
import rouissiya.zouhair.customer_service.command.commands.UpdateCustomerCommand;

@Aggregate
@Slf4j
public class CustomerAggregate {

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    protected CustomerAggregate() {
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        log.info("CreateCustomerCommand received");
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.id(), command.name(), command.address(), command.email(), command.phone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        log.info("CustomerCreatedEvent occurred");
        this.customerId = event.customerId();
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        log.info("UpdateCustomerCommand received");
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.id(), command.name(), command.address(), command.email(), command.phone()));
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("CustomerUpdatedEvent occurred");
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    private void validate(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The customer name is required");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("The customer email is invalid");
        }
    }
}
