-- Создание последовательности для статусов
CREATE SEQUENCE bank.status_id_seq;

-- Таблица статусов
CREATE TABLE bank.status (
    id INTEGER NOT NULL DEFAULT nextval('bank.status_id_seq'),
    name VARCHAR NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

-- Вставка начальных статусов
INSERT INTO bank.status (name) VALUES ('processing');
INSERT INTO bank.status (name) VALUES ('successful');
INSERT INTO bank.status (name) VALUES ('declined');

-- Создание последовательности для транзакций
CREATE SEQUENCE bank.transaction_id_seq;

-- Таблица транзакций
CREATE TABLE bank.transaction (
    id INTEGER NOT NULL DEFAULT nextval('bank.transaction_id_seq'),
    source_bank_book_id INTEGER NOT NULL,
    target_bank_book_id INTEGER NOT NULL,
    amount NUMERIC NOT NULL,
    initiation_date TIMESTAMP NOT NULL,
    completion_date TIMESTAMP,
    status_id INTEGER NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (source_bank_book_id) REFERENCES bank.bank_book(id),
    FOREIGN KEY (target_bank_book_id) REFERENCES bank.bank_book(id),
    FOREIGN KEY (status_id) REFERENCES bank.status(id)
);