package org.damu.config;

import org.damu.realtime.RedisTripEventSubscriber;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

@Configuration
@ConditionalOnProperty(name = "app.realtime.redis-pubsub.enabled", havingValue = "true", matchIfMissing = true)
public class RedisPubSubConfig {
    public static final String TRIP_BROADCAST_CHANNEL = "trip.realtime.broadcast";

    @Bean
    public MessageListenerAdapter tripEventListenerAdapter(RedisTripEventSubscriber subscriber) {
        return new MessageListenerAdapter(subscriber, "onMessage");
    }

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory, MessageListenerAdapter tripEventListenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(tripEventListenerAdapter, new PatternTopic(TRIP_BROADCAST_CHANNEL));
        return container;
    }
}
