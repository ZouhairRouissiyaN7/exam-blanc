package rouissiya.zouhair.common_api.events;

public record CustomerCreatedEvent(String customerId, String name, String address, String email, String phone) {}
