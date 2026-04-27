CREATE TABLE IF NOT EXISTS public.specialties (
    id serial4 PRIMARY KEY,
    name varchar(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS public.teachers (
    id serial4 PRIMARY KEY,
    full_name varchar(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.zones (
    id serial4 PRIMARY KEY,
    name varchar(50) NOT NULL UNIQUE,
    color_code varchar(20)
);

CREATE TABLE IF NOT EXISTS public."groups" (
    id serial4 PRIMARY KEY,
    name varchar(50) NOT NULL UNIQUE,
    specialty_id int4 NOT NULL REFERENCES public.specialties(id) ON DELETE RESTRICT,
    teacher_id int4 REFERENCES public.teachers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS public.reasons (
    id serial4 PRIMARY KEY,
    zone_id int4 NOT NULL REFERENCES public.zones(id) ON DELETE CASCADE,
    description text NOT NULL
);

CREATE TABLE IF NOT EXISTS public.students (
    id serial4 PRIMARY KEY,
    full_name varchar(150) NOT NULL,
    group_id int4 NOT NULL REFERENCES public."groups"(id) ON DELETE RESTRICT,
    birth_date date
);

CREATE TABLE IF NOT EXISTS public.accounting_history (
    id serial4 PRIMARY KEY,
    student_id int4 NOT NULL REFERENCES public.students(id) ON DELETE CASCADE,
    reason_id int4 NOT NULL REFERENCES public.reasons(id) ON DELETE RESTRICT,
    date_started date NOT NULL DEFAULT CURRENT_DATE,
    date_ended date
);
