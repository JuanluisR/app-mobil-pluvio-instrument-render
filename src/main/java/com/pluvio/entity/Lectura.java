package com.pluvio.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "datos_clima")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lectura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double valor;

    // Termohigrómetro
    @Column(name = "temperatura_maxima")
    private Double temperaturaMaxima;

    @Column(name = "temperatura_minima")
    private Double temperaturaMinima;

    @Column(name = "humedad_maxima")
    private Double humedadMaxima;

    @Column(name = "humedad_minima")
    private Double humedadMinima;

    // Termómetro
    @Column(name = "temp_max")
    private Double tempMax;

    @Column(name = "temp_min")
    private Double tempMin;

    @Column(name = "hum_max")
    private Double humMax;

    @Column(name = "hum_min")
    private Double humMin;

    // Pluviometro
    @Column(name = "precipitacion_mm", precision = 10, scale = 4)
    private BigDecimal precipitacionMm;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "id_instrumento")
    private String idInstrumento;

    @Column(name = "fecha")
    private LocalDateTime fechaHora;

    @CreationTimestamp
    @Column(name = "fecha_registro", updatable = false, nullable = false)
    private LocalDateTime fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pluviometro_id", nullable = false)
    private Pluviometro pluviometro;
}
