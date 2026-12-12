package com.gabrieldalmoro.controlefinanceiro.model;

import com.gabrieldalmoro.controlefinanceiro.model.enums.PeriodoMeta;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusMeta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "meta")
public class Meta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String descricao;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PeriodoMeta periodo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorLimite;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate dataFim;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusMeta status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
}