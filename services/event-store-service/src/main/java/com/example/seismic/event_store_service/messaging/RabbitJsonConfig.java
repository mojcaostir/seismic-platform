package com.example.seismic.event_store_service.messaging;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitJsonConfig {

  @Bean
  public MessageConverter jacksonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}
