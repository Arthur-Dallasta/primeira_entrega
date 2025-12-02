package br.csi.avaliadordeprojetos.model.usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity(name = "Usuario")
@Table(name = "usuarios")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @NotNull @Email
    private String email;
    @NotNull
    private String senha;
    private String telefone;
    private String nivelAcesso;
    private Boolean ativo = true;
    private java.time.LocalDateTime dataCriacao = java.time.LocalDateTime.now();

    @OneToMany(mappedBy = "usuario")
    @JsonIgnore
    private List<br.csi.avaliadordeprojetos.model.estoque.Movimentacao> movimentacoes;
}
