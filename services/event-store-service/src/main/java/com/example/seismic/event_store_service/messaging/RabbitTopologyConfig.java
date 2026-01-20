package com.example.seismic.event_store_service.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {

  public static final String EXCHANGE = "seismic.events";
  public static final String QUEUE = "seismic.event-store.raw";

  public static final String DLQ = "seismic.event-store.raw.dlq";
  public static final String DLX = "seismic.event-store.raw.dlx";

  @Bean
  public FanoutExchange seismicExchange() {
    return new FanoutExchange(EXCHANGE, true, false);
  }

  @Bean
  DirectExchange eventStoreDlx() {
    return new DirectExchange(DLX, true, false);
  }

  @Bean
  public Queue eventStoreQueue() {
    return QueueBuilder.durable(QUEUE)
        .withArgument("x-dead-letter-exchange", DLX)
        .withArgument("x-dead-letter-routing-key", DLQ)
        .build();
  }

  @Bean
  Queue eventStoreDlq() {
    return QueueBuilder.durable(DLQ).build();
  }

  @Bean
  public Binding bindEventStoreQueue(FanoutExchange seismicExchange, Queue eventStoreQueue) {
    return BindingBuilder.bind(eventStoreQueue).to(seismicExchange);
  }

  @Bean
  Binding eventStoreDlqBinding(DirectExchange eventStoreDlx, Queue eventStoreDlq) {
    return BindingBuilder.bind(eventStoreDlq).to(eventStoreDlx).with(DLQ);
  }
}
