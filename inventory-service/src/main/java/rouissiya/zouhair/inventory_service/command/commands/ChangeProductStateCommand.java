package rouissiya.zouhair.inventory_service.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import rouissiya.zouhair.common_api.enums.ProductState;

public record ChangeProductStateCommand(@TargetAggregateIdentifier String id, ProductState state) {}
