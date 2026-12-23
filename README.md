# Clientes API — Java 11 + Spring Boot 2.7

Projeto de **estudo/portfólio** criado para Vitória Santos praticar uma stack comum em sistemas legados: **Java 11, Spring Boot 2.7, Spring Data JPA e Maven**. Não é sistema de produção, não tem autenticação e usa banco H2 em memória.

A ideia é simples e defensável em entrevista: uma API REST de clientes com CRUD completo, validação, email único, erros consistentes e testes automatizados. Ela complementa o projeto `estoque-api-spring` dela, que usa Java 17/Spring Boot 3/PostgreSQL via Docker Compose.

## Stack

- Java 11
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA / Hibernate 5.6
- Bean Validation com `javax.validation.*`
- JPA com `javax.persistence.*`
- H2 em memória
- Maven
- JUnit 5, Mockito e MockMvc

> Atenção ao pacote: Spring Boot 2 usa **`javax.*`**. Spring Boot 3 usa **`jakarta.*`**. Essa é uma das diferenças que mais aparece em manutenção de legado.

## Como rodar

Pré-requisitos: JDK 11 e Maven 3.8+.

### Linux/macOS

```bash
java -version
mvn -version
mvn test
mvn spring-boot:run
```

### Windows (PowerShell ou Prompt de Comando)

```powershell
java -version
mvn -version
mvn test
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

Console do H2, só para estudo local: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:clientesdb`
- Usuário: `sa`
- Senha: vazia

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/clientes` | Lista clientes | 200 |
| GET | `/api/clientes/{id}` | Busca cliente por id | 200 |
| POST | `/api/clientes` | Cria cliente | 201 + `Location` |
| PUT | `/api/clientes/{id}` | Atualiza cliente | 200 |
| DELETE | `/api/clientes/{id}` | Exclui cliente | 204 |

Exemplo de criação:

```bash
curl -i -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","email":"maria@exemplo.com","telefone":"82999990000"}'
```

No Windows PowerShell, se o `curl` se comportar como alias antigo, use `curl.exe` no lugar de `curl`.

Resposta:

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "email": "maria@exemplo.com",
  "telefone": "82999990000",
  "ativo": true
}
```

Erros seguem o mesmo formato:

```json
{
  "timestamp": "2026-12-23T14:30:00",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Cliente não encontrado: 999",
  "caminho": "/api/clientes/999",
  "detalhes": []
}
```

Status usados: `400` validação/JSON inválido, `404` não encontrado, `409` email duplicado.

## Estrutura

```text
src/main/java/br/com/vitoriasantos/clientesapi/
├── ClientesApiApplication.java
├── controller/   # HTTP: rotas, status, Location
├── service/      # regra de negócio e transação
├── repository/   # Spring Data JPA
├── model/        # entidade Cliente
├── dto/          # entrada validada e saída da API
└── exception/    # exceções próprias e handler global
```

## Decisões técnicas

- **DTO separado da entidade:** a API não expõe diretamente a entidade JPA; entrada tem validação e saída é controlada.
- **Service transacional:** criar/atualizar/excluir usam `@Transactional`; leitura usa `readOnly = true`.
- **Email normalizado:** email é salvo em minúsculas e sem espaços nas pontas; duplicidade retorna `409`.
- **Erro consistente:** `@RestControllerAdvice` centraliza 400/404/409 no mesmo JSON.
- **H2 em memória:** facilita rodar e testar sem instalar banco. Em produção, o passo natural seria PostgreSQL/MySQL, migrations com Flyway/Liquibase e `ddl-auto=validate`.
- **Sem Lombok:** getters/setters explícitos para ela enxergar o Java “puro” e não depender de geração de código ao explicar.

## Testes

```bash
mvn test
```

Os testes cobrem criação com 201/Location, listagem/busca, atualização, exclusão, 404, validação 400, email duplicado 409, JSON malformado e regra de normalização/duplicidade no service com Mockito.

## Java 8 vs 11 vs 17 — resumo para entrevista

| Tema | Java 8 | Java 11 | Java 17 |
|---|---|---|---|
| Lambdas/Streams | Chegaram no 8; base de muito legado | Continuam, com melhorias pontuais | Continuam |
| `var` | Não tem | Inferência de tipo local: `var cliente = ...` | Continua |
| Coleções imutáveis | `Collections.unmodifiableList(...)` | `List.of`, `Set.of`, `Map.of` | Continua |
| HTTP client | `HttpURLConnection` ou biblioteca externa | `java.net.http.HttpClient` nativo | Continua |
| Módulos | Não tem JPMS | JPMS já existe desde o 9; APIs internas mais encapsuladas | Encapsulamento ainda mais forte |
| Records | Não tem | Não tem | `record ClienteDTO(String nome, String email) {}` |
| Sealed classes | Não tem | Não tem | Classes seladas para hierarquias fechadas |
| Text blocks | Não tem | Não tem | `""" ... """` para strings multilinha |

Frase honesta para entrevista: “Minha experiência principal é Python/JavaScript e Java em projetos com Spring. Estudei a diferença entre Java 8, 11 e 17 porque muito sistema financeiro ainda roda legado; neste projeto usei Java 11 com Spring Boot 2.7 e `javax.*`, e no meu projeto de estoque usei Java 17 com Spring Boot 3.”

## Spring Boot 2 vs 3 — resumo

| Tema | Spring Boot 2.7 | Spring Boot 3.x |
|---|---|---|
| Java mínimo | Java 8+; este projeto fixa Java 11 | Java 17+ |
| Pacotes | `javax.persistence`, `javax.validation`, `javax.servlet` | `jakarta.persistence`, `jakarta.validation`, `jakarta.servlet` |
| Spring Framework | 5.3 | 6.x |
| Hibernate | 5.6 | 6.x |
| Migração | Base comum em legado | Exige Java 17, troca de pacotes e revisão de dependências |

## Limitações honestas

- Projeto de estudo/portfólio, não produção.
- Sem autenticação/autorização.
- H2 em memória: dados somem ao reiniciar.
- Sem paginação, filtros, migrations, Docker ou deploy.
- Não prova “anos de experiência” com Java 8/11; prova estudo dirigido e capacidade de explicar código, testes e diferenças de versão.
