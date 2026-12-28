package com.hubnet.chamado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoComentarioRepository extends JpaRepository<ChamadoComentario, Long> {

    List<ChamadoComentario> findByChamadoIdOrderByCriadoEmAsc(Long chamadoId);
}
