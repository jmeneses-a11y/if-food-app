package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Usuario comprador;

    @ManyToOne
    private Produto produto;

    private Integer quantidade;
    private String horarioRetirada;
    private String formaPagamento; // PIX ou DINHEIRO
    private String detalheTroco;   // Ex: "Não precisa de troco" ou "Troco para R$ 20,00"
    private String status;         // RESERVADO, PRONTO, ENTREGUE, CANCELADO

    @Column(columnDefinition = "TEXT")
    private String comprovantePixBase64;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getComprador() { return comprador; }
    public void setComprador(Usuario comprador) { this.comprador = comprador; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public String getHorarioRetirada() { return horarioRetirada; }
    public void setHorarioRetirada(String horarioRetirada) { this.horarioRetirada = horarioRetirada; }

    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }

    public String getDetalheTroco() { return detalheTroco; }
    public void setDetalheTroco(String detalheTroco) { this.detalheTroco = detalheTroco; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getComprovantePixBase64() { return comprovantePixBase64; }
    public void setComprovantePixBase64(String comprovantePixBase64) { this.comprovantePixBase64 = comprovantePixBase64; }
}