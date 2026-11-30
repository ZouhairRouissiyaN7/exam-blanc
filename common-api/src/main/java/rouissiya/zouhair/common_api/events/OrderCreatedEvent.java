package rouissiya.zouhair.common_api.events;

import rouissiya.zouhair.common_api.dtos.OrderLineDTO;
import rouissiya.zouhair.common_api.enums.OrderStatus;
import java.time.LocalDate;
import java.util.List;

public record OrderCreatedEvent(String orderId, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                                String deliveryAddress, List<OrderLineDTO> lines, OrderStatus status) {}
