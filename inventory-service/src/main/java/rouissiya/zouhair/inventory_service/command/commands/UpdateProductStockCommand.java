package rouissiya.zouhair.inventory_service.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateProductStockCommand(@TargetAggregateIdentifier String id, int quantity) {}
