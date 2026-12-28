package com.hubnet.alerta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AlertaQuedaRepository extends JpaRepository<AlertaQueda, Long> {

    Optional<AlertaQueda> findFirstByBairroIgnoreCaseAndSituacao(String bairro, SituacaoAlerta situacao);

    List<AlertaQueda> findAllByOrderByDetectadoEmDesc();

    List<AlertaQueda> findByDetectadoEmBetweenOrderByDetectadoEmDesc(LocalDateTime inicio, LocalDateTime fim);
}
