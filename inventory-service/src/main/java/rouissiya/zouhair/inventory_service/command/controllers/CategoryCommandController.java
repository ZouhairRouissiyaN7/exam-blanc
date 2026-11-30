package rouissiya.zouhair.inventory_service.command.controllers;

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
import rouissiya.zouhair.inventory_service.command.commands.CreateCategoryCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateCategoryCommand;
import rouissiya.zouhair.inventory_service.command.dto.CreateCategoryRequestDTO;
import rouissiya.zouhair.inventory_service.command.dto.UpdateCategoryRequestDTO;

@RestController
@RequestMapping("/commands/categories")
@PreAuthorize("hasAuthority('ADMIN')")
public class CategoryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CategoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createCategory(@RequestBody CreateCategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(
                UUID.randomUUID().toString(), request.name(), request.description()));
    }

    @PutMapping("/update")
    public CompletableFuture<String> updateCategory(@RequestBody UpdateCategoryRequestDTO request) {
        return commandGateway.send(new UpdateCategoryCommand(
                request.categoryId(), request.name(), request.description()));
    }

    @GetMapping("/events/{categoryId}")
    public Stream<?> eventsByCategory(@PathVariable String categoryId) {
        return eventStore.readEvents(categoryId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
