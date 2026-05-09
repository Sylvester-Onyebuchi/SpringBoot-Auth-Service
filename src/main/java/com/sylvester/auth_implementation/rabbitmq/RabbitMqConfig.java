package com.sylvester.auth_implementation.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Value("${rabbitmq.user.name}")
    private String queue;
    @Value("${rabbitmq.user.exchange}")
    private String exchange;
    @Value("${rabbitmq.user.routingKey}")
    private String routingKey;

    @Value("${rabbitmq.resetPassword.name}")
    private String resetQueue;
    @Value("${rabbitmq.resetPassword.exchange}")
    private String resetExchange;
    @Value("${rabbitmq.resetPassword.routing_key}")
    private String resetRoutingKey;

    @Bean
    public Queue queue() {
        return new Queue(queue);
    }

    @Bean
    public Queue resetQueue() {
        return new Queue(resetQueue);
    }

    @Bean
    public TopicExchange exchange(){
        return new TopicExchange(exchange);
    }

    @Bean
    public TopicExchange resetExchange(){
        return new TopicExchange(resetExchange);
    }

    @Bean
    public Binding binding(){
        return BindingBuilder
                .bind(queue())
                .to(exchange())
                .with(routingKey);
    }

    @Bean
    public Binding resetBinding(){
        return BindingBuilder
                .bind(resetQueue())
                .to(resetExchange())
                .with(resetRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter(){
        return new JacksonJsonMessageConverter();
    }
}
