package rouissiya.zouhair.common_api.dtos;

import java.time.Instant;

public record OrderKafkaEvent(String orderId, String customerId, double total, Instant orderDate) {}
