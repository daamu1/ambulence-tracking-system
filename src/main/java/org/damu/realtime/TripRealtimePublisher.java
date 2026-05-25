package org.damu.realtime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TripRealtimePublisher {
    private final SimpMessagingTemplate messagingTemplate;

    public void publish(TripRealtimeEvent event) {
        messagingTemplate.convertAndSend("/topic/events", event);
        if (event.tripId() != null) {
            messagingTemplate.convertAndSend("/topic/trips", event);
            messagingTemplate.convertAndSend("/topic/trips/" + event.tripId(), event);
        }
        Object driverId = event.payload().get("driverId");
        if (driverId instanceof String driver && !driver.isBlank()) {
            messagingTemplate.convertAndSend("/topic/drivers", event);
            messagingTemplate.convertAndSend("/topic/drivers/" + driver, event);
        }
        log.debug("websocket event published tripId={} type={}", event.tripId(), event.type());
    }
}
