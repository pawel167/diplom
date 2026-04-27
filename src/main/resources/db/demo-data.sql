INSERT INTO specialties (name) VALUES
('Информационные системы'),
('Экономика и бухучет')
ON CONFLICT DO NOTHING;

INSERT INTO teachers (full_name) VALUES
('Иванова Ольга Сергеевна'),
('Петров Алексей Викторович')
ON CONFLICT DO NOTHING;

INSERT INTO zones (name, color_code) VALUES
('Зеленая', '#3CB371'),
('Желтая', '#FFD700'),
('Красная', '#DC143C')
ON CONFLICT DO NOTHING;

INSERT INTO "groups" (name, specialty_id, teacher_id)
SELECT 'ИС-21', s.id, t.id FROM specialties s, teachers t
WHERE s.name='Информационные системы' AND t.full_name='Иванова Ольга Сергеевна'
ON CONFLICT DO NOTHING;

INSERT INTO "groups" (name, specialty_id, teacher_id)
SELECT 'ЭБ-11', s.id, t.id FROM specialties s, teachers t
WHERE s.name='Экономика и бухучет' AND t.full_name='Петров Алексей Викторович'
ON CONFLICT DO NOTHING;

INSERT INTO reasons (zone_id, description)
SELECT z.id, 'Пропуски занятий без уважительной причины' FROM zones z WHERE z.name='Желтая'
ON CONFLICT DO NOTHING;

INSERT INTO reasons (zone_id, description)
SELECT z.id, 'Нарушение дисциплины' FROM zones z WHERE z.name='Красная'
ON CONFLICT DO NOTHING;

INSERT INTO students (full_name, group_id, birth_date)
SELECT 'Сидоров Павел Андреевич', g.id, '2006-05-11' FROM "groups" g WHERE g.name='ИС-21'
ON CONFLICT DO NOTHING;
