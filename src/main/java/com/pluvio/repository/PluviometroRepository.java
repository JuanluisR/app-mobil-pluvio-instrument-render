package com.pluvio.repository;

import com.pluvio.entity.Pluviometro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PluviometroRepository extends JpaRepository<Pluviometro, Long> {
    List<Pluviometro> findByUsuarioId(Long usuarioId);
    Optional<Pluviometro> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByKey(String key);
    boolean existsByKeyAndIdNot(String key, Long id);
}
