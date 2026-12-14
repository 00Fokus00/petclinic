-- Демо-данные. Spring Boot выполняет этот файл при старте после schema.sql (spring.sql.init.mode=always).
-- Данные добавляются только в ПУСТЫЕ таблицы, поэтому перезапуск не создаёт дублей и не перезаписывает
-- то, что вы уже ввели. Чтобы получить демо-данные заново:
--   TRUNCATE appointments, patients, owners, users RESTART IDENTITY CASCADE;

-- Пользователи: admin / admin123 (администратор), vet1 и vet2 / vet123 (ветеринарные врачи).
INSERT INTO users (login, password_hash, role)
SELECT v.login, v.password_hash, v.role
FROM (VALUES
    ('admin', '{bcrypt}$2a$10$aZjgef8bsCQSMV2RNc1F0OIO7PAa0WuMTojiw.RThaBM2OJvTVdfS', 'ADMIN'),
    ('vet1',  '{bcrypt}$2a$10$yxo1kC0u46Awtta67x9jMurxNp2hBFD9ZX1RY9qZ5FvM3lPJFb44O', 'VET'),
    ('vet2',  '{bcrypt}$2a$10$yxo1kC0u46Awtta67x9jMurxNp2hBFD9ZX1RY9qZ5FvM3lPJFb44O', 'VET')
) AS v(login, password_hash, role)
WHERE NOT EXISTS (SELECT 1 FROM users);

INSERT INTO owners (full_name, phone, email)
SELECT v.full_name, v.phone, v.email
FROM (VALUES
    ('Иванов Иван Иванович',       '+7 (900) 123-45-67', 'ivanov@example.com'),
    ('Петрова Мария Сергеевна',    '+7 (911) 234-56-78', 'petrova@mail.ru'),
    ('Сидоров Алексей Петрович',   '+7 (922) 345-67-89', NULL),
    ('Кузнецова Елена Андреевна',  '+7 (933) 456-78-90', 'kuznetsova@example.org'),
    ('Смирнов Дмитрий Олегович',   '+7 (944) 567-89-01', NULL),
    ('Попова Анна Викторовна',     '+7 (955) 678-90-12', 'popova.anna@example.com'),
    ('Волков Сергей Николаевич',   '+7 (966) 789-01-23', NULL),
    ('Морозова Ольга Игоревна',    '+7 (977) 890-12-34', 'morozova@example.com')
) AS v(full_name, phone, email)
WHERE NOT EXISTS (SELECT 1 FROM owners);

-- Владелец связывается по телефону. У Морозовой пациентов нет: её можно удалить на странице владельцев.
-- Два пациента (Пушок, Рыжик) помечены удалёнными: их видно по галочке «Удалённые», восстановить может админ.
INSERT INTO patients (name, species, breed, birth_date, sex, neutered, owner_id, is_deleted, created_at)
SELECT v.name, v.species, v.breed, v.birth_date, v.sex, v.neutered, o.id, v.is_deleted, v.created_at
FROM (VALUES
    ('Барсик',  'CAT',     'Сиамская',            DATE '2020-05-17', 'MALE',   TRUE,  '+7 (900) 123-45-67', FALSE, now() - interval '120 days'),
    ('Рекс',    'DOG',     'Немецкая овчарка',    DATE '2018-09-10', 'MALE',   FALSE, '+7 (900) 123-45-67', FALSE, now() - interval '95 days'),
    ('Мурка',   'CAT',     'Британская',          DATE '2021-03-02', 'FEMALE', TRUE,  '+7 (911) 234-56-78', FALSE, now() - interval '80 days'),
    ('Пушок',   'CAT',     'Мейн-кун',            DATE '2017-04-12', 'MALE',   TRUE,  '+7 (911) 234-56-78', TRUE,  now() - interval '180 days'),
    ('Шарик',   'DOG',     'Дворняга',            DATE '2016-07-21', 'MALE',   TRUE,  '+7 (922) 345-67-89', FALSE, now() - interval '200 days'),
    ('Рыжик',   'CAT',     'Персидская',          DATE '2015-10-03', 'MALE',   FALSE, '+7 (922) 345-67-89', TRUE,  now() - interval '170 days'),
    ('Кеша',    'BIRD',    'Волнистый попугай',   DATE '2023-01-15', 'MALE',   FALSE, '+7 (933) 456-78-90', FALSE, now() - interval '30 days'),
    ('Хома',    'RODENT',  'Джунгарский хомяк',   DATE '2024-02-01', NULL,     FALSE, '+7 (933) 456-78-90', FALSE, now() - interval '12 days'),
    ('Белка',   'RODENT',  'Дегу',                DATE '2022-06-30', 'FEMALE', FALSE, '+7 (944) 567-89-01', FALSE, now() - interval '45 days'),
    ('Бим',     'DOG',     'Лабрадор',            DATE '2019-11-05', 'MALE',   TRUE,  '+7 (944) 567-89-01', FALSE, now() - interval '60 days'),
    ('Снежок',  'CAT',     NULL,                  NULL,              NULL,     FALSE, '+7 (955) 678-90-12', FALSE, now() - interval '7 days'),
    ('Тоша',    'DOG',     'Корги',               DATE '2022-12-25', 'MALE',   FALSE, '+7 (955) 678-90-12', FALSE, now() - interval '3 days'),
    ('Гоша',    'REPTILE', 'Красноухая черепаха', DATE '2020-08-08', 'MALE',   FALSE, '+7 (966) 789-01-23', FALSE, now() - interval '150 days'),
    ('Лаки',    'DOG',     'Той-терьер',          DATE '2024-06-18', 'FEMALE', FALSE, '+7 (966) 789-01-23', FALSE, now() - interval '1 days')
) AS v(name, species, breed, birth_date, sex, neutered, owner_phone, is_deleted, created_at)
JOIN owners o ON o.phone = v.owner_phone
WHERE NOT EXISTS (SELECT 1 FROM patients);

-- Приёмы: разные статусы, врачи и даты (в том числе будущие). Пациент задаётся по кличке.
-- У Снежка, Тоши и Лаки приёмов нет: у них пустая «дата последнего приёма».
INSERT INTO appointments (patient_id, vet_login, visit_at, status, complaints, diagnosis, cost)
SELECT p.id, v.vet, date_trunc('day', now()) + v.shift + v.at_time, v.status, v.complaints, v.diagnosis, v.cost
FROM (VALUES
    ('Барсик', 'vet1', interval '-100 days', interval '10 hours', 'DONE',      'Плановая вакцинация',            'Здоров',                       1500.00),
    ('Барсик', 'vet1', interval '-40 days',  interval '11 hours', 'DONE',      'Вялость, плохой аппетит',        'Гастрит',                      3200.50),
    ('Барсик', 'vet2', interval '5 days',    interval '12 hours', 'PLANNED',   'Повторный осмотр',               NULL,                           NULL),
    ('Рекс',   'vet2', interval '-90 days',  interval '9 hours',  'DONE',      'Хромота на левую лапу',          'Растяжение связок',            4100.00),
    ('Рекс',   'vet2', interval '-20 days',  interval '15 hours', 'DONE',      'Контрольный осмотр',             'Выздоровление',                900.00),
    ('Мурка',  'vet1', interval '-70 days',  interval '10 hours', 'DONE',      'Стерилизация',                   'Операция прошла без осложнений', 8500.00),
    ('Мурка',  'vet1', interval '-10 days',  interval '16 hours', 'CANCELLED', 'Снятие швов',                    NULL,                           NULL),
    ('Мурка',  'vet1', interval '2 days',    interval '14 hours', 'PLANNED',   'Снятие швов (перенос)',          NULL,                           NULL),
    ('Пушок',  'vet2', interval '-160 days', interval '13 hours', 'DONE',      'Кашель',                         'Бронхит',                      2700.00),
    ('Шарик',  'vet1', interval '-180 days', interval '10 hours', 'DONE',      'Чесотка, потеря шерсти',         'Дерматит',                     2300.00),
    ('Шарик',  'vet1', interval '-60 days',  interval '12 hours', 'DONE',      'Контроль после лечения',         'Выздоровление',                800.00),
    ('Рыжик',  'vet2', interval '-150 days', interval '17 hours', 'DONE',      'Осмотр глаз',                    'Конъюнктивит',                 1800.00),
    ('Кеша',   'vet2', interval '-25 days',  interval '11 hours', 'DONE',      'Перья выпадают',                 'Стресс, коррекция питания',    1200.00),
    ('Кеша',   'vet2', interval '14 days',   interval '11 hours', 'PLANNED',   'Контроль питания',               NULL,                           NULL),
    ('Хома',   'vet1', interval '-8 days',   interval '9 hours',  'DONE',      'Осмотр после покупки',           'Здоров',                       500.00),
    ('Белка',  'vet2', interval '-40 days',  interval '14 hours', 'DONE',      'Опухание щеки',                  'Абсцесс',                      3600.00),
    ('Белка',  'vet2', interval '-5 days',   interval '14 hours', 'CANCELLED', 'Контрольный осмотр',             NULL,                           NULL),
    ('Бим',    'vet1', interval '-55 days',  interval '10 hours', 'DONE',      'Вакцинация',                     'Здоров',                       1700.00),
    ('Бим',    'vet1', interval '-3 days',   interval '12 hours', 'DONE',      'Расстройство желудка',           'Пищевая интоксикация',         2900.00),
    ('Бим',    'vet2', interval '7 days',    interval '10 hours', 'PLANNED',   'Контрольный осмотр',             NULL,                           NULL),
    ('Гоша',   'vet2', interval '-120 days', interval '16 hours', 'DONE',      'Мягкий панцирь',                 'Нехватка кальция',             2100.00),
    ('Гоша',   'vet2', interval '-1 days',   interval '15 hours', 'DONE',      'Контроль питания',               'Динамика положительная',       700.00),
    ('Белка',  'vet1', interval '30 days',   interval '13 hours', 'PLANNED',   'Плановый осмотр',                NULL,                           NULL)
) AS v(pname, vet, shift, at_time, status, complaints, diagnosis, cost)
JOIN patients p ON p.name = v.pname
WHERE NOT EXISTS (SELECT 1 FROM appointments);
