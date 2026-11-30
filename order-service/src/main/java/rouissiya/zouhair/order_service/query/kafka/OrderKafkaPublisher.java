package rouissiya.zouhair.order_service.query.kafka;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import rouissiya.zouhair.common_api.dtos.OrderKafkaEvent;
import rouissiya.zouhair.common_api.dtos.OrderLineDTO;
import rouissiya.zouhair.common_api.events.OrderCreatedEvent;

@Component
@ProcessingGroup("kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, OrderKafkaEvent> kafkaTemplate;
    private final String topic;

    public OrderKafkaPublisher(KafkaTemplate<String, OrderKafkaEvent> kafkaTemplate,
                               @Value("${order.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(OrderCreatedEvent event, @Timestamp Instant instant) {
        double total = event.lines().stream()
                .mapToDouble(OrderKafkaPublisher::lineTotal)
                .sum();
        log.info("KAFKA: publishing order {} with total {}", event.orderId(), total);
        kafkaTemplate.send(topic, event.orderId(),
                new OrderKafkaEvent(event.orderId(), event.customerId(), total, instant));
    }

    private static double lineTotal(OrderLineDTO line) {
        return line.quantity() * line.unitPrice() * (1 - line.discount());
    }
}
