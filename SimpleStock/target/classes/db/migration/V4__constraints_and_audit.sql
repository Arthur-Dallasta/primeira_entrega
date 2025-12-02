-- V4: constraints para produtos e categorias, coluna criado_por em categorias

-- Garantir uniqueness em codigo_barras e nome de categoria
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_produtos_codigo_barras') THEN
        ALTER TABLE produtos ADD CONSTRAINT uk_produtos_codigo_barras UNIQUE (codigo_barras);
    END IF;
EXCEPTION WHEN duplicate_table THEN
    -- ignore
END$$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_categorias_nome') THEN
        ALTER TABLE categorias ADD CONSTRAINT uk_categorias_nome UNIQUE (nome);
    END IF;
EXCEPTION WHEN duplicate_table THEN
    -- ignore
END$$;

-- Adicionar coluna criado_por em categorias para auditoria (FK para usuarios)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='categorias' AND column_name='criado_por') THEN
        ALTER TABLE categorias ADD COLUMN criado_por INT;
        ALTER TABLE categorias ADD CONSTRAINT fk_categoria_criado_por FOREIGN KEY (criado_por) REFERENCES usuarios(id);
    END IF;
EXCEPTION WHEN duplicate_column THEN
    -- ignore
END$$;
