package org.damu.realtime;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class TripRealtimePublisher {
    private final SimpMessagingTemplate messagingTemplate;

    public TripRealtimePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(TripRealtimeEvent event) {
        messagingTemplate.convertAndSend("/topic/trips/" + event.tripId(), event);
    }
}

