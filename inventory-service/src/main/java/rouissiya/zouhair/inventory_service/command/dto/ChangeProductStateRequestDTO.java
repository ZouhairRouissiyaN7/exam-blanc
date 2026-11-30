package rouissiya.zouhair.inventory_service.command.dto;

import rouissiya.zouhair.common_api.enums.ProductState;

public record ChangeProductStateRequestDTO(String productId, ProductState state) {}
