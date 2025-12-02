package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.estoque.Produto;
import br.csi.avaliadordeprojetos.model.estoque.ProdutoRepository;
import br.csi.avaliadordeprojetos.model.estoque.CategoriaRepository;
import br.csi.avaliadordeprojetos.model.estoque.Categoria;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.HashSet;

import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ProdutoService {
    private final ProdutoRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final br.csi.avaliadordeprojetos.model.estoque.MovimentacaoRepository movimentacaoRepository;

    public List<Produto> listar(){
        return repository.findAll();
    }
    @Transactional
    public Produto salvar(Produto p){
        // validações de negócio
        if (p.getNome() == null || p.getNome().isBlank()) {
            throw new IllegalArgumentException("Produto precisa de um nome");
        }

        if (p.getCodigoBarras() == null || p.getCodigoBarras().isBlank()){
            throw new IllegalArgumentException("Produto precisa de um código único");
        }

        // checar unicidade do código
        Produto existente = repository.findByCodigoBarras(p.getCodigoBarras()).orElse(null);
        if (existente != null && !Objects.equals(existente.getId(), p.getId())){
            throw new IllegalArgumentException("Código de barras já cadastrado para outro produto");
        }

        // quantidade inicial não negativa
        if (p.getQuantidade() != null && p.getQuantidade() < 0){
            throw new IllegalArgumentException("Quantidade inicial não pode ser negativa");
        }

        // se categoria associada via categoriaId transitório, ou via conjuntos de categorias
        if ((p.getCategorias() == null || p.getCategorias().isEmpty()) && p.getCategoriaId() != null){
            var catOpt = categoriaRepository.findById(p.getCategoriaId());
            if (catOpt.isEmpty()){
                throw new IllegalArgumentException("Categoria informada não existe");
            }
            if (!Boolean.TRUE.equals(catOpt.get().getAtivo())){
                throw new IllegalArgumentException("Categoria está desativada e não pode ser associada");
            }
            var set = new HashSet<Categoria>();
            set.add(catOpt.get());
            p.setCategorias(set);
        } else if (p.getCategorias() != null && !p.getCategorias().isEmpty()){
            // regra de negócio: produto só pode pertencer a UMA única categoria
            if (p.getCategorias().size() > 1) {
                throw new IllegalArgumentException("Produto só pode pertencer a uma única categoria");
            }
            // validar a única categoria informada
            var only = p.getCategorias().iterator().next();
            if (only == null || only.getId() == null) {
                throw new IllegalArgumentException("Categoria informada inválida");
            }
            var catOpt = categoriaRepository.findById(only.getId());
            if (catOpt.isEmpty()) throw new IllegalArgumentException("Categoria informada não existe");
            if (!Boolean.TRUE.equals(catOpt.get().getAtivo())) throw new IllegalArgumentException("Categoria está desativada e não pode ser associada");
            var validated = new HashSet<Categoria>();
            validated.add(catOpt.get());
            p.setCategorias(validated);
        }

        return repository.save(p);
    }

    public Produto findById(Long id){
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public void excluir(Long id){
        repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        long movCount = movimentacaoRepository.countByProdutoId(id);
        if (movCount > 0) {
            throw new IllegalArgumentException("Produto possui movimentações e não pode ser excluído");
        }
        repository.deleteById(id);
    }
}
