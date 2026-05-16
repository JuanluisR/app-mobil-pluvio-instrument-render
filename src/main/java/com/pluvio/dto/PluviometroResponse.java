package com.pluvio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluviometroResponse {
    private Long id;
    private String idInstrumento;
    private String nombre;
    private String tipo;
    private String key;
    private Double latitud;
    private Double longitud;
    private String pais;
    private String departamento;
    private String ciudad;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long usuarioId;
}
