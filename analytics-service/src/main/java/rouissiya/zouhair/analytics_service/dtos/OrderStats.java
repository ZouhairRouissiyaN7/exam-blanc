package rouissiya.zouhair.analytics_service.dtos;

public record OrderStats(long count, double total) {

    public static OrderStats empty() {
        return new OrderStats(0, 0);
    }

    public OrderStats add(double amount) {
        return new OrderStats(count + 1, total + amount);
    }
}
