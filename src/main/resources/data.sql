MERGE INTO candidate_status (code, label, sort_order) KEY (code) VALUES
    ('NEW',         'New',         1),
    ('SCREENING',   'Screening',   2),
    ('SHORTLISTED', 'Shortlisted', 3),
    ('PLACED',      'Placed',      4),
    ('REJECTED',    'Rejected',    5);

MERGE INTO skill (name) KEY (name) VALUES
    ('Java'), ('Spring Boot'), ('SQL'), ('Python'), ('JavaScript'),
    ('React'), ('Angular'), ('AWS'), ('Azure'), ('Docker'),
    ('Kubernetes'), ('Testing'), ('Microservices'), ('Node.js'), ('DevOps');