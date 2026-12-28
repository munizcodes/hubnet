package com.hubnet.chamado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findAllByOrderByCriadoEmDesc();

    List<Chamado> findByCriadoEmBetweenOrderByCriadoEmDesc(LocalDateTime inicio, LocalDateTime fim);

    Optional<Chamado> findFirstByTipoAndBairroIgnoreCaseAndSituacaoIn(
            TipoChamado tipo,
            String bairro,
            List<SituacaoChamado> situacoes
    );
}
