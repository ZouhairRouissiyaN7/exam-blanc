package rouissiya.zouhair.analytics_service.dtos;

import java.time.Instant;

public record WindowStatsDTO(Instant windowStart, Instant windowEnd, long count, double total) {}
