package rouissiya.zouhair.inventory_service.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                   String categoryId) {}
