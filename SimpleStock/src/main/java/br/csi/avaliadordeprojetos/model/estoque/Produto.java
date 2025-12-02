package br.csi.avaliadordeprojetos.model.estoque;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;
import java.util.List;

@Entity
@Table(name = "produtos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "nome é obrigatório")
    private String nome;
    @Column(columnDefinition = "TEXT")
    private String descricao;
    private BigDecimal preco = BigDecimal.valueOf(0);
    @Min(value = 0, message = "quantidade não pode ser negativa")
    private Integer quantidade = 0;

    @ManyToMany
    @JoinTable(
        name = "produto_categoria",
        joinColumns = @JoinColumn(name = "produto_id"),
        inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    private Set<Categoria> categorias;

    @Transient
    private Long categoriaId;

    @Column(name = "codigo_barras", unique = true, nullable = false)
    @NotBlank(message = "codigoBarras é obrigatório")
    private String codigoBarras;
    private Boolean ativo = true;
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @OneToMany(mappedBy = "produto")
    @JsonIgnore
    private List<br.csi.avaliadordeprojetos.model.estoque.Movimentacao> movimentacoes;
}
