# 📚 Library Management API — rede social de empréstimo de livros P2P

API que modela uma rede social de empréstimo de livros entre pessoas (e livrarias), construída com **Spring Boot** e **PostgreSQL**. Não é mais um catálogo de biblioteca única: cada livro cadastrado é um exemplar físico de um dono específico, que pode emprestar, repassar adiante numa corrente de posse, ou pedir de volta (recall) a qualquer momento.

Projeto de portfólio, desenvolvido com foco em boas práticas de arquitetura backend: separação em camadas, autenticação JWT, tratamento de exceções centralizado, DTOs, validação de dados e migrations versionadas.

---

## 🚀 Tecnologias utilizadas

- **Java 25**
- **Spring Boot 4.1**
  - Spring Web
  - Spring Data JPA
  - Spring Security (JWT)
  - Bean Validation
  - Flyway
- **PostgreSQL**
- **Maven**
- **Lombok**

---

## 🧠 O domínio

- **Usuário** — pessoa física ou livraria (`tipoConta`), sem diferença de regra de negócio entre os dois.
- **Livro** — um exemplar físico único de um dono original (`donoOriginal`), não "N cópias de um título". Tem um `contadorCirculacao` que sobe a cada empréstimo e some quando o dono faz um recall atendido.
- **Empréstimo** — um elo de uma corrente de posse: `detentorAnterior` → `detentorAtual`. A corrente completa de um livro é todo `Emprestimo` daquele livro, ordenado por data; o elo ativo é o único `ATIVO`.
- **SolicitacaoRepasse** — pedido do detentor atual pra repassar o livro adiante. Só quem emprestou pra ele (`detentorAnterior` do elo) pode aprovar ou rejeitar.
- **SolicitacaoRecall** — pedido do dono original pra reaver o livro. Tem prioridade sobre repasse: ao ser criado, cancela qualquer repasse pendente daquele livro. Quando atendido, fecha a corrente inteira numa transação e zera o contador de circulação.
- **Conexao** — rede social v1: toda vez que um livro circula entre duas pessoas, uma conexão é criada (ou já existia) entre elas, sem duplicar o par.
- **ItemDesejado** — lista de ISBNs que um usuário está procurando, não ligada a um exemplar específico.

---

## 🗂️ Estrutura do projeto

```
src/main/java/io/github/jotagevm/librarymanagement/
├── controller/     # Endpoints REST
├── service/        # Regras de negócio
├── repository/     # Acesso a dados (Spring Data JPA)
├── model/          # Entidades JPA
├── dto/            # Objetos de entrada e saída da API
└── exception/      # Exceções customizadas e tratamento global de erros
src/main/resources/db/migration/   # Migrations Flyway (schema versionado)
```

---

## ⚙️ Como rodar o projeto localmente

### Pré-requisitos

- JDK 25
- PostgreSQL instalado e rodando
- Maven (ou use o Maven Wrapper incluído no projeto, `./mvnw`)

### 1. Clone o repositório

```bash
git clone https://github.com/JotaGeVM/library-management.git
cd library-management
```

### 2. Crie o banco de dados

No PostgreSQL (via pgAdmin ou terminal), crie um banco chamado `library_management`. O schema é criado automaticamente pelas migrations do Flyway na primeira execução.

```sql
CREATE DATABASE library_management;
```

### 3. Configure as variáveis de ambiente

```properties
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
jwt.secret=${JWT_SECRET}
```

Configure `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` (chave de pelo menos 32 bytes) no seu ambiente antes de rodar a aplicação.

### 4. Rode a aplicação

```bash
./mvnw spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

---

## 📌 Endpoints da API

Todos os endpoints abaixo exigem `Authorization: Bearer <token>` (obtido em `/auth/login` ou `/auth/registrar`), exceto `/auth/**`.

### Livros

| Método | Rota            | Descrição                                        |
|--------|-----------------|---------------------------------------------------|
| GET    | `/livros`       | Lista todos os livros                              |
| GET    | `/livros/{id}`  | Busca um livro pelo ID                             |
| POST   | `/livros`       | Cadastra um exemplar; dono original = autenticado  |
| PUT    | `/livros/{id}`  | Atualiza um livro (só o dono original)             |
| DELETE | `/livros/{id}`  | Remove um livro (só o dono original)               |
| POST   | `/livros/lote`  | Cadastra vários exemplares de uma vez              |

### Empréstimos

| Método | Rota                                   | Descrição                                                        |
|--------|-----------------------------------------|--------------------------------------------------------------------|
| GET    | `/emprestimos`                          | Lista todos os empréstimos                                         |
| GET    | `/emprestimos/{id}`                     | Busca um empréstimo pelo ID                                        |
| GET    | `/emprestimos/livro/{livroId}/corrente` | Corrente completa de posse de um livro, ordenada                  |
| POST   | `/emprestimos`                          | Cria o 1º elo da corrente (só o dono original do livro)            |

### Solicitações de repasse

| Método | Rota                                    | Descrição                                                 |
|--------|-------------------------------------------|--------------------------------------------------------------|
| POST   | `/solicitacoes-repasse`                   | Detentor atual pede pra repassar o livro adiante             |
| PUT    | `/solicitacoes-repasse/{id}/aprovar`      | Só quem emprestou pro solicitante pode aprovar                |
| PUT    | `/solicitacoes-repasse/{id}/rejeitar`     | Só quem emprestou pro solicitante pode rejeitar                |

### Solicitações de recall

| Método | Rota                                   | Descrição                                                          |
|--------|-------------------------------------------|------------------------------------------------------------------|
| POST   | `/solicitacoes-recall`                    | Dono original pede o livro de volta (cancela repasse pendente)   |
| PUT    | `/solicitacoes-recall/{id}/atender`       | Dono confirma que recebeu; fecha a corrente inteira, zera contador |
| PUT    | `/solicitacoes-recall/{id}/recusar`       | Dono cancela o próprio recall                                     |

### Itens desejados e conexões

| Método | Rota                         | Descrição                                   |
|--------|------------------------------|-----------------------------------------------|
| GET    | `/itens-desejados/meus`      | Lista os ISBNs que o usuário autenticado quer |
| POST   | `/itens-desejados`           | Adiciona um ISBN à lista de desejos           |
| DELETE | `/itens-desejados/{id}`      | Remove um item (só o próprio usuário)         |
| GET    | `/conexoes/usuario/{id}`     | Lista as conexões de um usuário               |

### Usuários / Auth

| Método | Rota              | Descrição                    |
|--------|-------------------|-------------------------------|
| POST   | `/auth/registrar` | Cria usuário e devolve token  |
| POST   | `/auth/login`      | Login e devolve token         |
| GET    | `/usuarios`       | Lista todos os usuários        |
| GET    | `/usuarios/{id}`  | Busca um usuário pelo ID       |

---

## 🛡️ Autorização e tratamento de erros

Toda rota de escrita valida o dono do recurso no service, não só a presença de um JWT válido: só o dono original edita/remove seu livro ou cria recall dele; só o detentor atual pede repasse; só quem emprestou o livro pro solicitante aprova ou rejeita esse repasse.

A API centraliza o tratamento de exceções através de um `GlobalExceptionHandler`, devolvendo respostas padronizadas nesse formato:

```json
{
    "status": 404,
    "mensagem": "Livro de ID 5 não encontrado",
    "timestamp": "2026-08-05T17:29:18.5822429"
}
```

Principais cenários tratados:

- **401** — sem token ou token inválido
- **403** — autenticado, mas não é o dono/autorizado pra essa operação
- **404** — livro, usuário, empréstimo ou solicitação não encontrada
- **409** — livro indisponível, solicitação já processada, recall vencido pendente bloqueando novo empréstimo
- **400** — falha de validação nos dados de entrada

---

## 🧪 Testes

- `JwtServiceTest` — geração/validação de token.
- `AuthControllerTest` — registro, login e proteção de endpoint sem token (401).
- `RedeP2pFluxoTest` — regras de negócio da rede P2P de ponta a ponta (MockMvc + H2): repasse só aprovado pelo elo anterior correto, recall cancela repasse pendente automaticamente, recall atendido fecha a corrente inteira e zera o contador, bloqueio por recall vencido, ciclo acidental permitido.

---

## 🔭 Próximos passos

- Paginação e ordenação nos endpoints de listagem
- MapStruct para substituir as conversões manuais por geração automática
- Busca de match entre `ItemDesejado` e livros `DISPONIVEL` por ISBN
- Deploy — colocar a aplicação no ar, com o PostgreSQL também em nuvem
- Validação proativa de unicidade (CPF, email, ISBN) com exceções específicas, em vez de depender do erro genérico do banco (`DataIntegrityViolationException`)

---

## 👤 Autor

Desenvolvido por **João Gustavo** ([@JotaGeVM](https://github.com/JotaGeVM)) como projeto de portfólio.
