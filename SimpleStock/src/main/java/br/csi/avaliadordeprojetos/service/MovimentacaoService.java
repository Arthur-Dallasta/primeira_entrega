package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.estoque.Movimentacao;
import br.csi.avaliadordeprojetos.model.estoque.MovimentacaoRepository;
import br.csi.avaliadordeprojetos.model.estoque.Produto;
import br.csi.avaliadordeprojetos.model.estoque.ProdutoRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class MovimentacaoService {
    private final MovimentacaoRepository repository;
    private final ProdutoRepository produtoRepository;
    public List<Movimentacao> listar(){
        return repository.findAll();
    }

    @Transactional
    public Movimentacao criar(Movimentacao m){
        if (m.getProduto() == null || m.getProduto().getId() == null){
            throw new IllegalArgumentException("Movimentação deve referenciar um produto existente");
        }

        if (m.getQuantidade() == null || m.getQuantidade() <= 0){
            throw new IllegalArgumentException("Quantidade deve ser um inteiro maior que zero");
        }

        Produto produto = produtoRepository.findById(m.getProduto().getId()).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        int q = produto.getQuantidade() == null ? 0 : produto.getQuantidade();
        int novo;
        if ("ENTRADA".equalsIgnoreCase(m.getTipo())) {
            novo = q + m.getQuantidade();
        } else if ("SAIDA".equalsIgnoreCase(m.getTipo())) {
            novo = q - m.getQuantidade();
        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido: use 'ENTRADA' ou 'SAIDA'");
        }

        if (novo < 0) {
            throw new br.csi.avaliadordeprojetos.exception.InvalidStockOperationException("Operação inválida: estoque não pode ficar negativo");
        }

        if (m.getDataMovimentacao() == null) m.setDataMovimentacao(java.time.LocalDateTime.now());

        produto.setQuantidade(novo);
        produtoRepository.save(produto);
        m.setProduto(produto);

        return repository.save(m);
    }

    @Transactional
    public void excluir(Long id){
        var mov = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Movimentação não encontrada"));
        Produto produto = produtoRepository.findById(mov.getProduto().getId()).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        int q = produto.getQuantidade() == null ? 0 : produto.getQuantidade();
        int novo;
        if ("ENTRADA".equalsIgnoreCase(mov.getTipo())) {
            // remover efeito da entrada
            novo = q - mov.getQuantidade();
        } else if ("SAIDA".equalsIgnoreCase(mov.getTipo())) {
            // remover efeito da saída
            novo = q + mov.getQuantidade();
        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido: use 'ENTRADA' ou 'SAIDA'");
        }

        if (novo < 0) {
            throw new br.csi.avaliadordeprojetos.exception.InvalidStockOperationException("Remoção desta movimentação deixaria o estoque negativo");
        }

        produto.setQuantidade(novo);
        produtoRepository.save(produto);
        repository.deleteById(id);
    }
}
