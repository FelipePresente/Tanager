# Tanager — Documentação da API

**Stack:** Java 21 · Spring Boot 4 · Spring MVC · Spring Security · Spring Data JPA · MySQL 8

[Visão geral](../../README.md) · [Documentação do frontend](../../client/README.md)

---

## Sumário

1. [Visão de arquitetura](#visão-de-arquitetura)
2. [Estrutura do projeto](#estrutura-do-projeto)
3. [Modelo de domínio](#modelo-de-domínio)
4. [API REST](#api-rest)
5. [Autenticação e segurança](#autenticação-e-segurança)
6. [Rate limiting](#rate-limiting)
7. [Geocodificação reversa](#geocodificação-reversa)
8. [Upload e entrega de mídia](#upload-e-entrega-de-mídia)
9. [Tratamento de erros](#tratamento-de-erros)
10. [Banco de dados](#banco-de-dados)
11. [Configuração](#configuração)
12. [Rodando localmente](#rodando-localmente)
13. [Testes](#testes)

---

## Visão de arquitetura

A API é um monólito modular Spring Boot. Cada área funcional tem seu próprio pacote com controller, service, repository, entidade e DTOs. As dependências apontam para os serviços de domínio; controllers não acessam repositórios diretamente.

### Fluxo de uma requisição autenticada

1. O `RateLimitInterceptor` resolve o IP do cliente e consome o bucket correspondente.
2. O `SecurityFilter` lê o cookie `access_token` e valida o JWT.
3. O `UserPrincipal` é montado com `id`, e-mail, papel e status, e é colocado no `SecurityContextHolder`.
4. O Spring Security aplica as regras de rota e os `@PreAuthorize` dos controllers.
5. O controller delega ao service, que aplica validações de domínio e transações.
6. O `EventMapper` e os `from(...)` dos DTOs convertem entidades em respostas.
7. Erros esperados passam pelo `GlobalExceptionHandler` e saem como `ProblemDetail` JSON.

O backend usa desserialização JSON do Spring, validação Jakarta Bean Validation e transações por operação (`@Transactional` nos serviços).

---

## Estrutura do projeto

```text
server/tanager/
├── database/
│   └── init.sql               # Schema, índices, categorias, tags e dados de exemplo
├── src/main/java/tanager/
│   ├── TanagerApplication.java
│   ├── analytics/             # Resumo do promotor e métricas por evento
│   ├── attendance/            # Confirmações e cancelamentos de presença
│   ├── auth/                  # Cadastro, login, logout, JWT e bootstrap do admin
│   ├── bootstrap/             # Catálogos e dados de demonstração
│   ├── event/                 # Eventos, locais, categorias e acessibilidade
│   ├── geocoding/             # Nominatim e cache reverso
│   ├── interaction/           # Avaliações e visualizações
│   ├── media/                 # Upload e entrega de imagens
│   ├── moderation/            # Aprovação, recusa e histórico
│   ├── news/                  # Artigos editoriais
│   ├── newsletter/            # Inscrições e descadastro
│   ├── shared/
│   │   ├── config/            # SecurityConfig, CORS, rate limit, time e web
│   │   ├── error/             # ApiException e GlobalExceptionHandler
│   │   ├── security/          # JWT, cookie, UserPrincipal, roles e filtro
│   │   ├── storage/           # StorageService e implementação local
│   │   └── web/               # Paginação, respostas e utilitários
│   └── user/                  # Perfil, senha e gestão de contas
├── src/main/resources/
│   ├── application.properties
│   ├── application-local.properties
│   └── application-prod.properties
├── src/test/java/tanager/
├── Dockerfile
├── mvnw
└── pom.xml
```

---

## Modelo de domínio

| Entidade | Responsabilidade |
|----------|------------------|
| `Event` | Evento com título, descrição, categoria, local, início/fim, preço, capa, organizador, status, motivo de recusa e contadores. |
| `Venue` | Local com nome, endereço, bairro e latitude/longitude. |
| `Category` | Categoria de evento com `slug`, nome, cor e ordem. |
| `AccessibilityTag` | Recurso de acessibilidade com `slug`, rótulo, ícone e ordem. |
| `EventPartner` | Parceiro do evento com nome, categoria, distância e detalhe. |
| `Attendance` | Presença única de um usuário em um evento. |
| `EventRating` | Nota de 1 a 5 e comentário opcional de um usuário por evento. |
| `EventView` | Visualização com origem (`DIRECT`, `SEARCH`, `MAP`), visitante e dia. |
| `ModerationLog` | Registro de aprovação ou recusa, com moderador, motivo e instante. |
| `User` | Conta com papel (`CONSUMER`, `PROMOTER`, `ADMIN`), status (`ACTIVE`, `SUSPENDED`), data de nascimento e avatar. |
| `Article` | Notícia com `slug`, categoria, resumo, corpo, capa, tempo de leitura e status editorial. |
| `NewsletterSubscriber` | Inscrição com token de descadastro e estado ativo/inativo. |
| `MediaAsset` | Metadados do arquivo enviado, chave de storage, tipo, tamanho e dono. |

### Enums

- `EventStatus` — `DRAFT`, `PENDING`, `APPROVED`, `REJECTED`, `ARCHIVED`.
- `PriceType` — `FREE`, `PAID`, `DONATION`.
- `ViewSource` — `DIRECT`, `SEARCH`, `MAP`.
- `Role` — `CONSUMER`, `PROMOTER`, `ADMIN`.
- `UserStatus` — `ACTIVE`, `SUSPENDED`.

---

## API REST

Base: `http://localhost:8000/api/v1`.

### Público

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/auth/register` | Cria conta `CONSUMER` ou `PROMOTER` e emite o cookie de sessão. |
| `POST` | `/auth/login` | Autentica por e-mail e senha e emite o cookie. |
| `POST` | `/auth/logout` | Limpa o cookie de sessão. |
| `GET` | `/events` | Lista paginada de eventos aprovados e futuros, com filtros e ordenação. |
| `GET` | `/events/map` | Marcadores de eventos aprovados dentro dos filtros. |
| `GET` | `/events/neighborhoods` | Bairros distintos com eventos. |
| `GET` | `/events/{key}` | Detalhe por `slug` ou `UUID`. |
| `GET` | `/events/{key}/related` | Eventos relacionados da mesma categoria. |
| `GET` | `/events/{id}/ratings` | Resumo de avaliações do evento. |
| `POST` | `/events/{id}/ratings` | Cria ou atualiza a avaliação do usuário autenticado. |
| `DELETE` | `/events/{id}/ratings/mine` | Remove a avaliação do usuário autenticado. |
| `POST` | `/events/{id}/views` | Registra visualização com origem. |
| `GET` | `/categories` | Lista categorias com contagem de eventos. |
| `GET` | `/accessibility-tags` | Lista recursos de acessibilidade. |
| `GET` | `/articles` | Lista notícias publicadas, com paginação e filtro por categoria. |
| `GET` | `/articles/{slug}` | Detalhe de uma notícia publicada. |
| `POST` | `/newsletter` | Inscreve um e-mail na newsletter. |
| `GET` | `/newsletter/unsubscribe?token=...` | Descadastra pelo token. |
| `GET` | `/newsletter/total` | Total de inscritos ativos (somente `ADMIN`). |
| `GET` | `/geocoding/reverse?latitude=...&longitude=...` | Resolve endereço e bairro a partir de coordenadas. |
| `GET` | `/media/files/{key}` | Entrega um arquivo enviado (fora do prefixo `/api/v1`). |

### Perfil e presença

| Método | Rota | Autenticação | Descrição |
|--------|------|--------------|-----------|
| `GET` | `/me` | Sim | Retorna o usuário autenticado. |
| `PUT` | `/me` | Sim | Atualiza o nome do perfil. |
| `PUT` | `/me/password` | Sim | Troca a senha mediante senha atual. |
| `GET` | `/me/attendance` | Sim | IDs dos eventos confirmados. |
| `GET` | `/me/events` | Sim | Eventos confirmados, em resumo. |
| `GET` | `/me/ratings` | Sim | Avaliações feitas pelo usuário. |
| `POST` | `/events/{id}/attendance` | Sim | Confirma presença. |
| `DELETE` | `/events/{id}/attendance` | Sim | Cancela presença. |

Enviar uma avaliação exige nota de 1 a 5; `comment` é opcional. A confirmação de presença é idempotente por `(evento, usuário)`.

### Promotor

Requer `ROLE_PROMOTER` ou `ROLE_ADMIN`. Um promotor só altera os próprios eventos; um administrador pode operar sobre qualquer evento.

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/promoter/events` | Lista os eventos do promotor, com filtro de status. |
| `POST` | `/promoter/events` | Cria um evento como `PENDING`. |
| `GET` | `/promoter/events/{id}` | Detalhe de um evento do promotor. |
| `PUT` | `/promoter/events/{id}` | Atualiza e reenvida o evento para análise. |
| `DELETE` | `/promoter/events/{id}` | Remove o evento do promotor. |
| `GET` | `/promoter/summary` | Métricas agregadas do promotor. |
| `GET` | `/promoter/events/{id}/analytics` | Métricas detalhadas do evento. |

Payload de criação/edição (`SaveEventRequest`): `title`, `description`, `categorySlug`, `venue` (`name`, `address`, `neighborhood`, `latitude`, `longitude`), `startsAt`, `endsAt`, `priceType`, `priceCents`, `priceLabel`, `coverImageUrl`, `organizerName`, `accessibilityTagSlugs` e `partners` (`name`, `category`, `detail`, `distance`).

Datas e horas usam ISO-8601 em UTC. O frontend converte para `America/Sao_Paulo` na exibição. Ao editar um evento recusado, ele volta para a fila como `PENDING` e o motivo anterior permanece disponível para consulta.

### Administração

As rotas de eventos, contas, categorias e artigos exigem `ROLE_ADMIN`. O upload e a remoção de mídia exigem apenas autenticação, com remoção restrita ao dono ou a um `ADMIN`.

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/admin/events?status=PENDING` | Lista eventos por status para curadoria. |
| `POST` | `/admin/events/{id}/approve` | Aprova e publica o evento. |
| `POST` | `/admin/events/{id}/reject` | Recusa com `reason` obrigatório. |
| `GET` | `/admin/events/{id}/moderation` | Histórico de moderação do evento. |
| `GET` | `/admin/users` | Lista contas com filtros de papel e status. |
| `PATCH` | `/admin/users/{id}/status` | Ativa ou suspende uma conta. |
| `POST` | `/categories` | Cria categoria. |
| `PUT` | `/categories/{id}` | Atualiza categoria. |
| `DELETE` | `/categories/{id}` | Remove categoria. |
| `GET` | `/admin/articles` | Lista artigos por status editorial. |
| `GET` | `/admin/articles/{id}` | Detalhe administrativo do artigo. |
| `POST` | `/admin/articles` | Cria artigo. |
| `PUT` | `/admin/articles/{id}` | Atualiza artigo. |
| `DELETE` | `/admin/articles/{id}` | Remove artigo. |
| `POST` | `/media` | Envia imagem de capa (autenticado). |
| `DELETE` | `/media/{id}` | Remove imagem do próprio usuário ou qualquer uma, se `ADMIN`. |

O motivo de recusa precisa ter pelo menos 3 caracteres. A aprovação define `status = APPROVED` e `publishedAt`; a recusa define `status = REJECTED` e grava o motivo. Ambas registram `ModerationLog` com o moderador responsável.

---

## Autenticação e segurança

- **Senhas:** BCrypt com custo 12.
- **Token:** JWT HMAC256 assinado com `JWT_SECRET`, emissor configurável e expiração em minutos (padrão de 7 dias).
- **Transporte:** cookie `access_token`, `HttpOnly`, `Path=/`, `SameSite` e `Secure` configuráveis.
- **Sessão:** stateless; nenhuma sessão HTTP é criada.
- **CSRF:** desabilitado, coerente com autenticação por cookie SameSite e API stateless.
- **CORS:** origens exatas de `CORS_ORIGINS`, métodos `GET, POST, PUT, PATCH, DELETE, OPTIONS`, credenciais permitidas, expiração de 1 hora.
- **Autorização:** `@EnableMethodSecurity` com `@PreAuthorize("hasRole('ADMIN')")` e `@PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")`.
- **Bootstrap:** se não houver administrador, `AdminBootstrap` cria um com `ADMIN_EMAIL`, `ADMIN_PASSWORD` e `ADMIN_NAME`.
- **Validação:** Jakarta Bean Validation nos DTOs de entrada; erros por campo retornam `400`.

### Regras de acesso resumidas

| Área | Público | `CONSUMER` | `PROMOTER` | `ADMIN` |
|------|---------|------------|------------|---------|
| Agenda, mapa, notícias e catálogos | Sim | Sim | Sim | Sim |
| Presença, avaliações, perfil e newsletter | Não | Sim | Sim | Sim |
| Cadastro de eventos | Não | Não | Sim (próprios) | Sim (todos) |
| Curadoria, contas, categorias e artigos | Não | Não | Não | Sim |

Contas `SUSPENDED` não conseguem autenticar. A verificação de idade exige 18 anos ou mais para cadastro como promotor.

---

## Rate limiting

O `RateLimitInterceptor` aplica Bucket4j em todas as rotas, com buckets em Caffeine (`expireAfterAccess` de 10 minutos, máximo de 50.000 entradas). O IP é resolvido pelo Spring MVC com suporte a cabeçalhos de proxy (`ForwardedHeaderFilter`).

| Método | Padrão | Capacidade | Janela |
|--------|--------|------------|--------|
| Qualquer | `/**` (fallback) | 120 | 60 s |
| `GET` | `/api/v1/events/map` | 300 | 60 s |
| `GET` | `/api/v1/events/**` | 240 | 60 s |
| `GET` | `/api/v1/**` | 180 | 60 s |
| `POST` | `/api/v1/auth/login` | 10 | 60 s |
| `POST` | `/api/v1/auth/register` | 5 | 1 h |
| `POST` | `/api/v1/**` | 60 | 60 s |
| `PUT` | `/api/v1/**` | 60 | 60 s |
| `PATCH` / `DELETE` | `/api/v1/**` | 60 | 60 s |

Ao esgotar, a API retorna `429 Too Many Requests` com o cabeçalho `Retry-After`. As capacidades e janelas são configuráveis por `api.rate-limit.*`.

---

## Geocodificação reversa

`GET /api/v1/geocoding/reverse` recebe `latitude` e `longitude`, valida os limites geográficos e consulta o Nominatim (`https://nominatim.openstreetmap.org`).

- Cache em memória por coordenadas arredondadas a quatro casas decimais (`30` minutos por padrão, máximo de 2.000 entradas).
- Limite local de 1 consulta por segundo via Bucket4j, protegendo o serviço externo.
- `GEOCODING_USER_AGENT` identifica a aplicação; use um valor real em produção.
- A resposta é privada e armazenável por 10 minutos no navegador.
- Falhas do provedor externo viram `429` ou `502` com mensagem amigável.

O frontend usa esse endpoint ao clicar no mapa do formulário de evento para preencher endereço e bairro.

---

## Upload e entrega de mídia

- `POST /api/v1/media` recebe `multipart/form-data` no campo `file`.
- Tipos aceitos: `image/jpeg`, `image/png`, `image/webp` e `image/avif`.
- Tamanho máximo: **8 MB** por arquivo.
- O arquivo é gravado em `STORAGE_LOCATION` (padrão `./uploads`) com nome UUID e extensão validada.
- A URL pública usa `STORAGE_PUBLIC_URL`; se vazio, a API serve em `/media/files/{key}`.
- `GET /media/files/{key}` é público; `DELETE /api/v1/media/{id}` exige autenticação e permite ao dono ou a um `ADMIN`.
- O limite global de multipart também é configurável por `UPLOAD_MAX_SIZE` (padrão `10MB`).

Em produção, monte um volume persistente e aponte `STORAGE_LOCATION` para ele. Sem volume, os arquivos são perdidos em cada deploy.

---

## Tratamento de erros

Respostas de erro seguem `application/problem+json` (`ProblemDetail`), com `type`, `title`, `status` e `detail`. Erros de validação adicionam `errors`, uma lista de `{ field, message }`.

| Situação | Status |
|----------|--------|
| Corpo/parâmetro inválido | `400` |
| Credenciais inválidas ou sessão ausente | `401` |
| Perfil sem permissão | `403` |
| Recurso inexistente | `404` |
| Conflito de unicidade ou estado | `409` |
| Arquivo grande demais | `413` |
| Content-Type incorreto | `415` |
| Limite de requisições | `429` |
| Falha inesperada | `500` |

Exceções de domínio usam `ApiException` com fábricas `notFound`, `conflict`, `forbidden`, `unauthorized`, `badRequest` e `internal`.

---

## Banco de dados

O schema é criado por `database/init.sql`. O arquivo contém:

- criação do banco e das tabelas com chaves primárias UUID em `VARCHAR(36)`;
- índices e chaves estrangeiras;
- categorias e recursos de acessibilidade base;
- oito locais reais de Caraguatatuba;
- nove eventos de exemplo, sendo três já encerrados para as memórias;
- usuários de demonstração e dados de presença, avaliações e visualizações.

O JPA usa `ddl-auto=update` e `open-in-view=false`. O `init.sql` continua sendo a fonte da verdade para criação e carga inicial. Em produção, execute o script uma vez e mantenha o banco versionado fora do código.

`ReferenceDataBootstrap` garante categorias e tags no primeiro boot. `DemoDataBootstrap` pode popular eventos, notícias e usuários quando `DEMO_DATA_ENABLED=true`.

---

## Configuração

### Variáveis de ambiente

| Variável | Obrigatória em produção | Descrição |
|----------|--------------------------|-----------|
| `SPRING_PROFILES_ACTIVE` | Sim | Use `prod`; o Dockerfile já define. |
| `JWT_SECRET` | Sim | Segredo HMAC com pelo menos 32 caracteres. |
| `CORS_ORIGINS` | Sim | Origem exata do frontend, sem barra final. |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | Sim | Conexão MySQL. |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Recomendado | Criam o primeiro administrador se não houver nenhum. |
| `ADMIN_NAME` | Não | Nome do administrador inicial. Padrão: `Equipe Tanager`. |
| `STORAGE_LOCATION` | Não | Pasta de uploads. Padrão: `./uploads`. |
| `STORAGE_PUBLIC_URL` | Não | Base pública das imagens; se vazia, usa `/media/files/...`. |
| `COOKIE_SECURE`, `COOKIE_SAME_SITE` | Não | Em `prod`: `true` e `None`. |
| `GEOCODING_USER_AGENT` | Recomendado | Identificação enviada ao Nominatim. |
| `DEMO_DATA_ENABLED` | Não | `true` carrega dados de demonstração no boot. |
| `UPLOAD_MAX_SIZE` | Não | Limite de multipart. Padrão: `10MB`. |

Outras variáveis opcionais: `PORT` (padrão `8000`), `DB_POOL_SIZE`, `APP_TIME_ZONE`, `JWT_EXPIRATION_MINUTES`, `JWT_ISSUER`, `GEOCODING_BASE_URL`, `GEOCODING_LANGUAGE`, `GEOCODING_CACHE_MINUTES`.

### Configuração local

`application-local.properties` fica em `src/main/resources/` e é o perfil padrão. Ele deve conter, no mínimo:

```properties
MYSQLPASSWORD=sua-senha
JWT_SECRET=um-segredo-com-pelo-menos-32-caracteres
CORS_ORIGINS=http://localhost:5173
ADMIN_EMAIL=admin@exemplo.com
ADMIN_PASSWORD=uma-senha-forte
```

`application-prod.properties` ativa cookies `Secure` e `SameSite=None`, CORS por variável de ambiente e logs de produção.

---

## Rodando localmente

**Pré-requisitos:** Java 21, MySQL 8 em execução e Maven Wrapper (incluído).

```bash
# 1. Crie e carregue o banco
mysql -u root -p -e "CREATE DATABASE tanager CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p tanager < database/init.sql

# 2. Configure application-local.properties

# 3. Suba a API
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8000`. Healthcheck: `GET /actuator/health`.

**Build do jar:**

```bash
./mvnw clean package
java -jar target/tanager-api-1.0.0.jar
```

**Docker:**

```bash
docker build -t tanager-api .
docker run --rm -p 8000:8000 --env-file .env tanager-api
```

---

## Testes

```bash
./mvnw test
```

A suíte cobre:

| Classe | Cenário principal |
|--------|-------------------|
| `AttendanceServiceTest` | Confirmação idempotente e cancelamento de presença. |
| `DemoDataBootstrapTest` | Carga idempotente dos dados de demonstração. |
| `EventControllerTest` | Filtros, paginação e respostas públicas. |
| `EventMapperTest` | Conversão de entidades para DTOs e URLs de mídia. |
| `EventServiceTest` | Regras de criação, edição, visibilidade e moderação. |
| `ReverseGeocodeServiceTest` | Validação de coordenadas, cache e falhas do provedor. |
| `RatingServiceTest` | Criação, atualização e remoção de avaliações. |
| `RateLimitRuleResolverTest` | Escolha da regra de rate limit mais específica. |
| `SlugsTest` | Geração e unicidade de slugs. |

---

## Licença

Projeto acadêmico sem licença declarada no repositório.
