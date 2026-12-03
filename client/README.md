# Tanager — Documentação do Client

**Stack:** React 19 · TypeScript 6 · Vite 8 · React Router 7 · Leaflet 1.9 · date-fns 4

---

## Sumário

1. [Visão de arquitetura](#visão-de-arquitetura)
2. [Estrutura do projeto](#estrutura-do-projeto)
3. [Rotas e guards](#rotas-e-guards)
4. [Páginas](#páginas)
5. [Componentes](#componentes)
6. [Estado e hooks](#estado-e-hooks)
7. [Camada de API](#camada-de-api)
8. [Tipos](#tipos)
9. [Estilo e design](#estilo-e-design)
10. [Configuração](#configuração)
11. [Rodando localmente](#rodando-localmente)

---

## Visão de arquitetura

O client é uma SPA React organizada por responsabilidade. Não há Redux, Zustand ou outro gerenciador global: o estado compartilhado fica em um único contexto, `TanagerProvider`, e o restante do estado é local às páginas.

A comunicação com o backend é centralizada em `src/api/client.ts`. O módulo monta a URL base a partir de `VITE_API_URL`, envia `credentials: 'include'` em todas as chamadas para transportar o cookie JWT e converte as respostas do backend em modelos prontos para a interface.

A proteção de rotas é feita por um componente `Guard` em `App.tsx`, apoiado em `useTanager()`. O layout público (`AppLayout`) envolve as páginas da agenda, mapa, notícias e conta; login e cadastro usam a moldura própria de autenticação.

### Decisões principais

- **Estado centralizado apenas no que é compartilhado:** eventos, catálogos, presenças, avaliações e usuário vivem no contexto. Filtros, abas e modais ficam na página que os usa.
- **Uma única camada de acesso à API:** nenhum componente chama `fetch` diretamente.
- **Sessão baseada em cookie HttpOnly:** o JavaScript não lê nem armazena o token. O backend define e limpa o cookie.
- **Datas sensíveis ao fuso:** os utilitários usam `America/Sao_Paulo` para não deslocar eventos ao converter entre `Instant` e a data local.
- **Mapa como visualização, não como fonte da verdade:** os eventos continuam vindo da API; o Leaflet apenas posiciona os marcadores.

---

## Estrutura do projeto

```text
client/
├── .env.example
├── index.html
├── package.json
├── vite.config.ts
└── src/
    ├── App.tsx                 # Definição das rotas e guard
    ├── main.tsx                # Bootstrap React + BrowserRouter + TanagerProvider
    ├── style.css               # Design tokens e classes da interface
    ├── types.ts                # Modelos usados pela UI
    ├── api/
    │   └── client.ts           # HTTP, API tipada e conversores de dados
    ├── assets/                 # Ícone do marcador e imagem de fallback
    ├── components/
    │   ├── AppLayout.tsx       # Header, navegação, rodapé e outlet
    │   ├── Brand.tsx           # Marca Tanager
    │   └── UI.tsx              # Componentes compartilhados
    ├── constants/
    │   └── map.ts              # Centro de Caraguatatuba e ícone do Leaflet
    ├── hooks/
    │   └── useTanager.tsx      # Contexto global e operações da aplicação
    └── pages/
        ├── Home.tsx            # Agenda com calendário e filtros
        ├── Explore.tsx         # Lista completa de eventos
        ├── MapPage.tsx         # Mapa dos próximos eventos
        ├── EventDetails.tsx    # Detalhes, presença e avaliação
        ├── MyEvents.tsx        # Próximos eventos e memórias
        ├── NewsPage.tsx        # Notícias e newsletter
        ├── AuthPages.tsx       # Login, cadastro e conta
        ├── PromoterPages.tsx   # Painel, formulário e analytics do promotor
        └── AdminPage.tsx       # Curadoria, categorias e contas
```

---

## Rotas e guards

As rotas são declaradas em `App.tsx` com `BrowserRouter`, `Routes` e `Route`. O layout principal é renderizado por uma rota pai com `<Outlet />`.

| Caminho | Componente | Proteção | Acesso |
|---------|------------|----------|--------|
| `/` | `Home` | `AppLayout` | Público |
| `/explorar` | `Explore` | `AppLayout` | Público |
| `/mapa` | `MapPage` | `AppLayout` | Público |
| `/meus-eventos` | `MyEvents` | `AppLayout` | Público, com ações que exigem login |
| `/noticias` | `NewsPage` | `AppLayout` | Público |
| `/eventos/:id` | `EventDetails` | `AppLayout` | Público |
| `/conta` | `AccountPage` | `AppLayout` | Pública, mas o conteúdo depende da sessão |
| `/promotor` | `PromoterPages` | `Guard role="promoter"` | `PROMOTER` ou `ADMIN` |
| `/promotor/eventos/novo` | `NewEventPage` | `Guard role="promoter"` | `PROMOTER` ou `ADMIN` |
| `/promotor/eventos/:id/editar` | `NewEventPage` | `Guard role="promoter"` | `PROMOTER` ou `ADMIN` |
| `/promotor/eventos/:id` | `PromoterPages analyticsOnly` | `Guard role="promoter"` | `PROMOTER` ou `ADMIN` |
| `/admin` | `AdminPage` | `Guard role="admin"` | `ADMIN` |
| `/entrar` | `LoginPage` | Nenhuma | Público |
| `/cadastro` | `SignupPage` | Nenhuma | Público |
| `*` | `NotFound` | Nenhuma | Público |

### `Guard`

Enquanto a sessão está sendo carregada, exibe um painel de carregamento. Sem usuário, redireciona para `/entrar`. Quando a rota exige um papel e o usuário não é `ADMIN`, redireciona para `/`.

Um usuário `ADMIN` pode entrar nas rotas de promotor; um `PROMOTER` não entra em `/admin`.

---

## Páginas

### `Home`

Página inicial e agenda principal. Monta um calendário de 42 células a partir do primeiro dia do mês, com dias fora do mês, dia atual e seleção.

Recursos:

- Navegação entre meses e botão **Hoje**.
- Filtro por várias categorias e por recursos de acessibilidade.
- Busca em título, local e bairro; ao encontrar resultados, seleciona o primeiro dia com evento.
- Lista lateral com a programação do dia selecionado.
- Até três próximos eventos em destaque.
- Indicação de eventos em que a pessoa confirmou presença.

Os eventos exibidos são apenas aprovados e com data igual ou posterior a hoje. A busca e os filtros são aplicados no cliente sobre os eventos carregados pelo contexto.

### `Explore`

Lista completa dos próximos eventos aprovados. Oferece abas por categoria, busca textual e contagem de resultados. Ao abrir um evento a partir da busca, o link inclui `?origem=busca` para que a visualização seja contabilizada como `SEARCH`.

### `MapPage`

Mapa Leaflet centrado em Caraguatatuba. Busca novamente os próximos 100 eventos para garantir coordenadas atualizadas e desenha um marcador por evento com coordenadas válidas.

- `MapBounds` ajusta o enquadramento para todos os marcadores.
- `MapCenter` voa até o evento selecionado.
- A lista lateral seleciona o marcador e leva aos detalhes com `?origem=mapa`.
- A página recarrega os eventos quando a janela volta ao foco.

### `EventDetails`

Carrega o evento por `id`, registra a visualização com a origem inferida da URL e exibe:

- Imagem de capa, categoria, organizador, data, horário e local.
- Descrição, preço, endereço e acessibilidade declarada.
- Parceiros do evento.
- Ações de presença e avaliação para usuários autenticados.
- Eventos relacionados da mesma categoria.
- Botão de compartilhamento por cópia do link.

O componente também aceita uma prop opcional `moderation` (`ModerationSlot`). Nesse modo, é usado pelo painel administrativo para revisar um evento pendente, com ações **Recusar** e **Aprovar e publicar**, e sem o botão de presença do visitante.

### `MyEvents`

Painel pessoal com duas abas:

- **A caminho** — eventos futuros com presença confirmada.
- **Memórias** — eventos passados com presença confirmada, com avaliação por estrelas.

Os dados vêm de `attendanceIds`, `events` e `ratings` do contexto. A página também explica que o diário é privado e que a identidade de quem confirma presença não é exposta aos promotores.

### `NewsPage`

Lista notícias publicadas pela API, filtra por categoria e expande o corpo do artigo sob demanda. A newsletter aceita um e-mail e exibe confirmação após o `202 Accepted`.

### `AuthPages`

Reúne três telas:

- **Login** — e-mail e senha, com botão para mostrar/ocultar a senha. Redireciona conforme o papel do usuário.
- **Cadastro** — nome, e-mail, data de nascimento, senha, confirmação e escolha entre pessoa visitante e promotor. A senha precisa ter pelo menos 8 caracteres. Promotores precisam ter 18 anos ou mais.
- **Conta** — dados do perfil, edição do nome e modal de troca de senha.

Após autenticar, o usuário é levado para `/admin`, `/promotor` ou `/` conforme o papel.

### `PromoterPages`

Painel do promotor com:

- Métricas de confirmações, visualizações, eventos publicados e eventos em análise.
- Lista dos eventos do próprio promotor com status.
- Aviso de eventos recusados, com o motivo e link para correção.
- Acesso ao formulário de cadastro.

Com `analyticsOnly`, a página mostra o relatório de um evento específico: visualizações, confirmações, conversão, nota média, distribuição por origem, visualizações diárias e faixas de idade agregadas.

### `NewEventPage`

Formulário de criação e edição de evento. Inclui:

- Título, descrição, categoria, data e horário de início/fim.
- Tipo de preço (`FREE`, `PAID`, `DONATION`), valor e rótulo.
- Local, endereço, bairro, latitude e longitude.
- Seleção de ponto no mapa e geocodificação reversa via Nominatim para preencher endereço e bairro.
- Upload de imagem de capa.
- Recursos de acessibilidade e parceiros.
- Reenvio de evento recusado, preservando o motivo da recusa.

### `AdminPage`

Painel restrito a administradores, dividido em três abas:

- **Eventos** — fila de eventos pendentes, com abertura dos detalhes para revisão, aprovação direta ou recusa com motivo.
- **Categorias** — criação e remoção de categorias.
- **Contas** — listagem de usuários e alternância entre `ACTIVE` e `SUSPENDED`.

A recusa exige um motivo com pelo menos 3 caracteres. O histórico de moderação de cada evento é obtido pela API ao abrir a revisão.

---

## Componentes

### Layout e marca

| Componente | Responsabilidade |
|------------|------------------|
| `AppLayout` | Header fixo, navegação principal, link contextual de promotor/admin, resumo da conta, logout e `Outlet`. |
| `Brand` | Marca Tanager com o símbolo da ave e link para a agenda. |

### Componentes de interface (`src/components/UI.tsx`)

| Componente | Descrição |
|------------|-----------|
| `PageTitle` | Eyebrow, título, descrição e ação opcional. |
| `SectionHeading` | Título de seção com link opcional. |
| `EventCard` | Cartão de evento com imagem, categoria, data/local, acessibilidade, presença e link de detalhes. |
| `AccessPills` | Exibe os recursos de acessibilidade com limite configurável. |
| `AttendeeCount` | Contagem de confirmações. |
| `RatingStars` | Estrelas interativas ou somente leitura. |
| `EmptyState` | Estado vazio com ícone, título, descrição e ação. |

### Componentes do mapa

`MapPage` e `EventDetails` usam `react-leaflet` diretamente com `MapContainer`, `TileLayer`, `Marker` e `Popup`. A configuração compartilhada fica em `src/constants/map.ts`:

- `CARAGUATUBA_CENTER` — centro padrão do mapa.
- `eventMarkerIcon` — ícone SVG próprio.
- `safeLatLng` — valida coordenadas antes de posicionar um marcador.

---

## Estado e hooks

### `useTanager()`

Único hook de estado compartilhado. Deve ser usado dentro de `TanagerProvider`. O contexto expõe:

| Campo/ação | Função |
|------------|--------|
| `events` | Eventos visíveis, ordenados por data e horário. |
| `eventCategories` | Nomes das categorias para os filtros. |
| `categoryOptions` | Categorias completas com `id`, `slug`, `name` e cor. |
| `accessTags` | Rótulos dos recursos de acessibilidade. |
| `tagOptions` | Recursos completos com `slug`, `label` e ícone. |
| `attendanceIds` | IDs dos eventos confirmados pelo usuário. |
| `ratings` | Mapa `eventId → nota` do usuário. |
| `user` | Usuário autenticado ou `null`. |
| `loading` | Carregamento inicial da sessão e catálogos. |
| `error` / `clearError` | Mensagem global e limpeza. |
| `refresh()` | Recarrega os eventos visíveis. |
| `refreshCatalogs()` | Recarrega categorias e tags. |
| `toggleAttendance(id)` | Confirma ou cancela presença. |
| `rateEvent(id, rating)` | Salva a avaliação do usuário. |
| `saveEvent(input)` | Cria um evento. |
| `updateEvent(id, input)` | Atualiza um evento. |
| `addCategory(name)` / `removeCategory(name)` | Gerencia categorias. |
| `signIn`, `signUp`, `signOut` | Fluxo de autenticação. |
| `updateProfile(name)` / `changePassword(...)` | Dados da conta. |

No bootstrap, o hook busca `/me`, categorias e tags em paralelo. Se autenticado, também carrega presenças e avaliações. A lista pública é composta por eventos futuros, passados e — para promotores e admins — eventos próprios.

### Utilitários de data

- `todayInZone()` retorna a data atual em `America/Sao_Paulo` no formato `YYYY-MM-DD`.
- `localMoment(instant)` converte um instante ISO em `{ date, time }` no fuso da aplicação.
- `shiftDate(date, days)` desloca uma data sem depender do fuso do navegador.

---

## Camada de API

Tudo fica em `src/api/client.ts`. A URL base é `${VITE_API_URL}/api/v1`. Todas as requisições:

- usam `credentials: 'include'`;
- enviam JSON quando há corpo que não seja `FormData`;
- têm timeout de 20 segundos via `AbortController`;
- transformam erros em `ApiError` com `message`, `status` e erros por campo;
- retornam `undefined` em respostas `204`.

### Métodos

| Grupo | Método | Rota |
|-------|--------|------|
| Sessão | `me()` | `GET /me` |
| Sessão | `login()` / `register()` / `logout()` | `POST /auth/login`, `/auth/register`, `/auth/logout` |
| Conta | `updateProfile()` | `PUT /me` |
| Conta | `changePassword()` | `PUT /me/password` |
| Eventos | `events(query)` | `GET /events` |
| Eventos | `mapEvents(query)` | `GET /events/map` |
| Eventos | `event(id)` / `related(id)` | `GET /events/{id}`, `/events/{id}/related` |
| Catálogos | `categories()` / `accessibilityTags()` | `GET /categories`, `/accessibility-tags` |
| Presença | `confirmAttendance()` / `cancelAttendance()` | `POST` / `DELETE /events/{id}/attendance` |
| Presença | `myAttendance()` | `GET /me/attendance` |
| Avaliações | `rateEvent()` / `ratingSummary()` | `POST` / `GET /events/{id}/ratings` |
| Avaliações | `myRatings()` | `GET /me/ratings` |
| Visualização | `trackView(id, source)` | `POST /events/{id}/views` |
| Mídia | `uploadMedia(file)` | `POST /media` |
| Geocodificação | `reverseGeocode(lat, lng)` | `GET /geocoding/reverse` |
| Notícias | `articles()` / `article(slug)` | `GET /articles`, `/articles/{slug}` |
| Newsletter | `subscribe(email)` | `POST /newsletter` |
| Promotor | `createEvent()` / `updateEvent()` / `deleteEvent()` | `/promoter/events` |
| Promotor | `promoterEvents()` / `promoterSummary()` / `eventAnalytics()` | `/promoter/...` |
| Admin | `adminEvents()` / `approve()` / `reject()` | `/admin/events/...` |
| Admin | `adminUsers()` / `changeUserStatus()` | `/admin/users/...` |
| Admin | `createCategory()` / `deleteCategory()` | `/categories...` |

### Conversores

- `toUser` normaliza o papel para minúsculas e remove campos não usados.
- `toEventItem` converte instantes em data/hora locais, resolve URLs de mídia e traduz enums do backend.
- `toNewsItem` formata a data editorial em português.
- `mediaUrl` transforma caminhos relativos em URLs absolutas e usa uma imagem de fallback quando não há capa.

---

## Tipos

Os modelos da UI ficam em `src/types.ts`:

- `UserRole` — `visitor`, `consumer`, `promoter` ou `admin`.
- `EventCategory` e `AccessTag` — categorias e recursos exibidos na interface.
- `EventStatus` — `draft`, `pending`, `approved`, `rejected` ou `archived`.
- `EventItem` — modelo de evento usado por listas e detalhes.
- `TanagerUser` — usuário autenticado.
- `NewsItem` — artigo formatado para a página de notícias.

Os contratos da API (`BackendUser`, `EventSummary`, `EventDetail`, `Category`, `AccessibilityTag`, `Article`, `RatingSummary`, `EventAnalytics` e `PromoterSummary`) também são declarados em `src/api/client.ts`, junto de `CreateEventInput`, `EventQuery` e `ViewSource`.

---

## Estilo e design

A interface usa CSS próprio em `src/style.css`, com variáveis no `:root` para a paleta e para a tipografia:

- vermelho Tanager (`--red`, `--red-dark`, `--red-soft`) como cor institucional;
- fundo quente (`--canvas`, `--cream`) e superfícies brancas;
- verde para confirmações e estados positivos;
- tipografia Geist Variable, carregada por `@fontsource-variable/geist`.

O CSS define o layout do header, calendário, cartões, páginas de autenticação, painéis do promotor, modais, mapa e estados responsivos. O projeto inclui Tailwind no build, mas a interface atual é construída principalmente com classes semânticas próprias — não é um sistema baseado em utilitários no JSX.

Pontos de atenção visual:

- Calendário com sete colunas e seis linhas fixas.
- Estados `:focus-visible` para navegação por teclado.
- Indicadores de categoria por cor e marcador pessoal para eventos confirmados.
- Layout responsivo com adaptação de grids e painéis laterais.

---

## Configuração

### Variáveis de ambiente

Crie `client/.env` (não versionado):

```env
VITE_API_URL=http://localhost:8000
```

Em produção, use a URL pública da API sem `/api/v1`. A variável é injetada no build; depois de alterá-la, refaça o deploy.

### Vite

`vite.config.ts` configura:

- `@vitejs/plugin-react`;
- `@tailwindcss/vite`;
- alias `@` para `src`;
- proxy de `/api` e `/media` para `http://localhost:8080`.

### TypeScript e lint

O projeto usa TypeScript estrito, com `noUnusedLocals`, `noUnusedParameters`, `noFallthroughCasesInSwitch` e `noUncheckedSideEffectImports`. O lint é feito com `oxlint`.

---

## Rodando localmente

**Pré-requisitos:** Node.js 22.12+, npm e a API em execução.

```bash
cd client
npm install
# crie client/.env com VITE_API_URL=http://localhost:8000
npm run dev
```

O Vite inicia em `http://localhost:5173`.

**Build de produção:**

```bash
npm run build
npm run preview
```

**Lint:**

```bash
npm run lint
```

Para o funcionamento completo, consulte também a [documentação do backend](../server/tanager/README.md).
