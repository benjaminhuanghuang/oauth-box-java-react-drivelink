# Deployment

## server

```yml
services:
  db:
    image: postgres:17
    environment:
      POSTGRES_DB: drivelink
      POSTGRES_USER: drivelink
      POSTGRES_PASSWORD: drivelink
    ports:
      - "5432:5432"
    volumes:
      - db-data:/var/lib/postgresql/data

volumes:
  db-data:
```
