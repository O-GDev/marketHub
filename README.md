# marketHub

Backend for a multi-vendor marketplace with a built-in wallet, written in Java and Spring Boot. Vendors list products, customers order and pay from a wallet balance, and admins manage the platform.

I built it from the [product requirements](docs/MarketHub_PRD.md) of my software engineering training at Semicolon Africa.

## What it does

- **Accounts:** registration, login with short-lived access tokens and refresh tokens, email verification and password reset. Roles for customers, vendors and admins.
- **Shop:** products, categories, cart and multi-item orders.
- **Wallet:** balance, paged transaction history, and wallet funding through Paystack.
- **Orders:** paying an order takes the stock and the money in one database transaction. Cancelling a paid order refunds the wallet and returns the stock.

## Decisions worth a look

- **Money is stored as whole kobo**, never as a decimal, so amounts can't pick up rounding errors.
- **Wallet, product and order rows are locked during payment** ([`WalletRepository`](src/main/java/africa/estore/markethub/repository/WalletRepository.java)), so two requests at once can't spend the same balance or sell the same item twice.
- **Paystack messages are checked by signature**, and a payment that is already completed is not credited again ([`PayStackWebhookService`](src/main/java/africa/estore/markethub/service/PayStackWebhookService.java)).

## Run it

```bash
docker compose up --build
```

The API starts at http://localhost:8080, with interactive documentation at http://localhost:8080/swagger-ui.html.

## Test it

```bash
./gradlew test
```

Needs Java 24. The tests use an in-memory database, so nothing else has to be running.

## Known limits

- `POST /api/v1/wallet/fund` is a simulated top-up required by the course brief: it credits the wallet without a payment. A real deployment would remove it and use only the Paystack route.

## Built with

Java 24, Spring Boot 4, Spring Security, Spring Data JPA, PostgreSQL, Docker, JUnit, Mockito.

Commit rules are in [CONTRIBUTING.md](CONTRIBUTING.md).
