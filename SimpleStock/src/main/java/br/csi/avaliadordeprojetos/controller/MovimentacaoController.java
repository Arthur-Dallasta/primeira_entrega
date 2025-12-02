package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.model.estoque.Movimentacao;
import br.csi.avaliadordeprojetos.service.MovimentacaoService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import java.net.URI;

import java.util.List;

@RestController
@RequestMapping("/movimentacao")
@AllArgsConstructor
@Tag(name = "Movimentacao", description = "Registra entradas e saídas de estoque")
public class MovimentacaoController {
    private final MovimentacaoService service;

    @GetMapping("/listar")
    @Operation(summary = "Listar movimentações", description = "Retorna todas as movimentações de estoque")
    @ApiResponse(responseCode = "200", description = "Lista de movimentações")
    public ResponseEntity<List<Movimentacao>> listar(){
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    @Operation(summary = "Criar movimentação", description = "Registra entrada ou saída de produto no estoque")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimentação criada"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida ou operação de estoque inválida")
    })
    public ResponseEntity<Movimentacao> criar(@RequestBody @Valid Movimentacao m){
        Movimentacao criado = service.criar(m);
        return ResponseEntity.created(URI.create("/movimentacao/" + criado.getId())).body(criado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir movimentação", description = "Exclui uma movimentação e reverte o estoque (requere permissão ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movimentação excluída"),
            @ApiResponse(responseCode = "400", description = "Operação inválida")
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id){
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
