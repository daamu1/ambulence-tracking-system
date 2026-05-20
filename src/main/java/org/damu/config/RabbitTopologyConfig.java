package org.damu.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {
    public static final String TRIP_EVENTS_EXCHANGE = "trip.events.exchange";
    public static final String TRIP_EVENTS_ROUTING_KEY = "trip.events";
    public static final String TRIP_REALTIME_QUEUE = "trip.realtime.q";
    public static final String TRIP_REALTIME_DLQ = "trip.realtime.dlq";

    @Bean
    public DirectExchange tripEventsExchange() {
        return new DirectExchange(TRIP_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue tripRealtimeQueue() {
        return QueueBuilder.durable(TRIP_REALTIME_QUEUE)
                .withArgument("x-dead-letter-exchange", TRIP_EVENTS_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "trip.events.dlq")
                .build();
    }

    @Bean
    public Queue tripRealtimeDlq() {
        return QueueBuilder.durable(TRIP_REALTIME_DLQ).build();
    }

    @Bean
    public Binding tripRealtimeBinding() {
        return BindingBuilder
                .bind(tripRealtimeQueue())
                .to(tripEventsExchange())
                .with(TRIP_EVENTS_ROUTING_KEY);
    }

    @Bean
    public Binding tripRealtimeDlqBinding() {
        return BindingBuilder
                .bind(tripRealtimeDlq())
                .to(tripEventsExchange())
                .with(TRIP_REALTIME_DLQ);
    }
}

