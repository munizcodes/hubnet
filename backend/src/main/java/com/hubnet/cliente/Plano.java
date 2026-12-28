package com.hubnet.cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "planos")
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(name = "velocidade_mbps", nullable = false)
    private Integer velocidadeMbps;

    @Column(name = "valor_mensal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMensal;

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Integer getVelocidadeMbps() {
        return velocidadeMbps;
    }

    public BigDecimal getValorMensal() {
        return valorMensal;
    }
}
