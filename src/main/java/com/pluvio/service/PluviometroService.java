package com.pluvio.service;

import com.pluvio.dto.PluviometroRequest;
import com.pluvio.dto.PluviometroResponse;
import com.pluvio.entity.Pluviometro;
import com.pluvio.entity.Usuario;
import com.pluvio.repository.PluviometroRepository;
import com.pluvio.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PluviometroService {

    private final PluviometroRepository pluviometroRepository;
    private final UsuarioRepository usuarioRepository;

    public List<PluviometroResponse> listarPorUsuario(String email) {
        Usuario usuario = obtenerUsuario(email);
        return pluviometroRepository.findByUsuarioId(usuario.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public PluviometroResponse obtenerPorId(Long id, String email) {
        Usuario usuario = obtenerUsuario(email);
        Pluviometro pluviometro = pluviometroRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pluviometro no encontrado"));
        return toResponse(pluviometro);
    }

    @Transactional
    public PluviometroResponse crear(PluviometroRequest request, String email) {
        Usuario usuario = obtenerUsuario(email);

        String key;
        do {
            key = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        } while (pluviometroRepository.existsByKey(key));

        Pluviometro pluviometro = Pluviometro.builder()
                .nombre(request.getNombre())
                .tipo(request.getTipo())
                .key(key)
                .latitud(request.getLatitud())
                .longitud(request.getLongitud())
                .pais(request.getPais())
                .departamento(request.getDepartamento())
                .ciudad(request.getCiudad())
                .usuario(usuario)
                .build();

        return toResponse(pluviometroRepository.save(pluviometro));
    }

    @Transactional
    public PluviometroResponse actualizar(Long id, PluviometroRequest request, String email) {
        Usuario usuario = obtenerUsuario(email);

        Pluviometro pluviometro = pluviometroRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pluviometro no encontrado"));

        pluviometro.setNombre(request.getNombre());
        pluviometro.setTipo(request.getTipo());
        pluviometro.setLatitud(request.getLatitud());
        pluviometro.setLongitud(request.getLongitud());
        pluviometro.setPais(request.getPais());
        pluviometro.setDepartamento(request.getDepartamento());
        pluviometro.setCiudad(request.getCiudad());

        return toResponse(pluviometroRepository.save(pluviometro));
    }

    @Transactional
    public void eliminar(Long id, String email) {
        Usuario usuario = obtenerUsuario(email);
        Pluviometro pluviometro = pluviometroRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pluviometro no encontrado"));
        pluviometroRepository.delete(pluviometro);
    }

    private Usuario obtenerUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
    }

    private PluviometroResponse toResponse(Pluviometro p) {
        return PluviometroResponse.builder()
                .id(p.getId())
                .idInstrumento(p.getIdInstrumento())
                .nombre(p.getNombre())
                .tipo(p.getTipo())
                .key(p.getKey())
                .latitud(p.getLatitud())
                .longitud(p.getLongitud())
                .pais(p.getPais())
                .departamento(p.getDepartamento())
                .ciudad(p.getCiudad())
                .fechaCreacion(p.getFechaCreacion())
                .fechaActualizacion(p.getFechaActualizacion())
                .usuarioId(p.getUsuario().getId())
                .build();
    }
}
