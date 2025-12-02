package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.model.usuario.DadosUsuario;
import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuario")
@AllArgsConstructor
@Tag(name = "Usuario", description = "Operações de gerenciamento de usuários")
public class UsuarioController {
    private final UsuarioService service;

    @PostMapping
    @Operation(summary = "Criar usuário", description = "Cadastra um novo usuário no sistema")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    public ResponseEntity<DadosUsuario> criar(
            @RequestBody @Valid Usuario usuario,
            UriComponentsBuilder uriBuilder
    ) {
        DadosUsuario usuarioCriado = service.cadastrar(usuario);
        URI uri = uriBuilder.path("/usuario/{id}").buildAndExpand(usuario.getId()).toUri();
        return ResponseEntity.created(uri).body(usuarioCriado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por id", description = "Retorna dados do usuário informado")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado")
    public ResponseEntity<DadosUsuario> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findUsuario(id));
    }

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Retorna a lista de todos os usuários")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public ResponseEntity<List<DadosUsuario>> findAll() {
        return ResponseEntity.ok(service.findAllUsuarios());
    }
}
