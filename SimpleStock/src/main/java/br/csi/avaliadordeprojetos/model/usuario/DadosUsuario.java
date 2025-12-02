package br.csi.avaliadordeprojetos.model.usuario;

public record DadosUsuario(Long id, String nome, String email, String nivelAcesso) {
    public DadosUsuario(Usuario usuario) {
        this(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getNivelAcesso());
    }
}
