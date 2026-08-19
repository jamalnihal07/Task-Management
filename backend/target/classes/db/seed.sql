INSERT INTO tasks (title, description, priority, status, due_date)
VALUES
    ('Plan weekly priorities', 'Review upcoming work and schedule focus blocks.', 'HIGH', 'IN_PROGRESS', CURRENT_DATE + INTERVAL '2 day'),
    ('Update personal budget', 'Record recent expenses and reconcile cards.', 'MEDIUM', 'PENDING', CURRENT_DATE + INTERVAL '5 day'),
    ('Book health checkup', 'Find available appointment slots.', 'LOW', 'PENDING', CURRENT_DATE + INTERVAL '10 day');
