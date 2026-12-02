CREATE TABLE IF NOT EXISTS controle_entrada (
    id INTEGER PRIMARY KEY CHECK (id = 1)
);

MERGE INTO controle_entrada (id) KEY (id) VALUES (1);
