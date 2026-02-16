package com.example.consumer2.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitConfig {

  @Value("${app.rabbit.exchange}")
  private String exchangeName;

  @Value("${app.rabbit.queue}")
  private String queueName;

  @Value("${app.rabbit.routingKey}")
  private String routingKey;

  @Bean
  public DirectExchange exchange() {
    return new DirectExchange(exchangeName, true, false);
  }

  @Bean
  public Queue queue() {
    return QueueBuilder.durable(queueName).build();
  }

  @Bean
  public Binding binding(Queue queue, DirectExchange exchange) {
    return BindingBuilder.bind(queue).to(exchange).with(routingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
  }
  
  @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}