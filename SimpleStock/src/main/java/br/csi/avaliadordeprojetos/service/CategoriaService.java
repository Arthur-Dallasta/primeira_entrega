package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.estoque.Categoria;
import br.csi.avaliadordeprojetos.model.estoque.CategoriaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;

import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class CategoriaService {
    private final CategoriaRepository repository;
    private final br.csi.avaliadordeprojetos.model.estoque.ProdutoRepository produtoRepository;

    public List<Categoria> listar(){
        return repository.findAll();
    }

    @Transactional
    public Categoria salvar(Categoria c){
        // nome obrigatório
        if (c.getNome() == null || c.getNome().isBlank()){
            throw new IllegalArgumentException("Nome da categoria é obrigatório");
        }

        Optional<Categoria> existente = repository.findByNome(c.getNome());
        if (existente.isPresent() && (c.getId() == null || !existente.get().getId().equals(c.getId()))) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome");
        }

        if (c.getAtivo() == null) c.setAtivo(true);

        return repository.save(c);
    }

    @Transactional
    public void excluir(Long id){
        // impedir exclusão se houver produtos associados
    long count = produtoRepository.countByCategoriasId(id);
        if (count > 0) throw new IllegalStateException("Categoria possui produtos e não pode ser excluída");
        repository.deleteById(id);
    }

    @Transactional
    public Categoria desativar(Long id){
        var cat = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));
        cat.setAtivo(false);
        return repository.save(cat);
    }
}
