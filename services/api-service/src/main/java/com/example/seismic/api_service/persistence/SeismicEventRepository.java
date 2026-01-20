package com.example.seismic.api_service.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeismicEventRepository extends JpaRepository<SeismicEventEntity, String> {}
