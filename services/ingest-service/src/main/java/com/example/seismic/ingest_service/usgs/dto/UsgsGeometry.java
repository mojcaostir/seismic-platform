package com.example.seismic.ingest_service.usgs.dto;

import java.util.List;

public record UsgsGeometry(
    List<Double> coordinates
) {}
