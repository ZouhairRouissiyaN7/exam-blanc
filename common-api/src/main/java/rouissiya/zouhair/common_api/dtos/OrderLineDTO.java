package rouissiya.zouhair.common_api.dtos;

public record OrderLineDTO(String id, String productId, int quantity, double unitPrice, double discount) {}
