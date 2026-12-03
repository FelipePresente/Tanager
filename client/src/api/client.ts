import fallbackImage from '../assets/width_500.webp'
import type { AccessTag, EventItem, EventStatus, NewsItem, TanagerUser } from '../types'

export const TIME_ZONE = 'America/Sao_Paulo'

export function todayInZone(): string {
  const parts = new Intl.DateTimeFormat('en-CA', {
    timeZone: TIME_ZONE,
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(new Date())
  const part = (type: Intl.DateTimeFormatPartTypes) =>
    parts.find((item) => item.type === type)?.value ?? ''

  return `${part('year')}-${part('month')}-${part('day')}`
}

const BASE_URL = (import.meta.env.VITE_API_URL ?? '').replace(/\/+$/, '')
const API_URL = `${BASE_URL}/api/v1`

export class ApiError extends Error {
  readonly status: number
  readonly fields: Record<string, string>

  constructor(message: string, status = 0, fields: Record<string, string> = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fields = fields
  }
}

export interface AccessibilityTag {
  slug: string
  label: string
  icon: string
}

export interface Category {
  id: string
  slug: string
  name: string
  color?: string
  eventCount: number
}

export interface EventSummary {
  id: string
  slug: string
  title: string
  categorySlug: string
  categoryName: string
  startsAt: string
  endsAt: string
  venueName: string
  neighborhood: string
  latitude: number
  longitude: number
  priceType: 'FREE' | 'PAID' | 'DONATION'
  priceLabel: string
  coverImageUrl?: string
  accessibilityTags: AccessibilityTag[]
  status: 'DRAFT' | 'PENDING' | 'APPROVED' | 'REJECTED' | 'ARCHIVED'
  rejectionReason?: string
  confirmedCount: number
  viewsCount: number
  createdById: string
}

export interface EventDetail extends EventSummary {
  description: string
  address: string
  priceCents?: number
  organizerName: string
  partners: Partner[]
  publishedAt?: string
  createdAt: string
}

export interface MediaResponse {
  id: string
  url: string
  storageKey: string
  contentType: string
  sizeBytes: number
}

export type ViewSource = 'DIRECT' | 'SEARCH' | 'MAP'

export interface Partner {
  name: string
  category: string
  detail: string
  distance: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface BackendUser {
  id: string
  email: string
  name: string
  role: 'CONSUMER' | 'PROMOTER' | 'ADMIN'
  status: 'ACTIVE' | 'SUSPENDED'
  birthDate?: string
  avatarUrl?: string
  createdAt: string
}

export interface Article {
  id: string
  slug: string
  title: string
  excerpt: string
  body?: string
  category: string
  coverImageUrl?: string
  readingMinutes: number
  publishedAt: string
}

export interface RatingSummary {
  average: number
  count: number
  myRating?: number
  reviews: Array<{ userName: string; rating: number; comment?: string; createdAt: string }>
}

export interface EventAnalytics {
  eventId: string
  title: string
  status: EventSummary['status']
  views: number
  confirmations: number
  conversionRate: number
  averageRating: number
  ratingCount: number
  sources: Array<{ source: string; views: number; share: number }>
  dailyViews: Array<{ day: string; views: number }>
  ageBuckets: Array<{ label: string; count: number; share: number }>
}

export interface PromoterSummary {
  publishedEvents: number
  pendingEvents: number
  totalViews: number
  totalConfirmations: number
  conversionRate: number
  sources: EventAnalytics['sources']
  dailyViews: EventAnalytics['dailyViews']
  ageBuckets: EventAnalytics['ageBuckets']
  upcomingEvents: EventSummary[]
}

export interface ReverseGeocode {
 address: string | null
 neighborhood: string | null
 city: string | null
 state: string | null
 postcode: string | null
 displayName: string | null
}

export interface EventQuery {
  q?: string
  categories?: string[]
  tag?: string[]
  from?: string
  to?: string
  neighborhood?: string
  page?: number
  size?: number
  sort?: string
  direction?: 'asc' | 'desc'
}

export interface CreateEventInput {
  title: string
  description: string
  categorySlug: string
  venue: {
    name: string
    address: string
    neighborhood: string
    latitude: number
    longitude: number
  }
  startsAt: string
  endsAt: string
  priceType: 'FREE' | 'PAID' | 'DONATION'
  priceCents: number | null
  priceLabel: string
  coverImageUrl: string | null
  organizerName: string
  accessibilityTagSlugs: string[]
  partners: Array<{ name: string; category: string; detail: string; distance: string }>
}

function queryString(params: Record<string, unknown>): string {
  const search = new URLSearchParams()

  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null || value === '') {
      continue
    }

    if (Array.isArray(value)) {
      for (const item of value) {
        if (item !== undefined && item !== null && item !== '') {
          search.append(key, String(item))
        }
      }

      continue
    }

    search.set(key, String(value))
  }

  const query = search.toString()

  return query ? `?${query}` : ''
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const controller = new AbortController()
  const timeout = window.setTimeout(() => controller.abort(), 20_000)
  const headers = new Headers(options.headers)

  if (options.body !== undefined && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
  }

  try {
    const response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers,
      credentials: 'include',
      signal: controller.signal,
    })

    if (response.status === 204) {
      return undefined as T
    }

    const text = await response.text()
    let payload: unknown = null

    if (text) {
      try {
        payload = JSON.parse(text)
      } catch {
        payload = text
      }
    }

    if (!response.ok) {
      const problem = (payload ?? {}) as {
        detail?: string
        title?: string
        message?: string
        errors?: Array<{ field?: string; message?: string }>
      }

      const fields: Record<string, string> = {}

      for (const error of problem.errors ?? []) {
        if (error.field && error.message) {
          fields[error.field] = error.message
        }
      }

      const message =
        (Object.values(fields)[0] as string | undefined) ??
        problem.detail ??
        problem.message ??
        problem.title ??
        (response.status === 401
          ? 'Sua sessão expirou. Entre novamente.'
          : 'Não foi possível concluir a operação.')

      throw new ApiError(message, response.status, fields)
    }

    return payload as T
  } catch (error) {
    if (error instanceof ApiError) {
      throw error
    }

    if (error instanceof DOMException && error.name === 'AbortError') {
      throw new ApiError('A conexão com o servidor demorou demais. Tente novamente.')
    }

    throw new ApiError('Não foi possível conectar ao servidor. Verifique sua internet.')
  } finally {
    window.clearTimeout(timeout)
  }
}

export function mediaUrl(url?: string | null): string {
  if (!url) {
    return fallbackImage
  }

  if (/^(https?:|data:|blob:)/i.test(url)) {
    return url
  }

  return `${BASE_URL}${url.startsWith('/') ? '' : '/'}${url}`
}

interface LocalMoment {
  date: string
  time: string
}

const dateFormatter = new Intl.DateTimeFormat('en-CA', {
  timeZone: TIME_ZONE,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})

const timeFormatter = new Intl.DateTimeFormat('pt-BR', {
  timeZone: TIME_ZONE,
  hour: '2-digit',
  minute: '2-digit',
  hourCycle: 'h23',
})

export function localMoment(instant: string): LocalMoment {
  const value = new Date(instant)
  const parts = dateFormatter.formatToParts(value)
  const part = (type: Intl.DateTimeFormatPartTypes) =>
    parts.find((item) => item.type === type)?.value ?? ''

  return {
    date: `${part('year')}-${part('month')}-${part('day')}`,
    time: timeFormatter.format(value),
  }
}

function statusOf(status: EventSummary['status']): EventStatus {
  return status.toLowerCase() as EventStatus
}

export function toEventItem(event: EventSummary | EventDetail): EventItem {
  const start = localMoment(event.startsAt)
  const end = localMoment(event.endsAt)
  const detail = event as EventDetail

  return {
    id: event.id,
    title: event.title,
    category: event.categoryName,
    date: start.date,
    time: start.time,
    endTime: end.time,
    venue: event.venueName,
    address: detail.address ?? '',
    neighborhood: event.neighborhood,
    latitude: event.latitude,
    longitude: event.longitude,
    description: detail.description ?? '',
    image: mediaUrl(event.coverImageUrl),
    price: event.priceLabel,
    tags: event.accessibilityTags.map((tag) => tag.label as AccessTag),
    organizer: detail.organizerName ?? 'Organização do evento',
    status: statusOf(event.status),
    confirmations: event.confirmedCount,
    views: event.viewsCount,
    ageRanges: [],
    partners: detail.partners ?? [],
    createdById: event.createdById,
    rejectionReason: event.rejectionReason,
  }
}

export function toUser(user: BackendUser): TanagerUser {
  return {
    id: user.id,
    name: user.name,
    email: user.email,
    role: user.role.toLowerCase() as TanagerUser['role'],
  }
}

export function toNewsItem(article: Article): NewsItem {
 const published = article.publishedAt ? new Date(article.publishedAt) : null
 const date =
 published && !Number.isNaN(published.getTime())
 ? new Intl.DateTimeFormat('pt-BR', {
 timeZone: TIME_ZONE,
 day: '2-digit',
 month: 'long',
 }).format(published)
 : ''

 return {
 id: article.slug,
 category: article.category,
 minutes: article.readingMinutes,
 title: article.title,
 excerpt: article.excerpt,
 date,
 image: mediaUrl(article.coverImageUrl),
 body: article.body,
 }
}

function eventParams(query: EventQuery): string {
  return queryString({
    q: query.q,
    category: query.categories,
    tag: query.tag,
    from: query.from,
    to: query.to,
    neighborhood: query.neighborhood,
    page: query.page,
    size: query.size,
    sort: query.sort,
    direction: query.direction,
  })
}

export const api = {
  me: () => request<BackendUser>('/me'),
  login: (email: string, password: string) =>
    request<{ user: BackendUser }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  register: (input: {
    name: string
    email: string
    password: string
    birthDate: string
    role: 'CONSUMER' | 'PROMOTER'
  }) =>
    request<{ user: BackendUser }>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(input),
    }),
  logout: () => request<void>('/auth/logout', { method: 'POST' }),
  updateProfile: (input: { name: string }) =>
    request<BackendUser>('/me', { method: 'PUT', body: JSON.stringify(input) }),
  changePassword: (input: { currentPassword: string; newPassword: string }) =>
    request<void>('/me/password', { method: 'PUT', body: JSON.stringify(input) }),

  events: (query: EventQuery = {}) =>
    request<PageResponse<EventSummary>>(`/events${eventParams(query)}`),
  mapEvents: (query: EventQuery = {}) =>
    request<EventSummary[]>(`/events/map${eventParams(query)}`),
  event: (id: string) => request<EventDetail>(`/events/${encodeURIComponent(id)}`),
  related: (id: string) =>
    request<EventSummary[]>(`/events/${encodeURIComponent(id)}/related`),
  categories: () => request<Category[]>('/categories'),
  accessibilityTags: () => request<AccessibilityTag[]>('/accessibility-tags'),
 reverseGeocode: (latitude: number, longitude: number) =>
 request<ReverseGeocode>(
 `/geocoding/reverse${queryString({ latitude, longitude })}`,
 ),

  confirmAttendance: (id: string) =>
    request<void>(`/events/${id}/attendance`, { method: 'POST' }),
  cancelAttendance: (id: string) =>
    request<void>(`/events/${id}/attendance`, { method: 'DELETE' }),
  myAttendance: () => request<string[]>('/me/attendance'),
  myRatings: () =>
    request<Array<{ eventId: string; rating: number }>>('/me/ratings'),
  rateEvent: (id: string, rating: number, comment?: string) =>
    request<RatingSummary>(`/events/${id}/ratings`, {
      method: 'POST',
      body: JSON.stringify({ rating, comment: comment || null }),
    }),
  ratingSummary: (id: string) => request<RatingSummary>(`/events/${id}/ratings`),
  uploadMedia: (file: File) => {
    const body = new FormData()
    body.append('file', file)

    return request<MediaResponse>('/media', { method: 'POST', body })
  },
  trackView: (id: string, source: ViewSource = 'DIRECT') =>
    request<void>(`/events/${id}/views`, {
      method: 'POST',
      body: JSON.stringify({ source }),
    }),

  articles: (query: { category?: string; page?: number; size?: number } = {}) =>
    request<PageResponse<Article>>(`/articles${queryString(query)}`),
  article: (slug: string) =>
    request<Article>(`/articles/${encodeURIComponent(slug)}`),
  subscribe: (email: string) =>
    request<void>('/newsletter', {
      method: 'POST',
      body: JSON.stringify({ email }),
    }),

  createEvent: (input: CreateEventInput) =>
    request<EventDetail>('/promoter/events', {
      method: 'POST',
      body: JSON.stringify(input),
    }),
  updateEvent: (id: string, input: CreateEventInput) =>
    request<EventDetail>(`/promoter/events/${id}`, {
      method: 'PUT',
      body: JSON.stringify(input),
    }),
  deleteEvent: (id: string) =>
    request<void>(`/promoter/events/${id}`, { method: 'DELETE' }),
  promoterEvents: (query: { status?: string; page?: number; size?: number } = {}) =>
    request<PageResponse<EventSummary>>(`/promoter/events${queryString(query)}`),
  promoterSummary: () => request<PromoterSummary>('/promoter/summary'),
  eventAnalytics: (id: string) =>
    request<EventAnalytics>(`/promoter/events/${id}/analytics`),

  adminEvents: (status = 'PENDING', page = 0, size = 48) =>
    request<PageResponse<EventDetail>>(
      `/admin/events${queryString({ status, page, size, sort: 'createdAt,asc' })}`,
    ),
  approve: (id: string) =>
    request<EventDetail>(`/admin/events/${id}/approve`, { method: 'POST' }),
  reject: (id: string, reason: string) =>
    request<EventDetail>(`/admin/events/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ reason }),
    }),
  adminUsers: (page = 0, size = 48) =>
    request<PageResponse<BackendUser>>(
      `/admin/users${queryString({ page, size, sort: 'createdAt,desc' })}`,
    ),
  changeUserStatus: (id: string, status: 'ACTIVE' | 'SUSPENDED') =>
    request<BackendUser>(`/admin/users/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  createCategory: (name: string) =>
    request<Category>('/categories', {
      method: 'POST',
      body: JSON.stringify({ name, color: '#0f766e', sortOrder: 50 }),
    }),
  deleteCategory: (id: string) =>
    request<void>(`/categories/${id}`, { method: 'DELETE' }),
}
