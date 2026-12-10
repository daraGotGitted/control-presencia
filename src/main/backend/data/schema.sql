PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    surname TEXT,
    nif TEXT NOT NULL,
    type TEXT NOT NULL
);

INSERT INTO users (name, surname, dni)
VALUES ('Angel', 'Manuel Juarez', '52723910K', 'office');

INSERT INTO users (name, surname, dni)
VALUES ('Josefa', 'Maria Dominguez', '18386755A', 'rest');

INSERT INTO users (name, surname, dni)
VALUES ('Juan', 'Manuel Giner', '68396529A', 'guard');
