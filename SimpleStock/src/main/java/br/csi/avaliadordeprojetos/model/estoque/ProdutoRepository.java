package br.csi.avaliadordeprojetos.model.estoque;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
	Optional<Produto> findByCodigoBarras(String codigoBarras);
	long countByCategoriasId(Long categoriaId);
}
