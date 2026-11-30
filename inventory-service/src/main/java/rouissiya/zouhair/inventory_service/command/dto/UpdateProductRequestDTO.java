package rouissiya.zouhair.inventory_service.command.dto;

public record UpdateProductRequestDTO(String productId, String name, double price, String categoryId) {}
