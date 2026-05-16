package com.pluvio.controller;

import com.pluvio.dto.LecturaRegistroRequest;
import com.pluvio.dto.LecturaResponse;
import com.pluvio.service.LecturaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pluviometros/{pluviometroId}/lecturas")
@RequiredArgsConstructor
public class LecturaController {

    private final LecturaService lecturaService;

    /**
     * GET /api/pluviometros/{id}/lecturas/ultima
     * Retorna la última lectura registrada.
     */
    @GetMapping("/ultima")
    public ResponseEntity<LecturaResponse> ultima(
            @PathVariable Long pluviometroId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return lecturaService.ultimaLectura(pluviometroId, userDetails.getUsername())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     * GET /api/pluviometros/{id}/lecturas?limite=100
     */
    @GetMapping
    public ResponseEntity<List<LecturaResponse>> historial(
            @PathVariable Long pluviometroId,
            @RequestParam(defaultValue = "100") int limite,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                lecturaService.historial(pluviometroId, userDetails.getUsername(), limite));
    }

    /**
     * GET /api/pluviometros/{id}/lecturas/rango?inicio=2026-04-01&fin=2026-04-14
     */
    @GetMapping("/rango")
    public ResponseEntity<List<LecturaResponse>> rango(
            @PathVariable Long pluviometroId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @AuthenticationPrincipal UserDetails userDetails) {

        LocalDateTime desde = inicio.atStartOfDay();
        LocalDateTime hasta = fin.atTime(23, 59, 59);

        return ResponseEntity.ok(
                lecturaService.historialPorRango(
                        pluviometroId, userDetails.getUsername(), desde, hasta));
    }

    /**
     * POST /api/pluviometros/{pluviometroId}/lecturas
     * Registra una nueva lectura con campos según el tipo de instrumento.
     */
    @PostMapping
    public ResponseEntity<LecturaResponse> registrar(
            @PathVariable Long pluviometroId,
            @Valid @RequestBody LecturaRegistroRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lecturaService.registrar(pluviometroId, request, userDetails.getUsername()));
    }
}
