package com.hubnet.cliente;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByDocumentoIgnoreCase(String documento);

    boolean existsByDocumentoIgnoreCaseAndIdNot(String documento, Long id);

    List<Cliente> findAllByOrderByNomeAsc();

    List<Cliente> findByBairroIgnoreCaseOrderByNomeAsc(String bairro);
}
