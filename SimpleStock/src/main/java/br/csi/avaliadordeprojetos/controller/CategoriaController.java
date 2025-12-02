package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.model.estoque.Categoria;
import br.csi.avaliadordeprojetos.service.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/categoria")
@AllArgsConstructor
@Tag(name = "Categoria", description = "Operações de categoria: listar, criar, excluir, desativar")
public class CategoriaController {
    private final CategoriaService service;
    private final br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository usuarioRepository;

    @GetMapping("/listar")
    @Operation(summary = "Listar categorias", description = "Retorna todas as categorias")
    @ApiResponse(responseCode = "200", description = "Lista de categorias")
    public List<Categoria> listar(){
        return service.listar();
    }

    @PostMapping
    @Operation(summary = "Criar categoria", description = "Cria uma nova categoria. Requer permissões adequadas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria criada"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida")
    })
    public Categoria salvar(@RequestBody Categoria c, Authentication auth){
        if (auth != null && auth.getName() != null){
            var u = usuarioRepository.findByEmail(auth.getName());
            if (u != null) c.setCriadoPor(u);
        }
        return service.salvar(c);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir categoria", description = "Remove uma categoria se não possuir produtos associados")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria excluída"),
            @ApiResponse(responseCode = "400", description = "Operação inválida")
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id){
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/desativar")
    @Operation(summary = "Desativar categoria", description = "Marca a categoria como inativa")
    @ApiResponse(responseCode = "200", description = "Categoria desativada")
    public Categoria desativar(@PathVariable Long id){
        return service.desativar(id);
    }
}
