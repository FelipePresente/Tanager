# Tanager

**A agenda cultural viva de Caraguatatuba.**

<p>
  <a href="./client/README.md">Documentação do frontend</a> ·
  <a href="./server/tanager/README.md">Documentação do backend</a>
</p>

---

## Origem

Tanager nasceu da vontade de reunir, em um só lugar, o que acontece em Caraguatatuba. A cidade tem programação cultural espalhada por bairros, praias e espaços comunitários, mas a informação raramente chega de forma clara para quem quer sair de casa.

A proposta é simples: dar visibilidade a promotores locais, facilitar a descoberta de eventos e permitir que cada pessoa monte o próprio diário cultural — com informações de acessibilidade desde o primeiro clique.

## O que é

Tanager é uma aplicação web full stack com quatro frentes:

- **Agenda** — calendário mensal com os eventos aprovados, filtros por categoria e recursos de acessibilidade.
- **Mapa** — visualização geográfica dos próximos eventos em Caraguatatuba, com navegação por marcadores.
- **Diário cultural** — confirmação de presença, avaliações e um histórico de memórias dos eventos encerrados.
- **Curadoria** — promotores cadastram eventos, a equipe administrativa revisa, aprova ou recusa, e acompanha métricas agregadas de interesse.

### Perfis de acesso

| Perfil | O que pode fazer |
|--------|------------------|
| `CONSUMER` | Explorar a agenda, confirmar presença, avaliar eventos e editar o próprio perfil. |
| `PROMOTER` | Tudo do perfil público, além de cadastrar e editar os próprios eventos e acompanhar suas métricas. |
| `ADMIN` | Moderar eventos, gerenciar categorias, contas e notícias, e acessar os painéis de curadoria. |

> Eventos enviados por promotores entram como `PENDING` e só aparecem publicamente depois da aprovação. Eventos recusados podem ser corrigidos e reenviados com o motivo da recusa visível.

## Stack

| Camada | Tecnologias |
|--------|-------------|
| Frontend | React 19, TypeScript 6, Vite 8, React Router 7 |
| UI | CSS próprio com design tokens, lucide-react, Leaflet + react-leaflet, date-fns |
| Backend | Java 21, Spring Boot 4, Spring MVC, Spring Security, Spring Data JPA |
| Banco | MySQL 8 |
| Autenticação | JWT em cookie HttpOnly, BCrypt, sessões stateless |
| Infraestrutura | Bucket4j + Caffeine para rate limiting, Nominatim para geocodificação reversa |

## Funcionalidades

- Calendário mensal com indicadores por dia, navegação entre meses e busca por título, local ou bairro.
- Filtros combináveis por categoria e por recursos de acessibilidade.
- Mapa interativo com marcadores, popups e enquadramento automático dos eventos.
- Página de detalhes com descrição, horário, preço, organizadores, parceiros, acessibilidade e eventos relacionados.
- Cadastro e login com validação de idade: promotores precisam ter 18 anos ou mais.
- Área do promotor com métricas de visualizações, confirmações e taxa de conversão.
- Painel administrativo com fila de pendentes, aprovação, recusa com justificativa, histórico de moderação, categorias e gestão de contas.
- Notícias com filtro por categoria, leitura expandida e newsletter.
- Confirmação de presença e avaliação por estrelas com comentário.
- Registro de visualizações por origem (`DIRECT`, `SEARCH`, `MAP`) sem duplicar a mesma visita no dia.
- Upload de imagens com validação de tipo e limite de 8 MB.
- Rate limiting por IP com respostas `429` padronizadas.

## Estrutura do projeto

```text
tanager/
├── client/
│   ├── src/
│   │   ├── api/            # Cliente HTTP e mapeadores
│   │   ├── components/     # App shell, marca e componentes compartilhados
│   │   ├── constants/      # Configuração do mapa
│   │   ├── hooks/          # Contexto global da aplicação
│   │   ├── pages/          # Agenda, mapa, área do promotor, admin etc.
│   │   ├── types.ts
│   │   ├── App.tsx         # Rotas
│   │   └── style.css       # Design system em CSS
│   └── package.json
└── server/
    └── tanager/
        ├── database/
        │   └── init.sql    # Schema + dados iniciais
        ├── src/main/java/tanager/
        │   ├── auth/       # Cadastro, login, JWT e bootstrap do admin
        │   ├── user/       # Perfil e gestão de contas
        │   ├── event/      # Eventos, locais, categorias e acessibilidade
        │   ├── attendance/ # Confirmações de presença
        │   ├── interaction/# Avaliações e visualizações
        │   ├── moderation/ # Aprovação e recusa
        │   ├── analytics/  # Métricas do promotor
        │   ├── news/       # Artigos
        │   ├── newsletter/ # Inscrições
        │   ├── media/      # Upload e entrega de imagens
        │   ├── geocoding/  # Geocodificação reversa
        │   ├── bootstrap/  # Categorias, tags e dados de demonstração
        │   └── shared/     # Segurança, erros, storage e utilitários
        └── pom.xml
```

## Como rodar localmente

### Pré-requisitos

- Node.js 22.12 ou superior
- Java 21
- MySQL 8 em execução
- Maven Wrapper incluído no repositório (`mvnw` / `mvnw.cmd`)

### 1. Banco de dados

Crie o banco e importe o schema com os dados iniciais:

```bash
mysql -u root -p -e "CREATE DATABASE tanager CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p tanager < server/tanager/database/init.sql
```

O `init.sql` cria todas as tabelas, índices, chaves estrangeiras, categorias, recursos de acessibilidade e nove eventos de exemplo.

### 2. Backend

Configure `server/tanager/src/main/resources/application-local.properties`:

```properties
MYSQLPASSWORD=sua-senha
JWT_SECRET=um-segredo-com-pelo-menos-32-caracteres
CORS_ORIGINS=http://localhost:5173
ADMIN_EMAIL=admin@exemplo.com
ADMIN_PASSWORD=uma-senha-forte
```

O profile `local` é o padrão. A API sobe em `http://localhost:8000`:

```bash
cd server/tanager
./mvnw spring-boot:run
```

No primeiro boot, as categorias e os recursos de acessibilidade são criados automaticamente. Se ainda não existir um administrador, `ADMIN_EMAIL` e `ADMIN_PASSWORD` criam o primeiro usuário `ADMIN`.

### 3. Frontend

```bash
cd client
npm install
```

Crie `client/.env` com a URL da API (sem `/api/v1`):

```env
VITE_API_URL=http://localhost:8000
```

Depois:

```bash
npm run dev
```

A aplicação abre em `http://localhost:5173`. Com `VITE_API_URL` definido, o navegador chama a API diretamente. O proxy do Vite também está configurado para `/api` e `/media` em `http://localhost:8080`, caso você prefira usar caminhos relativos e subir o backend nessa porta.

## Credenciais de demonstração

Os usuários abaixo são criados pelo `init.sql` e usam a senha `123123123`:

| Perfil | E-mail | Senha |
|--------|--------|-------|
| Administrador | `tanager@gmail.com` | `123123123` |
| Pessoa visitante | `felipe.presente@outlook.com` | `123123123` |
| Promotora | `mare.producoes@tanager.local` | `123123123` |

> Essas credenciais existem apenas para desenvolvimento e demonstração. Em produção, configure o administrador com `ADMIN_EMAIL` e `ADMIN_PASSWORD` e não mantenha os usuários de exemplo.

## Variáveis de ambiente

### Backend

| Variável | Obrigatória em produção | Descrição |
|----------|--------------------------|-----------|
| `SPRING_PROFILES_ACTIVE` | Sim | Use `prod`; o Dockerfile já define esse profile. |
| `JWT_SECRET` | Sim | Segredo HMAC com pelo menos 32 caracteres. |
| `CORS_ORIGINS` | Sim | Origem exata do frontend, sem barra no final. |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | Sim | Conexão MySQL. |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Recomendado | Criam o primeiro administrador se não houver nenhum. |
| `ADMIN_NAME` | Não | Nome do administrador inicial. Padrão: `Equipe Tanager`. |
| `STORAGE_LOCATION` | Não | Pasta de uploads. Padrão: `./uploads`. |
| `STORAGE_PUBLIC_URL` | Não | Base pública das imagens; se vazia, usa `/media/files/...`. |
| `COOKIE_SECURE`, `COOKIE_SAME_SITE` | Não | Em `prod`: `true` e `None`. |
| `GEOCODING_USER_AGENT` | Recomendado | Identificação enviada ao Nominatim. |
| `DEMO_DATA_ENABLED` | Não | `true` carrega eventos, notícias e usuários de demonstração no boot. |

Outras variáveis opcionais: `PORT`, `DB_POOL_SIZE`, `APP_TIME_ZONE`, `JWT_EXPIRATION_MINUTES`, `JWT_ISSUER`, `UPLOAD_MAX_SIZE`.

### Frontend

| Variável | Descrição |
|----------|-----------|
| `VITE_API_URL` | URL pública da API, sem `/api/v1`. É lida em tempo de build; altere e refaça o deploy ao trocar. |

## Deploy

### Backend no Railway

1. Crie um serviço apontando para `server/tanager`.
2. Use o `Dockerfile` do diretório; o container já sobe com `SPRING_PROFILES_ACTIVE=prod`.
3. Adicione o plugin MySQL e configure as variáveis de conexão.
4. Importe o schema e os dados iniciais com o comando abaixo; veja também [Banco de dados](./server/tanager/README.md#banco-de-dados).
5. Defina `CORS_ORIGINS` com a URL exata do frontend, incluindo `https://` e sem `/` no final.
6. Monte um volume persistente e aponte `STORAGE_LOCATION` para ele para manter os uploads.
7. O healthcheck público fica em `/actuator/health`.

### Frontend no Render

1. Crie um **Static Site** com root `client`.
2. Build command: `npm ci && npm run build`.
3. Publish directory: `dist`.
4. Configure `VITE_API_URL` com a URL do Railway.
5. Adicione uma rewrite de `/*` para `/index.html` para o roteamento da SPA.

### Importar o schema no MySQL do Railway

O `init.sql` é um **bootstrap de banco novo**, não uma ferramenta de migração. Ele usa `CREATE TABLE IF NOT EXISTS` e `INSERT IGNORE`; por isso, em um banco já existente, não altera colunas nem atualiza registros. Faça backup antes de qualquer importação.

1. No serviço MySQL do Railway, abra **Settings → Networking** e habilite **Public Access** (TCP Proxy).
2. Copie host, porta, usuário, senha e nome do banco nas variáveis do serviço MySQL.
3. No terminal local, com o cliente `mysql` instalado:

```bash
mysql --protocol=TCP \
  -h <HOST> -P <PORT> -u <USER> \
  --default-character-set=utf8mb4 -p <DATABASE> \
  < server/tanager/database/init.sql
```

O `-p` sem valor solicita a senha de forma segura. O comando precisa apontar para o banco já criado pelo Railway, pois o arquivo não contém `CREATE DATABASE` nem `USE`.

Alternativa com Railway CLI:

```bash
railway link
railway connect mysql
# no prompt do mysql:
source /caminho/absoluto/para/server/tanager/database/init.sql
```

Confira a importação:

```bash
mysql --protocol=TCP -h <HOST> -P <PORT> -u <USER> -p <DATABASE> \
  -e "SHOW TABLES; SELECT COUNT(*) FROM events;"
```

> O arquivo inclui contas e eventos de demonstração, inclusive usuários com a senha `123123123`. Em produção pública, remova ou altere esses usuários e eventos, ou importe apenas o schema. O administrador real é criado pelas variáveis `ADMIN_EMAIL` e `ADMIN_PASSWORD`, não pelo `init.sql`.

### Cookies entre domínios

Com frontend e API em sites diferentes, o backend em `prod` usa `SameSite=None; Secure` e o frontend envia `credentials: 'include'`. Os dois lados precisam estar em HTTPS, e a origem configurada em `CORS_ORIGINS` deve ser idêntica à do navegador.

## Verificações

```bash
cd client && npm run build && npm run lint
cd server/tanager && ./mvnw test
```

Para os detalhes de arquitetura, rotas e serviços, consulte [client/README.md](./client/README.md) e [server/tanager/README.md](./server/tanager/README.md).
