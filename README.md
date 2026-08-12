[]~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~# 📚 Library Management API

Sistema de gestão de biblioteca desenvolvido com **Spring Boot** e **PostgreSQL**, com CRUD completo de livros, usuários e empréstimos, além de regras de negócio para controle de disponibilidade de exemplares.

Projeto de portfólio, desenvolvido com foco em boas práticas de arquitetura backend: separação em camadas, tratamento de exceções centralizado, DTOs e validação de dados.

---

## 🚀 Tecnologias utilizadas

- **Java 25**
- **Spring Boot 4.1**
  - Spring Web
  - Spring Data JPA
  - Bean Validation
  - Spring Boot DevTools
- **PostgreSQL**
- **Maven**
- **Lombok**

---

## ✨ Funcionalidades

- CRUD completo de **Livros**, **Usuários** e **Empréstimos**
- Realização de empréstimos com validação de disponibilidade de exemplares
- Devolução de empréstimos, com atualização automática da quantidade disponível
- Consulta de empréstimos por status (`EMPRESTADO`, `DEVOLVIDO`, `ATRASADO`)
- Validação de dados de entrada (Bean Validation)
- Tratamento de erros centralizado, com respostas padronizadas em JSON

---

## 🗂️ Estrutura do projeto

```
src/main/java/io/github/jotagevm/librarymanagement/
├── controller/     # Endpoints REST
├── service/        # Regras de negócio
├── repository/      # Acesso a dados (Spring Data JPA)
├── model/          # Entidades JPA
├── dto/            # Objetos de entrada e saída da API
└── exception/      # Exceções customizadas e tratamento global de erros
```

---

## ⚙️ Como rodar o projeto localmente

### Pré-requisitos

- JDK 17 ou superior
- PostgreSQL instalado e rodando
- Maven (ou use o Maven Wrapper incluído no projeto, `./mvnw`)

### 1. Clone o repositório

```bash
git clone https://github.com/JotaGeVM/library-management.git
cd library-management
```

### 2. Crie o banco de dados

No PostgreSQL (via pgAdmin ou terminal), crie um banco chamado `library_management`:

```sql
CREATE DATABASE library_management;
```

### 3. Configure as variáveis de ambiente

O projeto lê as credenciais do banco através de variáveis de ambiente, definidas em `src/main/resources/application.properties`:

```properties
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Configure `DB_USERNAME` e `DB_PASSWORD` no seu ambiente antes de rodar a aplicação (por exemplo, na configuração de execução da sua IDE, ou exportando as variáveis no terminal).

### 4. Rode a aplicação

```bash
./mvnw spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

---

## 📌 Endpoints da API

### Livros

| Método | Rota            | Descrição                  |
|--------|-----------------|-----------------------------|
| GET    | `/livros`       | Lista todos os livros       |
| GET    | `/livros/{id}`  | Busca um livro pelo ID      |
| POST   | `/livros`       | Cadastra um novo livro      |
| PUT    | `/livros/{id}`  | Atualiza um livro existente |
| DELETE | `/livros/{id}`  | Remove um livro             |
| POST   | `/livros/lote`   | Cadastra vários livros      |

### Usuários

| Método | Rota              | Descrição                    |
|--------|-------------------|--------------------------------|
| GET    | `/usuarios`       | Lista todos os usuários        |
| GET    | `/usuarios/{id}`  | Busca um usuário pelo ID       |
| POST   | `/usuarios`       | Cadastra um novo usuário       |
| PUT    | `/usuarios/{id}`  | Atualiza um usuário existente  |
| DELETE | `/usuarios/{id}`  | Remove um usuário              |

### Empréstimos

| Método | Rota                                          | Descrição                                             |
|--------|------------------------------------------------|---------------------------------------------------------|
| GET    | `/emprestimos`                                 | Lista todos os empréstimos                              |
| GET    | `/emprestimos/{id}`                            | Busca um empréstimo pelo ID                              |
| POST   | `/emprestimos/livro/{livroId}/usuario/{usuarioId}` | Realiza um novo empréstimo                           |
| PUT    | `/emprestimos/{id}/devolver`                   | Registra a devolução de um empréstimo                    |
| PUT    | `/emprestimos/{id}`                            | Atualiza as datas de um empréstimo                        |
| DELETE | `/emprestimos/{id}`                            | Remove um empréstimo                                     |

---

## 🛡️ Tratamento de erros

A API centraliza o tratamento de exceções através de um `GlobalExceptionHandler`, devolvendo respostas padronizadas nesse formato:

```json
{
    "status": 404,
    "mensagem": "Livro de ID 5 não encontrado",
    "timestamp": "2026-08-05T17:29:18.5822429"
}
```

Principais cenários tratados:

- **404** — livro, usuário ou empréstimo não encontrado
- **409** — livro indisponível para empréstimo, ou empréstimo já finalizado
- **400** — falha de validação nos dados de entrada

---

## 🧪 Testes

A API foi testada manualmente via **Postman**, cobrindo os fluxos principais: cadastro de livros/usuários, realização e devolução de empréstimos, e os cenários de erro (recurso não encontrado, livro indisponível, dados inválidos).

---

## ✅​ Melhorias Implementadas na v3

- Endpoint de criação de livros em lote (`POST /livros/lote`)
- Refatoração dos Services com métodos privados de conversão DTO ↔ entidade
- Uso de Stream API nas conversões de listas
- Tratamento de erro de JSON malformado (`HttpMessageNotReadableException`)
- Formato de erro de validação mais detalhado (campo → mensagem)
- Trata DataIntegrityViolationException para violações de unicidade (CPF, email, ISBN)

---

## 🔭 Próximos passos (v4)

- Migração para Spring Security - autenticação JWT, protegendo os endpoints
- Paginação e ordenação nos endpoints de listagem
- Testes automatizados com JUnit + Mockito e/ou testes de integração com @SpringBootTest
- MapStruct para substituir as conversões manuais por geração automática
- Flyway ou Liquibase para migrations versionadas do banco, em vez de ddl-auto=update
- Deploy - colocar a aplicação no ar, com o PostgreSQL também em nuvem
- Validação proativa de unicidade (CPF, email, ISBN) com exceções específicas (`CpfJaCadastradoException`, `EmailJaCadastradoException`, `IsbnJaCadastradoException`), em vez de depender do erro genérico do banco (`DataIntegrityViolationException`)

---

## 👤 Autor

Desenvolvido por **João Gustavo** ([@JotaGeVM](https://github.com/JotaGeVM)) como projeto de portfólio.
