package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AutenticacaoService implements UserDetailsService {
    private final UsuarioRepository repository;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Usuario usuario = repository.findByEmail(login);

        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario nao encontrado");
        }

        String role = usuario.getNivelAcesso() == null ? "USER" : usuario.getNivelAcesso();

        UserDetails user = User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())
                .authorities(role)
                .build();

        return user;
    }
}
