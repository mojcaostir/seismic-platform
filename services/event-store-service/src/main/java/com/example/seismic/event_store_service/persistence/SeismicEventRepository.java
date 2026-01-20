package com.example.seismic.event_store_service.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeismicEventRepository extends JpaRepository<SeismicEventEntity, String> {
    boolean existsByEventId(String eventId);
}
