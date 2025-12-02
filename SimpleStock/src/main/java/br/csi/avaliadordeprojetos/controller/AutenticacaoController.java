package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.model.usuario.DadosAutenticacao;
import br.csi.avaliadordeprojetos.service.TokenServiceJWT;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/login")
@AllArgsConstructor
@Tag(name = "Autenticacao", description = "Endpoints de autenticação e geração de token JWT")
public class AutenticacaoController {
    private final AuthenticationManager manager;
    private final TokenServiceJWT tokenService;

    @PostMapping
    @Operation(summary = "Login", description = "Autentica usuário e retorna token JWT")
    @ApiResponse(responseCode = "200", description = "Retorna o token JWT no body: {\"token\": \"...\"}")
    public ResponseEntity<java.util.Map<String, String>> login(@RequestBody DadosAutenticacao dados) {
        try {
            Authentication autenticado = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
            Authentication at = manager.authenticate(autenticado);

            User user = (User) at.getPrincipal();
            String token = tokenService.gerarToken(user);

            return ResponseEntity.ok().body(java.util.Map.of("token", token));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
