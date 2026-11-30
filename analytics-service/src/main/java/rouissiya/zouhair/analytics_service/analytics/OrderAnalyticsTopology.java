package rouissiya.zouhair.analytics_service.analytics;

import java.time.Duration;
import java.time.Instant;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;
import rouissiya.zouhair.analytics_service.dtos.OrderStats;
import rouissiya.zouhair.analytics_service.dtos.WindowStatsDTO;
import rouissiya.zouhair.common_api.dtos.OrderKafkaEvent;

@Configuration
public class OrderAnalyticsTopology {

    public static final String STATS_STORE = "orders-stats-store";
    public static final String GLOBAL_KEY = "ALL";

    @Autowired
    public void buildPipeline(StreamsBuilder builder,
                              @Value("${analytics.orders-topic}") String ordersTopic,
                              @Value("${analytics.output-topic}") String outputTopic,
                              @Value("${analytics.window-seconds}") long windowSeconds) {
        JsonSerde<OrderKafkaEvent> orderSerde = new JsonSerde<>(OrderKafkaEvent.class);
        JsonSerde<OrderStats> statsSerde = new JsonSerde<>(OrderStats.class);
        JsonSerde<WindowStatsDTO> windowSerde = new JsonSerde<>(WindowStatsDTO.class);

        builder.stream(ordersTopic, Consumed.with(Serdes.String(), orderSerde))
                .groupBy((key, order) -> GLOBAL_KEY, Grouped.with(Serdes.String(), orderSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(windowSeconds)))
                .aggregate(
                        OrderStats::empty,
                        (key, order, stats) -> stats.add(order.total()),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STATS_STORE)
                                .withRetention(Duration.ofMinutes(10))
                                .withKeySerde(Serdes.String())
                                .withValueSerde(statsSerde))
                .toStream()
                .map((windowedKey, stats) -> KeyValue.pair(
                        String.valueOf(windowedKey.window().start()),
                        new WindowStatsDTO(
                                Instant.ofEpochMilli(windowedKey.window().start()),
                                Instant.ofEpochMilli(windowedKey.window().end()),
                                stats.count(),
                                stats.total())))
                .to(outputTopic, Produced.with(Serdes.String(), windowSerde));
    }
}
