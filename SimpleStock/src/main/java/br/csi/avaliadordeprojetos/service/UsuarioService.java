package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.usuario.DadosUsuario;
import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class UsuarioService {
    private final UsuarioRepository repository;

    public DadosUsuario cadastrar(Usuario usuario) {
        usuario.setSenha(new BCryptPasswordEncoder().encode(usuario.getSenha()));
        return new DadosUsuario(repository.save(usuario));
    }

    public DadosUsuario findUsuario(Long id) {
        Usuario usuario = repository.getReferenceById(id);
        return new DadosUsuario(usuario);
    }

    public List<DadosUsuario> findAllUsuarios() {
        return repository.findAll().stream().map(DadosUsuario::new).toList();
    }
}
