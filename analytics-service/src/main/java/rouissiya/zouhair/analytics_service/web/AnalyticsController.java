package rouissiya.zouhair.analytics_service.web;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.http.MediaType;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import rouissiya.zouhair.analytics_service.analytics.OrderAnalyticsTopology;
import rouissiya.zouhair.analytics_service.dtos.OrderStats;
import rouissiya.zouhair.analytics_service.dtos.WindowStatsDTO;

@RestController
@RequestMapping("/analytics")
@PreAuthorize("hasAnyAuthority('USER','ADMIN')")
public class AnalyticsController {

    private static final int DEFAULT_HISTORY_SECONDS = 60;

    private final StreamsBuilderFactoryBean streamsFactory;

    public AnalyticsController(StreamsBuilderFactoryBean streamsFactory) {
        this.streamsFactory = streamsFactory;
    }

    @GetMapping("/stats")
    public List<WindowStatsDTO> stats(@RequestParam(defaultValue = "60") int seconds) {
        return recentWindows(seconds);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<List<WindowStatsDTO>> stream() {
        return Flux.interval(Duration.ofSeconds(1)).map(tick -> recentWindows(DEFAULT_HISTORY_SECONDS));
    }

    private List<WindowStatsDTO> recentWindows(int seconds) {
        KafkaStreams kafkaStreams = streamsFactory.getKafkaStreams();
        List<WindowStatsDTO> windows = new ArrayList<>();
        if (kafkaStreams == null) {
            return windows;
        }
        try {
            ReadOnlyWindowStore<String, OrderStats> store = kafkaStreams.store(
                    StoreQueryParameters.fromNameAndType(OrderAnalyticsTopology.STATS_STORE,
                            QueryableStoreTypes.windowStore()));
            Instant now = Instant.now();
            try (WindowStoreIterator<OrderStats> iterator = store.fetch(
                    OrderAnalyticsTopology.GLOBAL_KEY, now.minusSeconds(seconds), now)) {
                while (iterator.hasNext()) {
                    var entry = iterator.next();
                    Instant start = Instant.ofEpochMilli(entry.key);
                    windows.add(new WindowStatsDTO(start, start.plusSeconds(5), entry.value.count(), entry.value.total()));
                }
            }
        } catch (InvalidStateStoreException e) {
            return windows;
        }
        return windows;
    }
}
