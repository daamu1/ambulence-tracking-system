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
        messagingTemplate.convertAndSend("/topic/trips", event);
        messagingTemplate.convertAndSend("/topic/trips/" + event.tripId(), event);
        log.debug("websocket event published tripId={} type={}", event.tripId(), event.type());
    }
}
