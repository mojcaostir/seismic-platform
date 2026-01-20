package com.example.seismic.ingest_service.usgs.dto;

public record UsgsProperties(
    Double mag,
    String place,
    Long time
) {}
