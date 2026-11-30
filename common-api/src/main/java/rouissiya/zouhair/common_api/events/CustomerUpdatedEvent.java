package rouissiya.zouhair.common_api.events;

public record CustomerUpdatedEvent(String customerId, String name, String address, String email, String phone) {}
