<div align="center">

# GeoPoint API

**API RESTful de geolocalização para gestão e validação de pontos geográficos**

[![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-JdbcTemplate-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Tests](https://img.shields.io/badge/JUnit_5_%26_Mockito-23_Passing-2ea44f?style=for-the-badge&logo=junit5&logoColor=white)](#testes-automatizados)
[![Deploy](https://img.shields.io/badge/Render-Live_API-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://geopoint-api-lvlo.onrender.com/api/points)

[Sobre o Projeto](#-sobre-o-projeto) •
[Arquitetura](#-arquitetura) •
[Regras de Negócio](#-regras-de-negócio-e-validações) •
[Endpoints](#-documentação-da-api) •
[Testes](#-testes-automatizados)

</div>

---

## Sobre o Projeto

A **GeoPoint API** é um serviço Back-End desenvolvido em **Java** e **Spring Boot** como projeto acadêmico da disciplina de **Desenvolvimento Back-End** (Universidade ATITUS).

Ela compõe o núcleo de persistência e validação geográfica da iniciativa **GeoAtlas**, um aplicativo voltado à geolocalização de propriedades rurais no interior para apoiar equipes de **saúde** e **segurança pública** em atendimentos e ocorrências em locais sem endereçamento convencional.

### Destaques Técnicos

- Arquitetura em camadas desacoplada com injeção de dependências via construtor (`Factory`).
- Persistência relacional em **PostgreSQL** utilizando **Spring JDBC (`JdbcTemplate`)** com SQL parametrizado e `RowMapper`.
- Inicialização automática do esquema relacional via `schema.sql`.
- Validação rigorosa de domínio (coordenadas geográficas, obrigatoriedade, sanitização e unicidade de nomes).
- Tratamento centralizado de exceções HTTP com `@ExceptionHandler`.
- Containerização pronta para nuvem com **Dockerfile multi-stage** e deploy ativo no **Render**.

---

## Stack Tecnológica

| Camada / Área | Tecnologia |
| :--- | :--- |
| **Linguagem** | Java 25 |
| **Framework** | Spring Boot 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-jdbc`) |
| **Banco de Dados** | PostgreSQL |
| **Build** | Apache Maven (`mvnw`) |
| **Testes** | JUnit 5 & Mockito (`spring-boot-starter-webmvc-test`) |
| **Infraestrutura** | Docker (Multi-stage Alpine) & Render |

---

## Arquitetura

O fluxo de cada requisição segue o padrão em camadas, isolando responsabilidades de transporte HTTP, regras de domínio e acesso a dados:

```mermaid
flowchart LR
    Client(["Cliente HTTP / Front-End"]) --> Controller["PointController<br/>(/api/points)"]
    Controller --> Service["PointService<br/>(Validações e Regras)"]
    Service --> Repository["PointRepository<br/>(JdbcTemplate + RowMapper)"]
    Repository --> DB[("PostgreSQL<br/>Tabela: points")]
```

### Estrutura de Diretórios

```text
src/main/java/br/edu/atitus/geopointapi/
├── configs/
│   └── Factory.java              # Configuração de beans e injeção de dependências
├── controllers/
│   ├── PointController.java      # Endpoints REST (/api/points) e tratamento de exceções
│   └── GeoPointController.java   # Endpoint auxiliar de verificação (/helloworld)
├── dtos/
│   └── PointRequest.java         # Record imutável para payloads de entrada
├── entities/
│   └── PointEntity.java          # Modelo de domínio persistido (UUID, coordenadas e metadados)
├── repositories/
│   └── PointRepository.java      # Consultas SQL parametrizadas via JdbcTemplate
└── services/
    └── PointService.java         # Regras de negócio, sanitização e validações
```

### Modelo de Dados (`schema.sql`)

```sql
CREATE TABLE IF NOT EXISTS points (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    latitude NUMERIC(10, 7) NOT NULL,
    longitude NUMERIC(10, 7) NOT NULL
);
```

---

## Regras de Negócio e Validações

Todas as regras são aplicadas na camada `PointService` antes de qualquer operação de escrita:

- **Obrigatoriedade:** `name`, `latitude` e `longitude` são obrigatórios; `name` não pode conter apenas espaços em branco.
- **Limites Geográficos:**
  - `latitude` deve estar no intervalo `[-90, 90]`.
  - `longitude` deve estar no intervalo `[-180, 180]`.
- **Sanitização:** campos `String` (`name` e `description`) passam por `trim()` automático.
- **Unicidade de Nome:** impede o cadastro de pontos com nomes duplicados (comparação case-insensitive via `LOWER(TRIM(name))`). Em atualizações (`PUT`), verifica colisão apenas com outros registros, permitindo que o ponto mantenha o próprio nome.
- **Consistência:** valida a existência prévia do `UUID` antes de atualizar ou excluir um registro.

### Mapeamento de Respostas HTTP

| Status | Significado | Cenário |
| :--- | :--- | :--- |
| `201 Created` | Criado | Ponto geográfico cadastrado com sucesso |
| `200 OK` | Sucesso | Listagem, consulta por ID ou atualização concluída |
| `204 No Content` | Sem conteúdo | Ponto excluído com sucesso |
| `400 Bad Request` | Requisição inválida | Dados ausentes, coordenadas fora da faixa ou nome duplicado |
| `404 Not Found` | Não encontrado | `UUID` inexistente na base de dados |
| `500 Internal Server Error` | Erro interno | Falha inesperada no servidor |

---

## Documentação da API

**URL de Deploy (Render):** `https://geopoint-api-lvlo.onrender.com`

> [!NOTE]
> **Sobre a disponibilidade em nuvem:** Esta API foi publicada utilizando o plano gratuito do **Render** (cujo banco de dados PostgreSQL gratuito possui validade temporária de 30 dias para fins acadêmicos). Caso o ambiente em nuvem já tenha expirado no momento da sua visita, o código-fonte completo, os testes automatizados e os exemplos de requisição/resposta abaixo demonstram integralmente o funcionamento da aplicação.

| Método | Endpoint | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/points` | Cadastra um novo ponto geográfico | `201 Created` |
| `GET` | `/api/points` | Lista todos os pontos ordenados por nome | `200 OK` |
| `GET` | `/api/points/{id}` | Consulta um ponto específico pelo UUID | `200 OK` |
| `PUT` | `/api/points/{id}` | Atualiza os dados de um ponto existente | `200 OK` |
| `DELETE` | `/api/points/{id}` | Remove um ponto pelo UUID | `204 No Content` |

<details>
<summary><strong>Ver exemplos de requisições (cURL) e respostas JSON</strong></summary>

#### `POST /api/points` — Cadastrar Ponto

```bash
curl --location 'https://geopoint-api-lvlo.onrender.com/api/points' \
--header 'Content-Type: application/json' \
--data-raw '{
  "name": "Praça Central",
  "description": "Ponto de referência principal",
  "latitude": -28.2625000,
  "longitude": -52.4083000
}'
```

**Resposta (`201 Created`):**

```json
{
  "id": "d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92",
  "name": "Praça Central",
  "description": "Ponto de referência principal",
  "latitude": -28.2625000,
  "longitude": -52.4083000
}
```

#### `GET /api/points` — Listar Todos

```bash
curl --location 'https://geopoint-api-lvlo.onrender.com/api/points'
```

**Resposta (`200 OK`):**

```json
[
  {
    "id": "d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92",
    "name": "Praça Central",
    "description": "Ponto de referência principal",
    "latitude": -28.2625000,
    "longitude": -52.4083000
  }
]
```

#### `GET /api/points/{id}` — Buscar por UUID

```bash
curl --location 'https://geopoint-api-lvlo.onrender.com/api/points/d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92'
```

**Resposta quando não encontrado (`404 Not Found`):**

```text
Ponto não localizado com o ID: d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92
```

#### `PUT /api/points/{id}` — Atualizar Ponto

```bash
curl --location --request PUT 'https://geopoint-api-lvlo.onrender.com/api/points/d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92' \
--header 'Content-Type: application/json' \
--data-raw '{
  "name": "Praça Central Atualizada",
  "description": "Nova descrição do ponto",
  "latitude": -28.2625000,
  "longitude": -52.4083000
}'
```

#### `DELETE /api/points/{id}` — Excluir Ponto

```bash
curl --location --request DELETE 'https://geopoint-api-lvlo.onrender.com/api/points/d5f8e0a1-4321-4f9a-bb88-e24c7f0b5d92'
```

</details>

---

## Executando Localmente

Caso queira testar a aplicação em seu próprio ambiente, basta apontar as variáveis de ambiente para uma instância local do **PostgreSQL** (as tabelas são criadas automaticamente via `schema.sql`):

```bash
# Exemplo via Docker utilizando suas próprias credenciais locais
docker build -t geopoint-api .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://host.docker.internal:5432/<SEU_BANCO>" \
  -e SPRING_DATASOURCE_USERNAME="<SEU_USUARIO>" \
  -e SPRING_DATASOURCE_PASSWORD="<SUA_SENHA>" \
  geopoint-api
```

Ou diretamente com o Maven Wrapper (Java 25+):

```bash
./mvnw spring-boot:run
```

---

## Testes Automatizados

A suíte conta com **23 testes automatizados** cobrindo inicialização do contexto Spring, regras de negócio no `PointService` e contratos HTTP no `PointController`:

- `GeoPointApiApplicationTests` — 1 teste de contexto
- `PointServiceTest` — 14 testes unitários (validações, `trim()`, duplicidade, exceções e CRUD)
- `PointControllerTest` — 8 testes unitários (códigos HTTP e `@ExceptionHandler`)

```bash
./mvnw test
```

---

## Autor

Desenvolvido por **Antonio Carlos P Vancini**

[![GitHub](https://img.shields.io/badge/GitHub-AntonioCPortellaVancini-181717?style=for-the-badge&logo=github)](https://github.com/AntonioCPortellaVancini)
