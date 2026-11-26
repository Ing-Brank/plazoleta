package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.TraceEvent;

/** Puerto de salida hacia el microservicio trazabilidad. */
public interface ITraceabilityPort {

    void record(TraceEvent event);
}
