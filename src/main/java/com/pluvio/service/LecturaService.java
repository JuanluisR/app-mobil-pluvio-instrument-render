package com.pluvio.service;

import com.pluvio.dto.LecturaRegistroRequest;
import com.pluvio.dto.LecturaResponse;
import com.pluvio.entity.Lectura;
import com.pluvio.entity.Pluviometro;
import com.pluvio.repository.LecturaRepository;
import com.pluvio.repository.PluviometroRepository;
import com.pluvio.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LecturaService {

    private final LecturaRepository lecturaRepository;
    private final PluviometroRepository pluviometroRepository;
    private final UsuarioRepository usuarioRepository;

    public Optional<LecturaResponse> ultimaLectura(Long pluviometroId, String email) {
        verificarAcceso(pluviometroId, email);
        return lecturaRepository
                .findTopByPluviometroIdOrderByFechaRegistroDesc(pluviometroId)
                .map(this::toResponse);
    }

    public List<LecturaResponse> historial(Long pluviometroId, String email, int limite) {
        verificarAcceso(pluviometroId, email);
        List<Lectura> lecturas = limite > 0
                ? lecturaRepository.findByPluviometroIdOrderByFechaRegistroDesc(
                        pluviometroId, PageRequest.of(0, limite))
                : lecturaRepository.findByPluviometroIdOrderByFechaRegistroAsc(pluviometroId);

        // Para la gráfica devolvemos en orden ascendente
        if (limite > 0) {
            java.util.Collections.reverse(lecturas);
        }
        return lecturas.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<LecturaResponse> historialPorRango(
            Long pluviometroId, String email,
            LocalDateTime inicio, LocalDateTime fin) {
        verificarAcceso(pluviometroId, email);
        return lecturaRepository
                .findByPluviometroIdAndFechaRegistroBetweenOrderByFechaRegistroAsc(
                        pluviometroId, inicio, fin)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public LecturaResponse registrar(Long pluviometroId, LecturaRegistroRequest request, String email) {
        com.pluvio.entity.Usuario usuarioEntity = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        Pluviometro pluviometro = pluviometroRepository.findByIdAndUsuarioId(pluviometroId, usuarioEntity.getId())
                .orElseThrow(() -> new IllegalArgumentException("Instrumento no encontrado"));

        String tipo = pluviometro.getTipo() != null ? pluviometro.getTipo().toLowerCase() : "";

        // Para Punto de Medición se obtienen los subtipos del paréntesis
        java.util.List<String> tipos = new java.util.ArrayList<>();
        if (tipo.startsWith("punto de medición") || tipo.startsWith("punto de medicion")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\(([^)]+)\\)").matcher(tipo);
            if (m.find()) {
                for (String s : m.group(1).split(",")) tipos.add(s.trim());
            }
        } else {
            tipos.add(tipo);
        }

        boolean esTermohigro = tipos.stream().anyMatch(t -> t.contains("termohigr"));
        boolean esTermometro = tipos.stream().anyMatch(t -> t.contains("termom") && !t.contains("termohigr"));
        boolean esPluvio     = tipos.stream().anyMatch(t -> t.contains("pluviom"));

        Lectura.LecturaBuilder builder = Lectura.builder()
                .fechaHora(request.getFechaHora())
                .usuario(usuarioEntity.getNombre())
                .idInstrumento(pluviometro.getIdInstrumento())
                .pluviometro(pluviometro);

        // Termohigrómetro → temperatura_maxima, temperatura_minima, humedad_maxima, humedad_minima
        // Si vienen campos th* (Punto de Medición con ambos subtipos) se usan; si no, se usan los genéricos
        if (esTermohigro) {
            Double tMax = request.getThTempMax() != null ? request.getThTempMax() : request.getTempMax();
            Double tMin = request.getThTempMin() != null ? request.getThTempMin() : request.getTempMin();
            Double hMax = request.getThHumMax()  != null ? request.getThHumMax()  : request.getHumMax();
            Double hMin = request.getThHumMin()  != null ? request.getThHumMin()  : request.getHumMin();
            builder.temperaturaMaxima(tMax).temperaturaMinima(tMin)
                   .humedadMaxima(hMax).humedadMinima(hMin);
        }

        // Termómetro → temp_max, temp_min, hum_max, hum_min
        if (esTermometro) {
            Double tMax = request.getTmTempMax() != null ? request.getTmTempMax() : request.getTempMax();
            Double tMin = request.getTmTempMin() != null ? request.getTmTempMin() : request.getTempMin();
            Double hMax = request.getTmHumMax()  != null ? request.getTmHumMax()  : request.getHumMax();
            Double hMin = request.getTmHumMin()  != null ? request.getTmHumMin()  : request.getHumMin();
            builder.tempMax(tMax).tempMin(tMin).humMax(hMax).humMin(hMin);
        }

        // Pluviometro → precipitacion_mm
        if (esPluvio) {
            builder.precipitacionMm(request.getPrecipitacion());
        }

        // valor: primera medición disponible (retrocompatibilidad con Consulta de datos)
        Double valor = request.getPrecipitacion() != null ? request.getPrecipitacion().doubleValue()
                     : request.getTempMax()        != null ? request.getTempMax()
                     : 0.0;
        builder.valor(valor);

        return toResponse(lecturaRepository.save(builder.build()));
    }

    private void verificarAcceso(Long pluviometroId, String email) {
        Long usuarioId = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"))
                .getId();
        pluviometroRepository.findByIdAndUsuarioId(pluviometroId, usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Pluviometro no encontrado"));
    }

    private LecturaResponse toResponse(Lectura l) {
        return LecturaResponse.builder()
                .id(l.getId())
                .valor(l.getValor())
                .fechaRegistro(l.getFechaRegistro())
                .fechaHora(l.getFechaHora())
                .pluviometroId(l.getPluviometro().getId())
                .temperaturaMaxima(l.getTemperaturaMaxima())
                .temperaturaMinima(l.getTemperaturaMinima())
                .humedadMaxima(l.getHumedadMaxima())
                .humedadMinima(l.getHumedadMinima())
                .tempMax(l.getTempMax())
                .tempMin(l.getTempMin())
                .humMax(l.getHumMax())
                .humMin(l.getHumMin())
                .precipitacionMm(l.getPrecipitacionMm())
                .build();
    }
}
