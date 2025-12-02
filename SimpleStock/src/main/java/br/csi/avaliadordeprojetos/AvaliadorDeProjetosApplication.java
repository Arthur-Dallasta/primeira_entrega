package br.csi.avaliadordeprojetos;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "API Avaliador de projetos",
                version = "1.0",
                description = "Documentação da API Avaliador de projetos",
                contact = @Contact(name = "Suporte", email = "suporte@exemplo")
        )
)
@SpringBootApplication
public class AvaliadorDeProjetosApplication {
    public static void main(String[] args) {
        SpringApplication.run(AvaliadorDeProjetosApplication.class, args);}
}
