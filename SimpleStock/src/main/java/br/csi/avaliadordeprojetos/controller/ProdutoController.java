package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.model.estoque.Produto;
import br.csi.avaliadordeprojetos.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/produto")
@AllArgsConstructor
@Tag(name = "Produto", description = "Operações de produtos (listar, criar, obter)")
public class ProdutoController {
    private final ProdutoService service;

    @GetMapping("/listar")
    @Operation(summary = "Listar produtos", description = "Retorna todos os produtos cadastrados")
    @ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso")
    public ResponseEntity<List<Produto>> listar(){
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    @Operation(summary = "Criar produto", description = "Cria um novo produto. Requer campos válidos.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto criado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida")
    })
    public ResponseEntity<Produto> salvar(@RequestBody @Valid Produto p){
        Produto criado = service.salvar(p);
        return ResponseEntity.created(URI.create("/produto/" + criado.getId())).body(criado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter produto por id", description = "Retorna um produto se existir")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<Produto> get(@PathVariable Long id){
        Produto p = service.findById(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(p);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir produto", description = "Exclui um produto (requer permissão ADMIN)")
    @ApiResponse(responseCode = "204", description = "Produto excluído com sucesso")
    public ResponseEntity<Void> excluir(@PathVariable Long id){
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
