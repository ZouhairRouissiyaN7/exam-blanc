package rouissiya.zouhair.order_service.command.commands;

import java.time.LocalDate;
import java.util.List;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import rouissiya.zouhair.common_api.dtos.OrderLineDTO;

public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, LocalDate orderDate,
                                 LocalDate deliveryDate, String deliveryAddress, List<OrderLineDTO> lines) {}
