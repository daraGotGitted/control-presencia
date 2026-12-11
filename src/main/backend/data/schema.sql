PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    surname TEXT,
    nif TEXT NOT NULL,
    type TEXT NOT NULL,
    schedule INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS schedules (
    id INTEGER PRIMARY KEY,
    schedule TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS turnRecord (
    id INTEGER PRIMARY KEY,
    nif TEXT NOT NULL,
    name TEXT NOT NULL,
    date DATETIME,
    day TEXT NOT NULL,
    turnDate TEXT NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_turnRecord_nif_turnDate
    ON turnRecord (nif, turnDate);

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('Angel', 'Manuel Juarez', '52723910K', 'office', 1);

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('Josefa', 'Maria Dominguez', '18386755A', 'rest', 1);

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('Juan', 'Manuel Giner', '68396529A', 'guard', 1);

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('admin', 'admin', '00000000A', 'none', 0);
