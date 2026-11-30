package rouissiya.zouhair.common_api.events;

import rouissiya.zouhair.common_api.enums.ProductState;

public record ProductCreatedEvent(String productId, String name, double price, int quantity, ProductState state, String categoryId) {}
