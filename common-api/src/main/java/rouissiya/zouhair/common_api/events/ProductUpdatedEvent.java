package rouissiya.zouhair.common_api.events;

public record ProductUpdatedEvent(String productId, String name, double price, String categoryId) {}
