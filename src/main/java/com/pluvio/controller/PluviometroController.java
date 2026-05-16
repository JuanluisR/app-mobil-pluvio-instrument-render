package com.pluvio.controller;

import com.pluvio.dto.PluviometroRequest;
import com.pluvio.dto.PluviometroResponse;
import com.pluvio.service.PluviometroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pluviometros")
@RequiredArgsConstructor
public class PluviometroController {

    private final PluviometroService pluviometroService;

    /**
     * GET /api/pluviometros
     * Lista todos los pluviometros del usuario autenticado (home).
     */
    @GetMapping
    public ResponseEntity<List<PluviometroResponse>> listar(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<PluviometroResponse> lista = pluviometroService.listarPorUsuario(userDetails.getUsername());
        return ResponseEntity.ok(lista);
    }

    /**
     * GET /api/pluviometros/{id}
     * Obtiene un pluviometro por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PluviometroResponse> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        PluviometroResponse response = pluviometroService.obtenerPorId(id, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/pluviometros
     * Crea un nuevo pluviometro.
     */
    @PostMapping
    public ResponseEntity<PluviometroResponse> crear(
            @Valid @RequestBody PluviometroRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        PluviometroResponse response = pluviometroService.crear(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PUT /api/pluviometros/{id}
     * Actualiza un pluviometro existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PluviometroResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PluviometroRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        PluviometroResponse response = pluviometroService.actualizar(id, request, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/pluviometros/{id}
     * Elimina un pluviometro.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        pluviometroService.eliminar(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
