package org.damu.realtime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.config.RabbitTopologyConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TripRealtimeEventConsumer {
    private final RedisTripEventBroadcaster broadcaster;

    @RabbitListener(queues = RabbitTopologyConfig.TRIP_REALTIME_QUEUE, autoStartup = "${app.realtime.rabbit-consumer.enabled:true}")
    public void consume(TripRealtimeEvent event) {
        log.debug("rabbit event consumed tripId={} type={}", event.tripId(), event.type());
        broadcaster.broadcast(event);
    }
}
