package com.pluvio.repository;

import com.pluvio.entity.Lectura;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    Optional<Lectura> findTopByPluviometroIdOrderByFechaRegistroDesc(Long pluviometroId);

    List<Lectura> findByPluviometroIdOrderByFechaRegistroDesc(Long pluviometroId, Pageable pageable);

    List<Lectura> findByPluviometroIdOrderByFechaRegistroAsc(Long pluviometroId);

    // Consulta por rango de fechas (ascendente para graficar)
    List<Lectura> findByPluviometroIdAndFechaRegistroBetweenOrderByFechaRegistroAsc(
            Long pluviometroId, LocalDateTime inicio, LocalDateTime fin);
}
