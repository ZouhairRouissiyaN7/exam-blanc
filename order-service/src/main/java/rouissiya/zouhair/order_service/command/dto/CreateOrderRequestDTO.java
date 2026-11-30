package rouissiya.zouhair.order_service.command.dto;

import java.time.LocalDate;
import java.util.List;

public record CreateOrderRequestDTO(String customerId, LocalDate deliveryDate, String deliveryAddress,
                                    List<OrderLineRequestDTO> lines) {}
