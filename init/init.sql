ALTER DATABASE test_db SET timezone TO 'UTC';
ALTER ROLE test SET timezone TO 'UTC';

create table if not exists task_categories (
    id serial primary key,
    name varchar(100) not null unique
);

INSERT INTO task_categories (name)
VALUES ('Особисті'), ('Навчання'), ('Робота')
ON CONFLICT (name) DO NOTHING;

create table if not exists tasks (
    id serial primary key,
    title varchar(255) not null,
    description TEXT,
    priority int not null,
    completed boolean not null default false,
    date date not null,
    recursive_type int not null default -1,
    category_id bigint references task_categories(id)
);

INSERT INTO tasks (title, description, priority, completed, date, recursive_type, category_id) VALUES
('Ранкова зарядка', '30 хвилин розтяжки та кардіо', 3, false, CURRENT_DATE, 1,
 (SELECT id FROM task_categories WHERE name = 'Особисті')),
('Купити продукти', 'Молоко, хліб, яйця, овочі', 2, false, CURRENT_DATE + 1, -1,
 (SELECT id FROM task_categories WHERE name = 'Особисті')),
('Зробити лабораторну №6', 'Spring Data JPA та транзакції', 3, false, CURRENT_DATE + 2, -1,
 (SELECT id FROM task_categories WHERE name = 'Навчання')),
('Підготувати звіт', 'Опис виконаної роботи та скріншоти', 2, false, CURRENT_DATE + 3, -1,
 (SELECT id FROM task_categories WHERE name = 'Навчання')),
('Тижневий огляд коду', 'Code review команди', 1, false, CURRENT_DATE + 7, 2,
 (SELECT id FROM task_categories WHERE name = 'Робота')),
('Виконана задача (приклад)', 'Вже закрита', 1, true, CURRENT_DATE - 2, -1,
 (SELECT id FROM task_categories WHERE name = 'Робота'));