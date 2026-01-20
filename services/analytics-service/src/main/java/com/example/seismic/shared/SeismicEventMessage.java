package com.example.seismic.shared;

public record SeismicEventMessage(
    String eventId,
    double magnitude,
    String place,
    long timeEpochMs,
    double latitude,
    double longitude,
    double depthKm,
    String source
) {}
