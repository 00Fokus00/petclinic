-- Пользователи системы (обязательная авторизация). Пароль хранится как {bcrypt}хеш.
CREATE TABLE IF NOT EXISTS users (
    login         VARCHAR(50)  PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL
);

CREATE TABLE IF NOT EXISTS owners (
    id        BIGSERIAL    PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone     VARCHAR(20)  NOT NULL,
    email     VARCHAR(100)
);

-- Пациентов физически не удаляют: is_deleted = TRUE (мягкое удаление).
-- Внешний ключ без каскада: владельца нельзя удалить, пока на него ссылается хоть один пациент.
CREATE TABLE IF NOT EXISTS patients (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(50)  NOT NULL,
    species    VARCHAR(20)  NOT NULL,
    breed      VARCHAR(50),
    birth_date DATE,
    owner_id   BIGINT       NOT NULL REFERENCES owners (id),
    is_deleted BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT now()
);

-- Поля, добавленные позже: для баз, созданных прошлой версией проекта.
ALTER TABLE patients ADD COLUMN IF NOT EXISTS sex      VARCHAR(10);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS neutered BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_patients_owner ON patients (owner_id);

CREATE TABLE IF NOT EXISTS appointments (
    id         BIGSERIAL     PRIMARY KEY,
    patient_id BIGINT        NOT NULL REFERENCES patients (id),
    vet_login  VARCHAR(50)   NOT NULL REFERENCES users (login),
    visit_at   TIMESTAMP     NOT NULL,
    status     VARCHAR(10)   NOT NULL,
    complaints VARCHAR(1000),
    diagnosis  VARCHAR(500),
    cost       NUMERIC(8, 2) CHECK (cost BETWEEN 0 AND 999999.99)
);

CREATE INDEX IF NOT EXISTS idx_appointments_patient ON appointments (patient_id);
CREATE INDEX IF NOT EXISTS idx_appointments_visit_at ON appointments (visit_at);
