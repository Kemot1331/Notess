# Notess

Aplikacja do notatek z logowaniem. Każdy użytkownik widzi tylko swoje notatki.

## Funkcje

- rejestracja i logowanie (JWT, hasła hashowane BCrypt)
- dodawanie, edycja, usuwanie notatek
- przypinanie notatek, kolory, wyszukiwanie po tytule i treści
- walidacja danych i spójne komunikaty błędów (`GlobalExceptionHandler`)
- izolacja danych: każda operacja na notatce jest sprawdzana po `userId` z tokenu

## Stack

**Backend:** Java 17, Spring Boot 4, Spring Security, Spring Data JPA, PostgreSQL, JJWT, Lombok
**Frontend:** React 19, Vite, Axios, react-toastify
**Infrastruktura:** Docker, Docker Compose

## Uruchomienie

### 1. Backend + baza (Docker)

```bash
cp .env.example .env     # uzupełnij hasło do bazy i SECRET_KEY (min. 32 znaki)
docker compose up --build
```

API działa pod `http://localhost:8080`.

### 2. Frontend

```bash
cd Notess
npm install
npm run dev
```

Aplikacja działa pod `http://localhost:5173`.

### Bez Dockera

Ustaw zmienne środowiskowe `DB_URL`, `DB_USER`, `DB_PASS`, `SECRET_KEY` (oraz opcjonalnie
`DDL_AUTO=update` przy pierwszym uruchomieniu), a potem:

```bash
./mvnw spring-boot:run
```

## API

| Metoda | Endpoint | Opis |
|--------|----------|------|
| POST | `/api/auth/register` | rejestracja |
| POST | `/api/auth/login` | logowanie, zwraca token JWT |
| GET | `/api/notes` | lista notatek użytkownika |
| GET | `/api/notes/{id}` | pojedyncza notatka |
| GET | `/api/notes/search?keyword=` | wyszukiwanie po tytule |
| POST | `/api/notes` | nowa notatka |
| PUT | `/api/notes/{id}` | edycja |
| DELETE | `/api/notes/{id}` | usunięcie |

Endpointy `/api/notes/**` wymagają nagłówka `Authorization: Bearer <token>`.

## Testy

```bash
./mvnw test
```

## Plany

- paginacja listy notatek
- tagi / kategorie
- deploy online

<!-- Dodaj tutaj zrzut ekranu: ![Notess](docs/screenshot.png) -->
