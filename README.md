# IS2 - Control de presencia

## Objetivo de la entrega
El objetivo de la entrega es desarrolla un sistema de control de presencia formado por un backend y al menos tres aplicaciones o módulos frontend claramente diferenciados: registro de asistencia, consulta de presencia e incidencias, y definición de horarios.

## Anotaciones
Se añade a modo de simulación la ruta /admin para la creación y asignación de horarios y usuaios.

## Cómo compilar y ejecutar
Crea la base de datos desde la ruta *backend/data*
`sqlite3 cp.db < schema.sql`

Desde la raíz del proyecto compila el backend `mvn package -f pom.xml` <br> 
Desde la raíz del proyecto compila y ejecuta el docker `docker compose up --build -d`

## Dependencias y versión de JDK
JDK version 27

io.javalin 7.3.0
org.slf4j 2.0.20
com.google.code.gson 2.15.0
org.xerial 3.54.1.0
com.fasterxml.jackson.core 2.23.0

## Estructura de la entrega
```
.
├── backend
│   ├── data
│   │   ├── cp.db
│   │   └── schema.sql
│   └── Dockerfile
├── docker-compose.yaml
├── frontend
│   ├── control-presencia-frontend
│   │   ├── eslint.config.mjs
│   │   ├── jsconfig.json
│   │   ├── next.config.mjs
│   │   ├── package.json
│   │   ├── package-lock.json
│   │   ├── postcss.config.mjs
│   │   ├── public
│   │   ├── README.md
│   │   └── src
│   │       └── app
│   │           ├── admin
│   │           │   └── page.js
│   │           ├── favicon.ico
│   │           ├── globals.css
│   │           ├── layout.js
│   │           ├── page.js
│   │           ├── record
│   │           │   └── page.js
│   │           ├── schedule
│   │           │   └── page.js
│   │           └── user
│   │               └── page.js
│   └── Dockerfile
├── java
│   ├── Main.java
│   └── software
│       └── ulpgc
│           ├── infrastructure
│           │   └── in
│           │       └── web
│           │           └── JavalinServerAdapter.java
│           ├── schedule
│           │   ├── application
│           │   │   └── CreateScheduleUseCase.java
│           │   ├── domain
│           │   │   ├── Schedule.java
│           │   │   ├── ScheduleRepository.java
│           │   │   └── TimeRange.java
│           │   └── infrastructure
│           │       ├── in
│           │       │   └── web
│           │       │       └── ScheduleController.java
│           │       └── out
│           │           ├── persistence
│           │           │   └── SqliteScheduleRepository.java
│           │           └── serialization
│           │               └── ScheduleJsonCodec.java
│           ├── shared
│           │   ├── domain
│           │   │   └── ClockPort.java
│           │   └── infrastructure
│           │       └── time
│           │           └── SystemClockAdapter.java
│           ├── turn
│           │   ├── application
│           │   │   ├── GetTurnRecordUseCase.java
│           │   │   └── RegisterTurnUseCase.java
│           │   ├── domain
│           │   │   ├── Turn.java
│           │   │   └── TurnRepository.java
│           │   └── infrastructure
│           │       ├── in
│           │       │   └── web
│           │       │       └── TurnController.java
│           │       └── out
│           │           └── persistence
│           │               └── SqliteTurnRepository.java
│           └── user
│               ├── application
│               │   ├── CreateUserUseCase.java
│               │   ├── GetUserScheduleUseCase.java
│               │   └── GetUserUseCase.java
│               ├── domain
│               │   ├── User.java
│               │   └── UserRepository.java
│               └── infrastructure
│                   ├── in
│                   │   └── web
│                   │       └── UserController.java
│                   └── out
│                       └── persistence
│                           └── SqliteUserRepository.java
├── nginx.conf
└── resources
```

## Arquitectura de sistemas
- Java backend con Javalin como servidor http
- NextJS React como frontend
- SQLite como BBDD 

## Arquitectura hexagonal del backend
Se cumple una arquitectura hexagonal para el backend basado en puertos y modelos

## Cómo ejecutar backend y frontend
El frontend puede ser ejecutado de manera independiente desde src/frontend/chess-frontend ejecutando `npm run start` previamente compilando con `npm run build`<br>
El backend puede ser ejecutado desde src/backend con `java -jar {app_name}.jar` habiendo previamente compilado con las instrucciones anteriormente mencionadas<br>

## Modelo de datos
```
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
```

## Tipos de horarios soportados
La aplicación soporta horarios partidos y de corrida

## Funcionamiento
https://github.com/user-attachments/assets/12e48dce-df01-4762-af15-9e01d8a72513
