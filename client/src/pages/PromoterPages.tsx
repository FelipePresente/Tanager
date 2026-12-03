import { useState, useEffect, useCallback, useRef, type ChangeEvent, type FormEvent, type ReactNode } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import {
  ArrowLeft,
  ArrowRight,
  BarChart3,
  CalendarDays,
  CheckCircle2,
  Clock3,
  Eye,
  FilePlus2,
  ImagePlus,
 MapPin,
  MousePointer2,
  Plus,
  ShieldCheck,
  Star,
  Users,
  X,
} from 'lucide-react'
import { format, parseISO } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import {
 api,
 ApiError,
 localMoment,
 mediaUrl,
 todayInZone,
 type CreateEventInput,
 type EventAnalytics,
} from '../api/client'
import { useTanager } from '../hooks/useTanager'
import type { AccessTag, EventItem } from '../types'
import { EmptyState, PageTitle } from '../components/UI'
import { MapContainer, TileLayer, Marker, useMap } from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import { type LeafletMouseEvent } from 'leaflet'
import { CARAGUATUBA_CENTER, eventMarkerIcon } from '../constants/map'

interface MapPickerProps {
  onSelect: (lat: number, lng: number) => void
}

function MapPicker({ onSelect }: MapPickerProps) {
  const map = useMap()

  useEffect(() => {
    const handler = (event: LeafletMouseEvent) => {
      onSelect(event.latlng.lat, event.latlng.lng)
    }

    map.on('click', handler)

    return () => {
      map.off('click', handler)
    }
  }, [map, onSelect])

  return null
}

interface PromoterPagesProps {
  analyticsOnly?: boolean
}

export default function PromoterPages({ analyticsOnly = false }: PromoterPagesProps) {
  const { events, user } = useTanager()
  const { id } = useParams()

  const eventList = events
    .filter(
      (event) =>
        (user?.role === 'admin' || event.createdById === user?.id) &&
        ['approved', 'pending', 'rejected'].includes(event.status),
    )
    .sort((a, b) => a.date.localeCompare(b.date))

  const selected =
    eventList.find((event) => event.id === id) ??
    eventList.find((event) => event.status === 'approved') ??
    eventList[0]

  const submitted = eventList.filter((event) => event.status === 'pending')
  const rejected = eventList.filter(
    (event) => event.status === 'rejected' && event.rejectionReason,
  )

  if (analyticsOnly && !selected) {
    return (
      <EmptyState
        title="Nenhum relatório disponível"
        description="Assim que um evento for publicado, os dados de interesse aparecem aqui."
      />
    )
  }

  if (analyticsOnly && selected) {
    return <AnalyticsPage event={selected} events={eventList} />
  }

  const approvedEvents = eventList.filter((item) => item.status === 'approved')
  const totalConfirmations = approvedEvents
    .reduce((sum, item) => sum + item.confirmations, 0)
    .toLocaleString('pt-BR')
  const totalViews = approvedEvents
    .reduce((sum, item) => sum + item.views, 0)
    .toLocaleString('pt-BR')
  const publishedCount = approvedEvents.length.toString()
  const submittedCount = submitted.length.toString()

  return (
    <>
      <PageTitle
        eyebrow="Área do promotor"
        title="Seus eventos, em um só lugar."
        description="Acompanhe a procura, entenda seu público e prepare experiências melhores."
        action={
          <Link className="button button-primary" to="/promotor/eventos/novo">
            <Plus size={17} /> Cadastrar evento
          </Link>
        }
      />

      <div className="promoter-welcome">
        <span className="promoter-welcome-icon">
          <BarChart3 size={21} />
        </span>
        <div>
          <strong>Olá, {user?.name ?? 'promotor'}!</strong>
          <p>
            Seus relatórios mostram dados agregados. A identidade de quem confirmou presença nunca é
            exibida.
          </p>
        </div>
        <ShieldCheck size={18} className="promoter-shield" />
      </div>

      {rejected.length > 0 && (
        <section className="promoter-rejections panel" aria-live="polite">
          <span className="promoter-rejections-icon">
            <X size={18} />
          </span>
          <div>
            <strong>
              {rejected.length === 1
                ? 'Um evento precisa de ajustes'
                : `${rejected.length} eventos precisam de ajustes`}
            </strong>
            {rejected.map((event) => (
              <p key={event.id}>
                <Link to={`/promotor/eventos/${event.id}/editar`}>{event.title}</Link> foi recusado:
                {' '}
                {event.rejectionReason}
              </p>
            ))}
          </div>
        </section>
      )}

      <div className="metric-grid promoter-metrics">
        <Metric
          icon={<Users size={18} />}
          label="Confirmações"
          value={totalConfirmations}
          hint="em seus eventos publicados"
          tone="red"
        />
        <Metric
          icon={<Eye size={18} />}
          label="Visualizações"
          value={totalViews}
          hint="pessoas conheceram seus eventos"
          tone="blue"
        />
        <Metric
          icon={<CalendarDays size={18} />}
          label="Publicados"
          value={publishedCount}
          hint="eventos ativos na agenda"
          tone="gold"
        />
        <Metric
          icon={<Clock3 size={18} />}
          label="Em análise"
          value={submittedCount}
          hint="aguardando a equipe Tanager"
          tone="purple"
        />
      </div>

      <section className="content-section promoter-event-section">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Desempenho</p>
            <h2>Visão geral dos eventos</h2>
          </div>
          <span className="privacy-pill">
            <ShieldCheck size={14} /> Dados anônimos
          </span>
        </div>

        {eventList.length ? (
          <div className="promoter-event-list">
            {eventList.map((event) => (
              <PromoterEventRow key={event.id} event={event} />
            ))}
          </div>
        ) : (
          <EmptyState
            icon={<FilePlus2 size={23} />}
            title="Seu primeiro evento começa aqui"
            description="Envie uma proposta para a equipe Tanager analisar e publicar na agenda."
            action={
              <Link className="button button-primary" to="/promotor/eventos/novo">
                Cadastrar evento
              </Link>
            }
          />
        )}
      </section>

      <div className="promoter-tip">
        <span>✦</span>
        <p>
          <strong>Uma dica:</strong> informações de acessibilidade claras ajudam mais pessoas a
          escolher seu evento e planejar a visita.
        </p>
        <Link to="/promotor/eventos/novo">
          Cadastrar um evento <ArrowRight size={14} />
        </Link>
      </div>
    </>
  )
}

interface MetricProps {
  icon: ReactNode
  label: string
  value: string
  hint: string
  tone: string
}

function Metric({ icon, label, value, hint, tone }: MetricProps) {
  return (
    <div className="metric-card">
      <span className={`metric-icon metric-${tone}`}>{icon}</span>
      <span className="metric-label">{label}</span>
      <strong>{value}</strong>
      <small>{hint}</small>
    </div>
  )
}

function PromoterEventRow({ event }: { event: EventItem }) {
  return (
    <article className="promoter-event-row">
      <img src={event.image} alt="" />

      <div className="promoter-event-info">
        <span className="event-date-line">
          <CalendarDays size={13} />
          {format(parseISO(event.date), "d 'de' MMMM", { locale: ptBR })} · {event.time}
        </span>
        <h3>{event.title}</h3>
        <p>
          <MapPin size={13} />
          {event.venue} · {event.category}
        </p>
        <span className={`moderation-status status-${event.status}`}>
          {event.status === 'approved' ? (
            <>
              <CheckCircle2 size={13} /> Publicado
            </>
          ) : event.status === 'rejected' ? (
            <>
              <X size={13} /> Recusado
            </>
          ) : (
            <>
              <Clock3 size={13} /> Em análise
            </>
          )}
        </span>
        {event.status === 'rejected' && event.rejectionReason && (
          <p className="promoter-rejection-reason">
            Motivo da recusa: {event.rejectionReason}
          </p>
        )}
      </div>

      <div className="promoter-row-stats">
        <span>
          <Users size={15} />
          {event.confirmations}
        </span>
        <span>
          <Eye size={15} />
          {event.views.toLocaleString('pt-BR')}
        </span>
      </div>

      {event.status === 'rejected' && (
      <Link className="promoter-edit-link" to={`/promotor/eventos/${event.id}/editar`}>
      Editar e reenviar
      </Link>
      )}
      <Link
        className="icon-button promoter-row-link"
        to={`/promotor/eventos/${event.id}`}
        aria-label={`Ver relatório de ${event.title}`}
      >
        <ArrowRight size={17} />
      </Link>
    </article>
  )
}

interface AnalyticsPageProps {
  event: EventItem
  events: EventItem[]
}

function AnalyticsPage({ event, events }: AnalyticsPageProps) {
  const navigate = useNavigate()
  const [analytics, setAnalytics] = useState<EventAnalytics | null>(null)
  const [loadedAt, setLoadedAt] = useState<Date | null>(null)
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    let active = true

    setAnalytics(null)
    setLoadError('')

    api
      .eventAnalytics(event.id)
      .then((response) => {
        if (active) {
          setAnalytics(response)
        setLoadedAt(new Date())
        }
      })
      .catch((cause: unknown) => {
        if (active) {
          setLoadError(
            cause instanceof ApiError ? cause.message : 'Não foi possível carregar os dados.',
          )
        }
      })

    return () => {
      active = false
    }
  }, [event.id])

  const views = analytics?.views ?? event.views
  const confirmations = analytics?.confirmations ?? event.confirmations
  const ages = (analytics?.ageBuckets ?? []).map((bucket) => ({
    label: bucket.label,
    value: Math.round(bucket.share),
  }))
  const sources = analytics?.sources ?? []
  const maxAge = Math.max(...ages.map((item) => item.value), 1)
  const conversionRate = analytics
    ? `${Math.round(analytics.conversionRate)}%`
    : views
      ? `${Math.round((confirmations / views) * 100)}%`
      : '0%'
  const ratingCount = analytics?.ratingCount ?? 0
  const ratingValue = ratingCount ? `${analytics?.averageRating.toFixed(1)} / 5` : '—'
  const ratingHint = ratingCount
    ? `${ratingCount} ${ratingCount === 1 ? 'avaliação' : 'avaliações'}`
    : 'sem avaliações ainda'
  const sourcePalette = ['#b9030f', '#e28b77', '#efc788', '#6d8ea6', '#9b8ab0']
  const hasSources = sources.some((item) => item.share > 0)
  let cursor = 0
  const donutStops = sources.map((item, index) => {
    const start = cursor
    cursor += item.share
    return `${sourcePalette[index % sourcePalette.length]} ${start}% ${cursor}%`
  })
  const donutBackground = hasSources
    ? `conic-gradient(${donutStops.join(', ')})`
    : '#f1e9e5'

  const sourceLabel = (source: string) => {
    const labels: Record<string, string> = {
      DIRECT: 'Acesso direto',
      SEARCH: 'Busca',
      MAP: 'Mapa',
    }

    return labels[source] ?? source
  }

  return (
    <>
      <Link to="/promotor" className="back-link">
        <ArrowLeft size={16} /> Visão geral
      </Link>

      <PageTitle
        eyebrow="Relatório de público"
        title={event.title}
        description={`${event.venue} · ${format(parseISO(event.date), "d 'de' MMMM 'de' yyyy", {
          locale: ptBR,
        })}`}
        action={
          <span className="privacy-pill">
            <ShieldCheck size={14} /> Dados anônimos
          </span>
        }
      />

      <div className="analytics-select-row">
        <label>
          Ver relatório de
          <select
            value={event.id}
            onChange={(e) => navigate(`/promotor/eventos/${e.target.value}`)}
          >
            {events.map((item) => (
              <option key={item.id} value={item.id}>
                {item.title}
              </option>
            ))}
          </select>
        </label>
        <span>
      {loadError ||
        (loadedAt
          ? `Atualizado às ${format(loadedAt, 'HH:mm')} · dados agregados`
          : 'Carregando dados agregados…')}
    </span>
      </div>

      <div className="metric-grid analytics-metrics">
        <Metric
          icon={<Users size={18} />}
          label="Confirmaram presença"
          value={confirmations.toLocaleString('pt-BR')}
          hint="pessoas interessadas no evento"
          tone="red"
        />
        <Metric
          icon={<Eye size={18} />}
          label="Visitas na página"
          value={views.toLocaleString('pt-BR')}
          hint="visualizações até agora"
          tone="blue"
        />
        <Metric
          icon={<MousePointer2 size={18} />}
          label="Conversão"
          value={conversionRate}
          hint="visitas que viraram interesse"
          tone="gold"
        />
        <Metric
          icon={<Star size={18} />}
          label="Avaliação média"
          value={ratingValue}
          hint={ratingHint}
          tone="purple"
        />
      </div>

      <div className="analytics-panels">
        <section className="analytics-card panel">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Quem se interessa</p>
              <h2>Faixa etária do público</h2>
            </div>
            <span className="chart-unit">Percentual</span>
          </div>

          {ages.length ? (
            <div className="bar-chart">
              {ages.map((item) => (
                <div key={item.label} className="bar-chart-column">
                  <strong>{item.value}%</strong>
                  <div className="bar-track">
                    <i style={{ height: `${Math.max((item.value / maxAge) * 100, 4)}%` }} />
                  </div>
                  <span>{item.label}</span>
                </div>
              ))}
            </div>
          ) : (
            <p className="chart-caption">Ainda não há dados demográficos suficientes.</p>
          )}

          <p className="chart-caption">
            Dados agregados com base na faixa etária informada por interessados.
          </p>
        </section>

        <section className="analytics-card panel">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Descoberta</p>
              <h2>Como chegaram até aqui</h2>
            </div>
          </div>

          <div className="source-chart">
            <div className="donut-chart" style={{ background: donutBackground }}>
              <div>
                <strong>{views.toLocaleString('pt-BR')}</strong>
                <span>visitas</span>
              </div>
            </div>

            <div className="source-legend">
              {sources.length ? (
                sources.map((item, index) => (
                  <span key={item.source}>
                    <i style={{ background: sourcePalette[index % sourcePalette.length] }} />
                    {sourceLabel(item.source)} <strong>{Math.round(item.share)}%</strong>
                  </span>
                ))
              ) : (
                <span>Sem visitas registradas ainda.</span>
              )}
            </div>
          </div>

          <p className="chart-caption">Origem das visitas no período atual.</p>
        </section>
      </div>

      <div className="privacy-note">
        <ShieldCheck size={20} />
        <div>
          <strong>Privacidade protegida</strong>
          <p>
            Os dados são mostrados apenas em totais e estimativas. Nenhum nome, e-mail ou informação
            que identifique alguém aparece neste relatório.
          </p>
        </div>
      </div>
    </>
  )
}

type PriceType = 'FREE' | 'PAID' | 'DONATION'

export function NewEventPage() {
  const { saveEvent, updateEvent, user, categoryOptions, tagOptions } = useTanager()
  const navigate = useNavigate()
  const { id: editingId } = useParams()
 const isEditing = Boolean(editingId)
 const [title, setTitle] = useState('')
  const [category, setCategory] = useState('')
  const [date, setDate] = useState('')
  const [time, setTime] = useState('18:00')
  const [endTime, setEndTime] = useState('21:00')
  const [venue, setVenue] = useState('')
  const [address, setAddress] = useState('')
  const [neighborhood, setNeighborhood] = useState('Centro')
  const [description, setDescription] = useState('')
  const [priceType, setPriceType] = useState<PriceType>('FREE')
  const [amount, setAmount] = useState('')
  const [image, setImage] = useState('')
  const [uploading, setUploading] = useState(false)
  const [uploadError, setUploadError] = useState('')
  const [tags, setTags] = useState<AccessTag[]>([])
  const [partners, setPartners] = useState('')
  const [latitude, setLatitude] = useState(CARAGUATUBA_CENTER[0])
  const [longitude, setLongitude] = useState(CARAGUATUBA_CENTER[1])
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
 const [geocoding, setGeocoding] = useState(false)
 const [geocodeStatus, setGeocodeStatus] = useState('')
 const [geocodeError, setGeocodeError] = useState('')
 const [loadingEvent, setLoadingEvent] = useState(isEditing)
 const [loadError, setLoadError] = useState('')
 const [rejectionReason, setRejectionReason] = useState('')
 const geocodeSequence = useRef(0)
 const geocodeTimer = useRef<number | null>(null)

  useEffect(() => {
    if (!category && categoryOptions.length) {
      setCategory(categoryOptions[0].name)
    }
  }, [category, categoryOptions])

 useEffect(() => {
 if (!editingId) {
 return
 }

 let active = true

 setLoadingEvent(true)
 setLoadError('')
 setRejectionReason('')

 api.event(editingId)
 .then((detail) => {
 if (!active) {
 return
 }

 if (detail.status !== 'REJECTED') {
 setLoadError('Apenas eventos recusados podem ser editados e reenviados.')
 return
 }

 const start = localMoment(detail.startsAt)
 const end = localMoment(detail.endsAt)

 setTitle(detail.title)
 setCategory(detail.categoryName)
 setDate(start.date)
 setTime(start.time)
 setEndTime(end.time)
 setVenue(detail.venueName)
 setAddress(detail.address)
 setNeighborhood(detail.neighborhood)
 setDescription(detail.description)
 setPriceType(detail.priceType)
 setAmount(detail.priceCents ? (detail.priceCents / 100).toFixed(2).replace('.', ',') : '')
 setImage(detail.coverImageUrl ?? '')
 setTags(detail.accessibilityTags.map((tag) => tag.label as AccessTag))
 setPartners(detail.partners.map((partner) => partner.name).join(', '))
 setLatitude(detail.latitude)
 setLongitude(detail.longitude)
 setRejectionReason(detail.rejectionReason ?? '')
 })
 .catch((cause: unknown) => {
 if (active) {
 setLoadError(
 cause instanceof Error ? cause.message : 'Não foi possível carregar o evento.',
 )
 }
 })
 .finally(() => {
 if (active) {
 setLoadingEvent(false)
 }
 })

 return () => {
 active = false
 }
 }, [editingId])

  useEffect(() => () => {
 if (geocodeTimer.current !== null) {
 window.clearTimeout(geocodeTimer.current)
 }
 }, [])

 const handleMapSelect = useCallback((lat: number, lng: number) => {
 setGeocodeError('')
 setGeocodeStatus('Buscando endereço…')
 setGeocoding(true)

 const sequence = ++geocodeSequence.current

 if (geocodeTimer.current !== null) {
 window.clearTimeout(geocodeTimer.current)
 }

 geocodeTimer.current = window.setTimeout(() => {
 api.reverseGeocode(lat, lng)
 .then((result) => {
 if (sequence !== geocodeSequence.current) {
 return
 }

 if (result.address) {
 setAddress(result.address)
 }

 if (result.neighborhood) {
 setNeighborhood(result.neighborhood)
 }

 const summary = result.displayName
 || [result.address, result.neighborhood].filter(Boolean).join(' - ')

 setGeocodeStatus(summary ? `Endereço identificado: ${summary}` : 'Endereço identificado.')
 })
 .catch((cause: unknown) => {
 if (sequence !== geocodeSequence.current) {
 return
 }

 setGeocodeStatus('')
 setGeocodeError(
 cause instanceof ApiError
 ? cause.message
 : 'Não foi possível identificar o endereço neste ponto.',
 )
 })
 .finally(() => {
 if (sequence === geocodeSequence.current) {
 setGeocoding(false)
 }
 })
 }, 400)
    setLatitude(lat)
    setLongitude(lng)
  }, [])

  const toggleTag = (tag: AccessTag) => {
    setTags((current) =>
      current.includes(tag)
        ? current.filter((item) => item !== tag)
        : [...current, tag],
    )
  }

  const handleImageUpload = async (input: ChangeEvent<HTMLInputElement>) => {
    const file = input.target.files?.[0]

    if (!file) {
      return
    }

    setUploadError('')
    setUploading(true)

    try {
      const media = await api.uploadMedia(file)
      setImage(media.url)
    } catch (cause) {
      setUploadError(
        cause instanceof ApiError ? cause.message : 'Não foi possível enviar a imagem.',
      )
    } finally {
      setUploading(false)
      input.target.value = ''
    }
  }

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    setError('')

    if (!image) {
      setError('Envie uma imagem de capa para o evento.')
      return
    }

    const categoryOption = categoryOptions.find((item) => item.name === category)

    if (!categoryOption) {
      setError('Escolha uma categoria válida.')
      return
    }

    if (!date || !time || !endTime) {
      setError('Informe a data e os horários do evento.')
      return
    }

    const startsAt = new Date(`${date}T${time}:00-03:00`)
    const endDate = endTime <= time
      ? new Date(new Date(`${date}T12:00:00Z`).getTime() + 86_400_000)
          .toISOString()
          .slice(0, 10)
      : date
    const endsAt = new Date(`${endDate}T${endTime}:00-03:00`)

    if (Number.isNaN(startsAt.getTime()) || Number.isNaN(endsAt.getTime())) {
      setError('Data ou horário inválido.')
      return
    }

    if (startsAt <= new Date()) {
      setError('Escolha uma data e horário futuros para o evento.')
      return
    }

    if (endsAt <= startsAt) {
      setError('O término precisa ser depois do início.')
      return
    }

    let priceCents: number | null = null
    let priceLabel = 'Gratuito'

    if (priceType === 'PAID') {
      const normalized = Number(amount.replace(',', '.'))

      if (!Number.isFinite(normalized) || normalized <= 0) {
        setError('Informe um valor válido para o ingresso.')
        return
      }

      priceCents = Math.round(normalized * 100)
      priceLabel = normalized.toLocaleString('pt-BR', {
        style: 'currency',
        currency: 'BRL',
      })
    } else if (priceType === 'DONATION') {
      priceLabel = 'Contribuição voluntária'
    }

    const partnerList = partners
      .split(',')
      .map((name) => name.trim())
      .filter(Boolean)
      .map((name) => ({
        name,
        category: '',
        detail: '',
        distance: '',
      }))

    const payload: CreateEventInput = {
      title: title.trim(),
      description: description.trim(),
      categorySlug: categoryOption.slug,
      venue: {
        name: venue.trim(),
        address: address.trim() || venue.trim(),
        neighborhood: neighborhood.trim(),
        latitude,
        longitude,
      },
      startsAt: startsAt.toISOString(),
      endsAt: endsAt.toISOString(),
      priceType,
      priceCents,
      priceLabel,
      coverImageUrl: image.trim() || null,
      organizerName: user?.name ?? 'Organização do evento',
      accessibilityTagSlugs: tagOptions
        .filter((tag) => tags.includes(tag.label as AccessTag))
        .map((tag) => tag.slug),
      partners: partnerList,
    }

    setSubmitting(true)

    try {
      if (editingId) {
 await updateEvent(editingId, payload)
 } else {
 await saveEvent(payload)
 }
      navigate('/promotor')
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Não foi possível enviar o evento.')
    } finally {
      setSubmitting(false)
 }
 }

 if (loadingEvent) {
 return (
 <>
 <Link to="/promotor" className="back-link">
 <ArrowLeft size={16} /> Voltar ao painel
 </Link>
 <EmptyState
 title="Carregando evento…"
 description="Estamos buscando os dados enviados para você ajustar com calma."
 />
 </>
 )
 }

 if (loadError) {
 return (
 <>
 <Link to="/promotor" className="back-link">
 <ArrowLeft size={16} /> Voltar ao painel
 </Link>
 <EmptyState
 title="Não foi possível editar este evento"
 description={loadError}
 action={
 <Link to="/promotor" className="button button-primary">
 Voltar ao painel
 </Link>
 }
 />
 </>
 )
 }

  return (
    <>
      <Link to="/promotor" className="back-link">
        <ArrowLeft size={16} /> Voltar ao painel
      </Link>

      <PageTitle
        eyebrow={isEditing ? 'Editar evento' : 'Novo evento'}
        title={isEditing ? 'Ajuste seu evento e reenvie para análise.' : 'Conte pra cidade o que vai acontecer.'}
        description={isEditing ? 'Corrija os pontos indicados pela moderação. Ao reenviar, o evento volta para a fila de análise.' : 'Preencha os detalhes. A equipe Tanager revisará as informações antes de publicar.'}
      />

      <form className="event-form" onSubmit={submit}>
 {isEditing && rejectionReason && (
 <p className="form-wide promoter-rejection-reason">
 Motivo da recusa: {rejectionReason}
 </p>
 )}
        <section className="form-section panel">
          <div className="form-section-title">
            <span>01</span>
            <div>
              <h2>O essencial</h2>
              <p>As informações que ajudam as pessoas a encontrar seu evento.</p>
            </div>
          </div>

          <div className="form-grid">
            <label className="form-wide">
              Nome do evento
              <input
                required
                maxLength={80}
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Ex.: Festival de música à beira-mar"
              />
              <small>Escolha um nome claro e fácil de encontrar.</small>
            </label>

            <label>
              Categoria
              <select
                required
                value={category}
                onChange={(e) => setCategory(e.target.value)}
              >
                {categoryOptions.map((item) => (
                  <option key={item.id} value={item.name}>
                    {item.name}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Tipo de entrada
              <select
                value={priceType}
                onChange={(e) => setPriceType(e.target.value as PriceType)}
              >
                <option value="FREE">Gratuito</option>
                <option value="PAID">Pago</option>
                <option value="DONATION">Contribuição voluntária</option>
              </select>
            </label>

            {priceType === 'PAID' && (
              <label>
                Valor (R$)
                <input
                  required
                  inputMode="decimal"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  placeholder="Ex.: 20,00"
                />
              </label>
            )}

            <label className="form-wide">
              Descrição
              <textarea
                required
                minLength={20}
                maxLength={700}
                rows={4}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Conte o que torna esse encontro especial…"
              />
              <small>{description.length}/700 caracteres</small>
            </label>
          </div>
        </section>

        <section className="form-section panel">
          <div className="form-section-title">
            <span>02</span>
            <div>
              <h2>Quando e onde</h2>
              <p>Ajude todo mundo a chegar e se programar.</p>
            </div>
          </div>

          <div className="form-grid">
            <label>
              Data
              <input
                required
                type="date"
                min={todayInZone()}
                value={date}
                onChange={(e) => setDate(e.target.value)}
              />
            </label>

            <label>
              Local do evento
              <input
                required
                value={venue}
                onChange={(e) => setVenue(e.target.value)}
                placeholder="Nome do espaço ou praça"
              />
            </label>

            <label>
              Horário de início
              <input
                required
                type="time"
                value={time}
                onChange={(e) => setTime(e.target.value)}
              />
            </label>

            <label>
              Horário de término
              <input
                required
                type="time"
                value={endTime}
                onChange={(e) => setEndTime(e.target.value)}
              />
            </label>

            <label className="form-wide">
              Endereço
              <input
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                placeholder="Rua, número e referência"
              />
            </label>

            <label>
              Bairro
              <input
                required
                value={neighborhood}
                onChange={(e) => setNeighborhood(e.target.value)}
                placeholder="Ex.: Centro"
              />
            </label>
          </div>

          <div className="map-picker" aria-busy={geocoding}>
            <MapContainer
              center={[latitude, longitude]}
              zoom={16}
              style={{ height: '300px', width: '100%' }}
                           zoomControl={false}
            >
              <MapPicker onSelect={handleMapSelect} />
              <TileLayer
 url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
 attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
 />
              <Marker position={[latitude, longitude]} icon={eventMarkerIcon} />
            </MapContainer>

 {(geocodeStatus || geocodeError) && (
 <p className={`map-geocode-status${geocodeError ? ' is-error' : ''}`} aria-live="polite">
 {geocodeError || geocodeStatus}
 </p>
 )}

            <div className="map-coords">
              <span>
                <MapPin size={14} />
              </span>
              <span>
                {latitude.toFixed(4)}, {longitude.toFixed(4)}
              </span>
            </div>
          </div>
        </section>

        <section className="form-section panel">
          <div className="form-section-title">
            <span>03</span>
            <div>
              <h2>Inclusão e imagem</h2>
              <p>
                Marque apenas os recursos disponíveis no local. Isso ajuda o público a escolher com
                confiança.
              </p>
            </div>
          </div>

          <div className="form-grid">
            <div className="form-wide cover-upload">
   <span className="cover-upload-label">Imagem de capa</span>
   <label className="cover-upload-control">
    <ImagePlus size={20} />
    <span>
     <strong>{uploading ? 'Enviando imagem…' : image ? 'Trocar imagem' : 'Escolher imagem'}</strong>
     <small>JPG, PNG, WebP ou AVIF · até 8 MB</small>
    </span>
    <input
     type="file"
     accept="image/jpeg,image/png,image/webp,image/avif"
     onChange={handleImageUpload}
     disabled={uploading}
     aria-label="Selecionar imagem de capa"
    />
   </label>
  </div>

          {uploadError && <p className="form-error form-wide">{uploadError}</p>}

          {image && (
            <img
              className="event-form-preview"
              src={mediaUrl(image)}
              alt="Prévia da imagem do evento"
            />
          )}

          <fieldset className="form-wide access-fieldset">
              <legend>Recursos de acessibilidade confirmados</legend>
              <div className="tag-checkbox-grid">
                {tagOptions.map((tag) => {
                  const label = tag.label as AccessTag

                  return (
                    <label
                      key={tag.slug}
                      className={`tag-checkbox${tags.includes(label) ? ' checked' : ''}`}
                    >
                      <input
                        type="checkbox"
                        checked={tags.includes(label)}
                        onChange={() => toggleTag(label)}
                      />
                      <span>{tag.label}</span>
                    </label>
                  )
                })}
              </div>
              <small>Ao publicar, você confirma que esses recursos estarão disponíveis no evento.</small>
            </fieldset>

            <label className="form-wide">
              Comércios parceiros próximos
              <input
                value={partners}
                onChange={(e) => setPartners(e.target.value)}
                placeholder="Separe os nomes por vírgulas"
              />
              <small>Ex.: Café Caiçara, Empório local</small>
            </label>
          </div>
        </section>

        {error && <p className="form-error form-submit-error">{error}</p>}

        <div className="form-submit-row">
          <p>
            <ShieldCheck size={16} /> Seu evento será publicado após aprovação administrativa.
          </p>
          <button className="button button-primary" disabled={submitting || geocoding}>
            {geocoding
 ? 'Localizando endereço…'
 : submitting
 ? 'Enviando…'
 : isEditing
 ? 'Reenviar para análise'
 : 'Enviar para análise'}{' '}
 <ArrowRight size={16} />
          </button>
        </div>
      </form>
    </>
  )
}