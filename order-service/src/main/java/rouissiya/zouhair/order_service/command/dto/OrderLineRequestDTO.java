package rouissiya.zouhair.order_service.command.dto;

public record OrderLineRequestDTO(String productId, int quantity, double discount) {}
