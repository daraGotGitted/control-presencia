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
                                          date INTEGER NOT NULL,
                                          day TEXT NOT NULL,
                                          turnDate TEXT NOT NULL,
                                          type TEXT NOT NULL DEFAULT 'IN'
);

CREATE INDEX IF NOT EXISTS idx_turnRecord_nif_turnDate
    ON turnRecord (nif, turnDate);

INSERT INTO schedules (id, schedule) VALUES (
                                                1,
                                                '{
  "MONDAY": {
    "start": "08:00:00",
    "end": "21:30:00"
  },
  "TUESDAY": {
    "start": "08:00:00",
    "end": "21:30:00"
  },
  "WEDNESDAY": {
    "start": "08:00:00",
    "end": "21:30:00"
  },
  "THURSDAY": {
    "start": "08:00:00",
    "end": "21:30:00"
  },
  "FRIDAY": {
    "start": "08:00:00",
    "end": "21:30:00"
  }
}'
                                            );

INSERT INTO schedules (id, schedule) VALUES (
                                                2,
                                                '{
  "MONDAY": {
    "start": "08:30:00",
    "end": "12:30:00",
    "start2": "16:30:00",
    "end2": "21:00:00"
  },
  "THURSDAY": {
    "start": "16:30:00",
    "end": "17:30:00",
    "start2": "21:00:00",
    "end2": "23:30:00"
  },
  "FRIDAY": {
    "start": "06:30:00",
    "end": "13:30:00",
    "start2": "14:00:00",
    "end2": "18:00:00"
  }
}'
                                            );

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('Angel', 'Manuel Juarez', '52723910K', 'office', 1);

INSERT INTO users (name, surname, nif, type, schedule)
VALUES ('Josefa', 'Maria Dominguez', '18386755A', 'rest', 2);

INSERT INTO turnRecord (nif, name, date, day, turnDate, type) VALUES
                                                                  ('52723910K', 'Angel', unixepoch('2026-12-07 08:02:15'), 'MONDAY',  '2026-12-07', 'IN'),
                                                                  ('52723910K', 'Angel', unixepoch('2026-12-07 16:05:00'), 'MONDAY',  '2026-12-07', 'OUT'),
                                                                  ('52723910K', 'Angel', unixepoch('2026-12-08 08:14:40'), 'TUESDAY', '2026-12-08', 'IN'),
                                                                  ('52723910K', 'Angel', unixepoch('2026-12-08 16:10:20'), 'TUESDAY', '2026-12-08', 'OUT');
