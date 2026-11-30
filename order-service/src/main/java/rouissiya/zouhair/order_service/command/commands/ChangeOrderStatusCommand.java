package rouissiya.zouhair.order_service.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import rouissiya.zouhair.common_api.enums.OrderStatus;

public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status) {}
