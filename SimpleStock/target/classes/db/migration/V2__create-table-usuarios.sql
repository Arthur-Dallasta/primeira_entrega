CREATE TABLE usuarios (
    id SERIAL NOT NULL PRIMARY KEY,
    login TEXT UNIQUE NOT NULL,
    senha TEXT NOT NULL,
    permissao TEXT
);