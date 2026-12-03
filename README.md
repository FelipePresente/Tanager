# Tanager

Agenda cultural de Caraguatatuba. Frontend React/Vite e API Spring Boot com MySQL.

## Estrutura

- `client/`: SPA React 19 + Vite + TypeScript.
- `server/tanager/`: API Spring Boot 4, Java 21, Spring Security com JWT em cookie HttpOnly.
- O schema e os dados iniciais ficam no único script `server/tanager/database/init.sql`.

## Rodando localmente

### 1. Banco

Crie um banco MySQL 8 chamado `tanager` (ou ajuste a URL no arquivo local) e execute o script inicial:

```bash
mysql -u root -p tanager < server/tanager/database/init.sql
```

O script cria todas as tabelas, índices, chaves estrangeiras, categorias e recursos de acessibilidade.

### 2. Backend

Copie `server/tanager/src/main/resources/application-local.example.properties` para
`server/tanager/src/main/resources/application-local.properties` e preencha os valores.
Esse arquivo é ignorado pelo Git e não deve ser commitado.

```bash
cd server/tanager
./mvnw spring-boot:run
```

O profile `local` é o padrão. A API sobe em `http://localhost:8080`.
Na primeira inicialização são criadas as categorias e os recursos de acessibilidade básicos.
Para criar o primeiro administrador, preencha `api.bootstrap.admin-email` e
`api.bootstrap.admin-password` no arquivo local (ou use `ADMIN_EMAIL` e `ADMIN_PASSWORD`).

### 3. Frontend

```bash
cd client
npm install
npm run dev
```

O Vite faz proxy de `/api` e `/media` para `http://localhost:8080`.

## Variáveis do backend

| Variável | Obrigatória em produção | Descrição |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | sim | Use `prod`. O Dockerfile já define. |
| `JWT_SECRET` | sim | Mínimo de 32 caracteres. |
| `CORS_ORIGINS` | sim | Origem exata do frontend, sem barra final (ex.: `https://tanager.onrender.com`). |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | sim | Fornecidas pelo plugin MySQL do Railway. |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | recomendado | Criam o primeiro administrador se ainda não existir nenhum. |
| `STORAGE_LOCATION` | não | Pasta de uploads. Padrão `./uploads`. Use um volume persistente. |
| `STORAGE_PUBLIC_URL` | não | Se vazio, a API devolve `/media/files/...` e o frontend prefixa a URL da API. |
| `COOKIE_SECURE`, `COOKIE_SAME_SITE` | não | Em `prod` já são `true` e `None`. |
| `DEMO_DATA_ENABLED` | não | `true` apenas para dados de demonstração. |
| `GEOCODING_USER_AGENT` | recomendado | Identificação enviada ao Nominatim no geocódigo reverso. |

Outras variáveis opcionais: `PORT`, `DB_POOL_SIZE`, `APP_TIME_ZONE`,
`JWT_EXPIRATION_MINUTES`, `JWT_ISSUER`, `UPLOAD_MAX_SIZE`.

## Geocodificação reversa

No formulário de criação de evento, clicar no mapa envia as coordenadas para
`GET /api/v1/geocoding/reverse` e preenche endereço e bairro com os dados do Nominatim.
O backend faz cache por 30 minutos e limita as consultas externas a uma por segundo.
Configure `GEOCODING_USER_AGENT` com uma identificação da aplicação em produção.

## Variável do frontend

| Variável | Descrição |
| --- | --- |
| `VITE_API_URL` | URL pública da API, sem `/api/v1` (ex.: `https://tanager-api.up.railway.app`). |

Ela é lida em tempo de build. Depois de alterá-la, refaça o deploy do frontend.

## Deploy

### Backend no Railway

1. Crie um serviço a partir do repositório apontando para `server/tanager`.
2. Use o `Dockerfile` do diretório. O container já roda com `SPRING_PROFILES_ACTIVE=prod`.
3. Adicione o plugin MySQL, configure as variáveis da tabela acima e execute `server/tanager/database/init.sql` no banco.
4. Defina `CORS_ORIGINS` com a URL exata do Render, incluindo `https://` e sem `/` no final.
5. Monte um volume persistente e aponte `STORAGE_LOCATION` para ele se quiser manter uploads.
6. O healthcheck público fica em `/actuator/health`.

### Frontend no Render

1. Crie um **Static Site** com root `client`.
2. Build command: `npm ci && npm run build`.
3. Publish directory: `dist`.
4. Configure `VITE_API_URL` com a URL do Railway.
5. Adicione uma rewrite de `/*` para `/index.html` (SPA).

### Cookies entre Render e Railway

O frontend e a API ficam em sites diferentes. Por isso o backend em `prod` usa
`SameSite=None; Secure` e o frontend envia `credentials: 'include'`.
O navegador exige HTTPS nos dois lados. A origem do Render precisa estar exatamente
igual em `CORS_ORIGINS` (protocolo, host e sem barra final).

## Verificações

```bash
cd client && npm run build && npm run lint
cd server/tanager && ./mvnw test
```
