# SenaFridge

API REST para gerenciamento de alimentos construída com **Java 21**, **Spring Boot**, **Domínio Rico (Value Objects)**, **Spring Data JPA**, banco em memória **H2** e tratamento padronizado de erros via **RFC 9457 (`ProblemDetail`)**.

O projeto foi desenhado com foco em boas práticas reais de engenharia de software: encapsulamento forte, separação clara de responsabilidades, uso idiomático de recursos do Java 21 e configuração consciente de JPA/Hibernate.

---

## Tecnologias

- **Java 21** (`record`, *pattern matching*, coleções imutáveis)
- **Spring Boot 4.2** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-h2console`)
- **Hibernate / Jakarta Persistence (JPA)**
- **H2 Database** (em memória + H2 Console)
- **Maven** (Maven Wrapper incluso)

---

## Arquitetura e Estrutura de Pacotes

A aplicação segue separação em camadas com direção estrita de dependências (`web` → `service` → `domain` / `repository`). O domínio e a camada de serviço não possuem nenhum acoplamento com a camada HTTP.

```text
com.pablosena.senafridge
├── domain
│   ├── exception      # Exceções de domínio (DomainValidationException, FoodNotFoundException)
│   ├── model          # Entidade rica (Food)
│   └── vo             # Value Objects imutáveis com Java 21 record (FoodName, Quantity, ExpirationDate)
├── repository         # Persistência com Spring Data JPA (FoodRepository)
├── service            # Casos de uso e controle transacional (FoodService)
└── web
    ├── controller     # Endpoints REST (FoodController)
    ├── dto            # Contratos de entrada/saída com record (CreateFoodRequest, FoodResponse)
    └── exception      # Handler global com ProblemDetail (GlobalExceptionHandler)
```

---

## Decisões Técnicas e Boas Práticas Aplicadas

- **Modelagem de Domínio Rica (sem entidade anêmica):** `Food` não expõe setters públicos nem construtor padrão público (apenas `protected` para o JPA). A criação passa pelo *factory method* `Food.create(...)` e mutações futuras são expressas por comportamentos de negócio (`rename`, `addQuantity`, `consume`, `isExpired`, `isExpiringWithinDays`).
- **Value Objects com `record` + `@Embeddable`:** `FoodName`, `Quantity` e `ExpirationDate` validam e normalizam seus dados logo no construtor compacto (*Make Illegal States Unrepresentable*) e são mapeados diretamente como colunas da tabela `foods`.
- **Regra temporal segura para leitura histórica:** `ExpirationDate` permite reconstrução de registros vencidos já persistidos no banco, enquanto a regra que impede cadastrar um alimento já vencido é aplicada exclusivamente na criação em `Food.create(...)`.
- **Sem Lombok:** código explícito e previsível, usando `record`s do Java 21 para VOs/DTOs e implementação consciente de `equals`/`hashCode` compatível com o ciclo de vida e proxies do Hibernate.
- **JPA e Transações conscientes:**
  - `spring.jpa.open-in-view: false` (desativa o anti-pattern OSIV).
  - `@Transactional(readOnly = true)` como padrão no `FoodService` (desabilita *Dirty Checking* em leituras), sobrescrito com `@Transactional` apenas nas operações de escrita.
  - Exclusão verificando existência prévia (`findById` + `delete`), retornando `404 Not Found` quando o recurso não existe.
- **Contratos REST e Erros RFC 9457:** isolamento completo da entidade JPA por DTOs (evitando *Mass Assignment*), status codes semânticos (`201 Created` + header `Location`, `200 OK`, `204 No Content`) e respostas de erro padronizadas com `ProblemDetail` (`422`, `404`, `400`, `500` sem vazamento de erros internos).

---

## Como Executar

### Pré-requisitos
- **JDK 21** instalado

### Rodando a aplicação

No Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```

No Linux / macOS:
```bash
./mvnw spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

---

## Console do H2

Com a aplicação em execução, acesse:

- **URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:senafridge`
- **User Name:** `sa`
- **Password:** *(em branco)*

---

## Endpoints da API

Base URL: `/api/v1/foods`

### 1. Cadastrar alimento

`POST /api/v1/foods`

**Requisição:**
```json
{
  "name": "Leite Integral",
  "quantity": 2,
  "expirationDate": "2026-12-25"
}
```

**Resposta (`201 Created`):**
- Header `Location`: `http://localhost:8080/api/v1/foods/1`
```json
{
  "id": 1,
  "name": "Leite Integral",
  "quantity": 2,
  "expirationDate": "2026-12-25",
  "expired": false
}
```

**Regras de validação:**
- `name`: obrigatório, normalizado com `strip()`, entre 2 e 100 caracteres.
- `quantity`: obrigatório, inteiro maior que zero.
- `expirationDate`: obrigatório, formato ISO `AAAA-MM-DD`, não pode estar vencido no momento do cadastro.

---

### 2. Listar alimentos (ordenados por data de validade)

`GET /api/v1/foods`

**Resposta (`200 OK`):**
```json
[
  {
    "id": 2,
    "name": "Iogurte Natural",
    "quantity": 4,
    "expirationDate": "2026-12-15",
    "expired": false
  },
  {
    "id": 1,
    "name": "Leite Integral",
    "quantity": 2,
    "expirationDate": "2026-12-25",
    "expired": false
  }
]
```

---

### 3. Deletar alimento

`DELETE /api/v1/foods/{id}`

**Resposta:**
- `204 No Content` (sem corpo) em caso de sucesso.
- `404 Not Found` se o ID informado não existir.

---

## Tratamento de Erros (`ProblemDetail` — RFC 9457)

| Cenário | HTTP Status |
| :--- | :---: |
| Violação de regra de domínio (VOs ou cadastro de alimento vencido) | `422 Unprocessable Content` |
| Alimento não encontrado | `404 Not Found` |
| JSON malformado, data fora do padrão ou parâmetro de URL inválido | `400 Bad Request` |
| Erro interno inesperado | `500 Internal Server Error` |

**Exemplo de erro de domínio (`422 Unprocessable Content`):**
```json
{
  "type": "about:blank",
  "title": "Violação de regra de domínio",
  "status": 422,
  "detail": "Não é permitido cadastrar um alimento já vencido.",
  "instance": "/api/v1/foods",
  "timestamp": "2026-12-12T18:30:00Z"
}
```

---

## Próximos Passos (Evoluções Planejadas)

- Expor endpoints para os comportamentos já modelados na entidade (`GET /{id}`, consumo, reposição e renomeação).
- Testes unitários de domínio e testes de integração com `MockMvc`.
- Migração de banco com Flyway + PostgreSQL e documentação OpenAPI/Swagger.
