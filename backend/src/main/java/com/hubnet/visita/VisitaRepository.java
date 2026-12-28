package com.hubnet.visita;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitaRepository extends JpaRepository<Visita, Long> {

    List<Visita> findAllByOrderByInicioPrevistoAsc();

    List<Visita> findByTecnicoIdOrderByInicioPrevistoAsc(Long tecnicoId);

    @Query("""
            SELECT COUNT(v) > 0
            FROM Visita v
            WHERE v.tecnico.id = :tecnicoId
              AND v.situacao <> com.hubnet.visita.SituacaoVisita.CANCELADA
              AND v.inicioPrevisto < :fimPrevisto
              AND v.fimPrevisto > :inicioPrevisto
            """)
    boolean existeConflitoHorario(
            @Param("tecnicoId") Long tecnicoId,
            @Param("inicioPrevisto") LocalDateTime inicioPrevisto,
            @Param("fimPrevisto") LocalDateTime fimPrevisto
    );
}
