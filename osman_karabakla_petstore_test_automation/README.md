# Petstore API Test Automation

API test automation for [Swagger Petstore](https://petstore.swagger.io) (v2). Covers Pet, Store, and User endpoints with positive/negative and security tests.

## Stack

- **Java 17**, **Maven**
- **Rest-Assured** (HTTP), **TestNG** (tests), **AssertJ** (assertions), **Allure** (reporting)

## Run tests

```bash
mvn clean test
```

If `mvn` is not in your PATH, use the Maven Wrapper from the project root (no global Maven needed):

```bash
.\mvnw.cmd clean test
```

## Run tests

```bash
mvn clean test
```

If `mvn` is not in your PATH, use the Maven Wrapper from the project root (no global Maven needed):

```bash
.\mvnw.cmd clean test
```

## Allure report

Test sonuçları `allure-results` klasörüne yazılır. Raporu üretip tarayıcıda açmak için:

1. Önce testleri çalıştırın (yukarıdaki `mvn clean test` veya `.\mvnw.cmd clean test`).
2. Ardından raporu açın:

```bash
mvn allure:serve
```

Maven Wrapper kullanıyorsanız:

```bash
.\mvnw.cmd allure:serve
```

Bu komut Allure raporunu oluşturur ve varsayılan tarayıcıda açar. Kapatınca sunucu durur.

**Not:** "No plugin found for prefix 'allure'" hatası alırsanız, `~/.m2/settings.xml` içinde `io.qameta.allure` plugin grubunun tanımlı olduğundan emin olun veya tam koordinatla çalıştırın:

```bash
mvn io.qameta.allure:allure-maven:serve
```

Surefire raporları (metin/XML) için: `target/surefire-reports`.

`src/test/resources/config.properties`:

- `base.url` — API base URL (default: `https://petstore.swagger.io/v2`)
- `api.timeout` — timeout in ms (default: 30000)

## Structure

| Path | Purpose |
|------|--------|
| `src/main/java/.../config` | API config loader |
| `src/main/java/.../model` | DTOs (Pet, Order, User, etc.) |
| `src/main/java/.../client` | Rest-Assured client & request spec |
| `src/main/java/.../util` | JSON helpers |
| `src/test/java/.../base` | Base test (client init, Allure) |
| `src/test/java/.../tests` | PetApiTest, StoreApiTest, UserApiTest, SecurityAndEdgeCaseTest |

Suite: `testng.xml` (Pet → Store → User → Security).

## Test scope

- **Pet:** CRUD, findByStatus, findByTags, uploadImage; invalid id/status, non-numeric path.
- **Store:** inventory, place/get/delete order; invalid order, invalid id.
- **User:** create, get, update, delete, login, logout, createWithList/Array; not-found and invalid credentials.
- **Security/edge:** SQL injection, XSS, path traversal, empty/malformed body, boundary values.
