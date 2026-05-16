package com.pluvio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LecturaResponse {
    private Long id;
    private Double valor;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaHora;
    private Long pluviometroId;

    // Termohigrómetro
    private Double temperaturaMaxima;
    private Double temperaturaMinima;
    private Double humedadMaxima;
    private Double humedadMinima;

    // Termómetro
    private Double tempMax;
    private Double tempMin;
    private Double humMax;
    private Double humMin;

    // Pluviometro
    private BigDecimal precipitacionMm;
}
