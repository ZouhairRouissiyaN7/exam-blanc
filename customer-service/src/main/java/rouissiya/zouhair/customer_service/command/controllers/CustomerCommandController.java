package rouissiya.zouhair.customer_service.command.controllers;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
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
import rouissiya.zouhair.customer_service.command.commands.CreateCustomerCommand;
import rouissiya.zouhair.customer_service.command.commands.UpdateCustomerCommand;
import rouissiya.zouhair.customer_service.command.dto.CreateCustomerRequestDTO;
import rouissiya.zouhair.customer_service.command.dto.UpdateCustomerRequestDTO;

@RestController
@RequestMapping("/commands/customers")
@PreAuthorize("hasAuthority('ADMIN')")
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createCustomer(@RequestBody CreateCustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(), request.name(), request.address(), request.email(), request.phone()));
    }

    @PutMapping("/update")
    public CompletableFuture<String> updateCustomer(@RequestBody UpdateCustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                request.customerId(), request.name(), request.address(), request.email(), request.phone()));
    }

    @GetMapping("/events/{customerId}")
    public Stream<?> eventsByCustomer(@PathVariable String customerId) {
        return eventStore.readEvents(customerId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
