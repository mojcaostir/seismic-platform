package com.example.seismic.event_store_service.messaging;

import com.example.seismic.event_store_service.persistence.SeismicEventEntity;
import com.example.seismic.event_store_service.persistence.SeismicEventRepository;
import com.example.seismic.shared.SeismicEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

@Service
public class EventStoreListener {

  private static final Logger log = LoggerFactory.getLogger(EventStoreListener.class);

  private final SeismicEventRepository repo;

  public EventStoreListener(SeismicEventRepository repo) {
    this.repo = repo;
  }

  @RabbitListener(queues = RabbitTopologyConfig.QUEUE)
  public void onMessage(SeismicEventMessage msg) {
    var eventId = msg.eventId();

if (eventId == null || eventId.isBlank()) {
  throw new IllegalArgumentException("eventId is required");
}


    log.info("Received eventId={}", eventId);

    if (repo.existsByEventId(eventId)) {
      log.info("Duplicate ignored eventId={}", eventId);
      return;
    }

    var e = new SeismicEventEntity();
    e.setEventId(eventId);
    e.setMagnitude(msg.magnitude());
    e.setPlace(msg.place());
    e.setTimeEpochMs(msg.timeEpochMs());
    e.setLatitude(msg.latitude());
    e.setLongitude(msg.longitude());
    e.setDepthKm(msg.depthKm());
    e.setSource(msg.source());

    repo.save(e);
    log.info("Stored eventId={}", eventId);
  }
}
