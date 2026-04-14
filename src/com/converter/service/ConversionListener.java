package com.converter.service;

/**
 * CAPA DE SERVICIO — Observer del proceso de conversión.
 */
@FunctionalInterface
public interface ConversionListener {
    void onConversionEvent(ConversionEvent event);
}
