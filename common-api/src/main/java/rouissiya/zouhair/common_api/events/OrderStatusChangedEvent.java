package rouissiya.zouhair.common_api.events;

import rouissiya.zouhair.common_api.enums.OrderStatus;

public record OrderStatusChangedEvent(String orderId, OrderStatus status) {}
