package org.damu.realtime;

import org.damu.config.RabbitTopologyConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TripRealtimeEventConsumer {
    private final RedisTripEventBroadcaster broadcaster;

    public TripRealtimeEventConsumer(RedisTripEventBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @RabbitListener(
            queues = RabbitTopologyConfig.TRIP_REALTIME_QUEUE,
            autoStartup = "${app.realtime.rabbit-consumer.enabled:true}"
    )
    public void consume(TripRealtimeEvent event) {
        broadcaster.broadcast(event);
    }
}
