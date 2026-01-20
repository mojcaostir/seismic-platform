package com.example.seismic.ingest_service.usgs.dto;

public record UsgsFeature(
    String id,
    UsgsProperties properties,
    UsgsGeometry geometry
) {}
