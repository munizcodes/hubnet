package com.hubnet.alerta;

import com.hubnet.chamado.Chamado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "alertas_queda")
public class AlertaQueda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String bairro;

    @Column(name = "clientes_afetados", nullable = false)
    private int clientesAfetados;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoAlerta situacao = SituacaoAlerta.ATIVO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "chamado_id", nullable = false)
    private Chamado chamado;

    @Column(name = "detectado_em", nullable = false)
    private LocalDateTime detectadoEm;

    @Column(name = "resolvido_em")
    private LocalDateTime resolvidoEm;

    @PrePersist
    void prePersist() {
        if (this.detectadoEm == null) {
            this.detectadoEm = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public int getClientesAfetados() {
        return clientesAfetados;
    }

    public void setClientesAfetados(int clientesAfetados) {
        this.clientesAfetados = clientesAfetados;
    }

    public SituacaoAlerta getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoAlerta situacao) {
        this.situacao = situacao;
    }

    public Chamado getChamado() {
        return chamado;
    }

    public void setChamado(Chamado chamado) {
        this.chamado = chamado;
    }

    public LocalDateTime getDetectadoEm() {
        return detectadoEm;
    }

    public void setDetectadoEm(LocalDateTime detectadoEm) {
        this.detectadoEm = detectadoEm;
    }

    public LocalDateTime getResolvidoEm() {
        return resolvidoEm;
    }

    public void setResolvidoEm(LocalDateTime resolvidoEm) {
        this.resolvidoEm = resolvidoEm;
    }
}
