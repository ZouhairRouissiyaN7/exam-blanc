package rouissiya.zouhair.inventory_service.command.aggregates;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import rouissiya.zouhair.common_api.events.CategoryCreatedEvent;
import rouissiya.zouhair.common_api.events.CategoryUpdatedEvent;
import rouissiya.zouhair.inventory_service.command.commands.CreateCategoryCommand;
import rouissiya.zouhair.inventory_service.command.commands.UpdateCategoryCommand;

@Aggregate
@Slf4j
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    protected CategoryAggregate() {
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        log.info("CreateCategoryCommand received");
        validate(command.name());
        AggregateLifecycle.apply(new CategoryCreatedEvent(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        log.info("CategoryCreatedEvent occurred");
        this.categoryId = event.categoryId();
        this.name = event.name();
        this.description = event.description();
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand command) {
        log.info("UpdateCategoryCommand received");
        validate(command.name());
        AggregateLifecycle.apply(new CategoryUpdatedEvent(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        log.info("CategoryUpdatedEvent occurred");
        this.name = event.name();
        this.description = event.description();
    }

    private void validate(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The category name is required");
        }
    }
}
