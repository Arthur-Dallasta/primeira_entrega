package br.csi.avaliadordeprojetos.model.estoque;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;

@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    @Column(columnDefinition = "TEXT")
    private String descricao;
    private Boolean ativo = true;
    private LocalDateTime dataCriacao = LocalDateTime.now();
    @ManyToOne
    @JoinColumn(name = "criado_por")
    private br.csi.avaliadordeprojetos.model.usuario.Usuario criadoPor;

    @ManyToMany(mappedBy = "categorias")
    @JsonIgnore
    private Set<br.csi.avaliadordeprojetos.model.estoque.Produto> produtos;
}
