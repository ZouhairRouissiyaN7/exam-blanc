package rouissiya.zouhair.order_service.command.dto;

import rouissiya.zouhair.common_api.enums.OrderStatus;

public record ChangeOrderStatusRequestDTO(String orderId, OrderStatus status) {}
