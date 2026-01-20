package com.example.seismic.ingest_service.messaging;

import com.example.seismic.shared.SeismicEventMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

  public static final String EXCHANGE = "seismic.events";

  private final RabbitTemplate rabbitTemplate;

  public EventPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void publish(SeismicEventMessage msg) {
    rabbitTemplate.convertAndSend(EXCHANGE, "", msg);
  }
}
