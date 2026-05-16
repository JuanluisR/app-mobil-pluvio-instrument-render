package com.pluvio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LecturaRegistroRequest {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @NotNull(message = "La fecha y hora es obligatoria")
    private LocalDateTime fechaHora;

    // Campos genéricos (instrumento simple)
    private Double tempMax;
    private Double tempMin;
    private Double humMax;
    private Double humMin;
    private BigDecimal precipitacion;

    // Punto de Medición — Termohigrómetro independiente
    private Double thTempMax;
    private Double thTempMin;
    private Double thHumMax;
    private Double thHumMin;

    // Punto de Medición — Termómetro independiente
    private Double tmTempMax;
    private Double tmTempMin;
    private Double tmHumMax;
    private Double tmHumMin;
}
