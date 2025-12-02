package br.csi.avaliadordeprojetos.config;

import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(UsuarioRepository repo, PasswordEncoder encoder){
        return args -> {
            var admin = repo.findByEmail("admin@local");
            if (admin == null){
                Usuario u = new Usuario();
                u.setNome("Administrador");
                u.setEmail("admin@local");
                u.setSenha(encoder.encode("admin123"));
                u.setNivelAcesso("ADMIN");
                u.setAtivo(true);
                repo.save(u);
                System.out.println("[DataSeeder] Usuário admin criado: admin@local / admin123");
            }
        };
    }
}
