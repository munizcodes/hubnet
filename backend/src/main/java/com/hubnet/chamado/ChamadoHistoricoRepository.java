package com.hubnet.chamado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoHistoricoRepository extends JpaRepository<ChamadoHistorico, Long> {

    List<ChamadoHistorico> findByChamadoIdOrderByCriadoEmDesc(Long chamadoId);
}
