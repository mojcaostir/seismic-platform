package com.example.seismic.ingest_service.usgs.dto;

import java.util.List;

public record UsgsFeatureCollection(
    List<UsgsFeature> features
) {}
