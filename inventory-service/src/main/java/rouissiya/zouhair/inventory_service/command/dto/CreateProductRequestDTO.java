package rouissiya.zouhair.inventory_service.command.dto;

public record CreateProductRequestDTO(String name, double price, int quantity, String categoryId) {}
