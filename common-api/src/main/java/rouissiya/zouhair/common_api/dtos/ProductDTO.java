package rouissiya.zouhair.common_api.dtos;

import rouissiya.zouhair.common_api.enums.ProductState;

public record ProductDTO(String id, String name, double price, int quantity, ProductState state, String categoryId) {}
