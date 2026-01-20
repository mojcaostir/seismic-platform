package com.example.seismic.analytics_service.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {

  public static final String EXCHANGE = "seismic.events";
  public static final String QUEUE = "seismic.analytics.raw";

  // DLQ/DLX
  public static final String DLX = "seismic.analytics.raw.dlx";
  public static final String DLQ = "seismic.analytics.raw.dlq";

  @Bean
  public FanoutExchange seismicExchange() {
    return new FanoutExchange(EXCHANGE, true, false);
  }

  @Bean
  public DirectExchange analyticsDlx() {
    return new DirectExchange(DLX, true, false);
  }

  @Bean
  public Queue analyticsQueue() {
    return QueueBuilder.durable(QUEUE)
        .withArgument("x-dead-letter-exchange", DLX)
        .withArgument("x-dead-letter-routing-key", DLQ)
        .build();
  }

  @Bean
  public Queue analyticsDlq() {
    return QueueBuilder.durable(DLQ).build();
  }

  @Bean
  public Binding bindAnalyticsQueue(FanoutExchange seismicExchange, Queue analyticsQueue) {
    return BindingBuilder.bind(analyticsQueue).to(seismicExchange);
  }

  @Bean
  public Binding bindAnalyticsDlq(DirectExchange analyticsDlx, Queue analyticsDlq) {
    return BindingBuilder.bind(analyticsDlq).to(analyticsDlx).with(DLQ);
  }
}
