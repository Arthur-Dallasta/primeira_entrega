package br.csi.avaliadordeprojetos.model.estoque;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
	long countByProdutoId(Long produtoId);
}
