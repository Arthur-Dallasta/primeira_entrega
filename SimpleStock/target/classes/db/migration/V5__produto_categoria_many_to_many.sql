-- Migration V5: converter relação Produto(categoria_id) para Many-to-Many via tabela produto_categoria
-- 1) cria tabela de junção
-- 2) popula com dados existentes (produtos.categoria_id)
-- 3) remove FK e coluna antiga de produtos

BEGIN;

-- criar tabela de junção
CREATE TABLE IF NOT EXISTS produto_categoria (
    produto_id bigint NOT NULL,
    categoria_id bigint NOT NULL,
    PRIMARY KEY (produto_id, categoria_id),
    CONSTRAINT fk_produto_categoria_produto FOREIGN KEY (produto_id) REFERENCES produtos(id) ON DELETE CASCADE,
    CONSTRAINT fk_produto_categoria_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE
);

-- popular tabela de junção a partir da coluna produto.categoria_id existente
INSERT INTO produto_categoria (produto_id, categoria_id)
SELECT id AS produto_id, categoria_id AS categoria_id
FROM produtos
WHERE categoria_id IS NOT NULL;

-- remover constraint FK da coluna categoria_id (se existir)
DO $$
DECLARE
    fk_name text;
BEGIN
    SELECT tc.constraint_name INTO fk_name
    FROM information_schema.table_constraints tc
    JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name
    WHERE tc.table_name = 'produtos' AND kcu.column_name = 'categoria_id' AND tc.constraint_type = 'FOREIGN KEY'
    LIMIT 1;

    IF fk_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE produtos DROP CONSTRAINT %I', fk_name);
    END IF;
EXCEPTION WHEN undefined_table THEN
    -- nothing to do
END$$;

-- remover a coluna categoria_id da tabela produtos (após migração dos dados)
ALTER TABLE produtos DROP COLUMN IF EXISTS categoria_id;

COMMIT;
