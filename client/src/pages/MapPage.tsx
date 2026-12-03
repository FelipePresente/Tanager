import { useEffect, useMemo, useState } from 'react'
import { ArrowRight, MapPin } from 'lucide-react'
import { Link } from 'react-router-dom'
import { format, parseISO } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { api, toEventItem, todayInZone } from '../api/client'
import { useTanager } from '../hooks/useTanager'
import { AccessPills, PageTitle } from '../components/UI'
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import { CARAGUATUBA_CENTER, eventMarkerIcon, safeLatLng } from '../constants/map'
import type { EventItem } from '../types'

interface MapCenterProps {
  selectedEvent: EventItem | null
}

interface MapBoundsProps {
 events: EventItem[]
}

function MapBounds({ events }: MapBoundsProps) {
 const map = useMap()

 useEffect(() => {
 if (!events.length) {
 return
 }

 map.fitBounds(
 events.map((event) => [event.latitude, event.longitude] as [number, number]),
 { padding: [36, 36], maxZoom: 14 }
 )
 }, [events, map])

 return null
}

function MapCenter({ selectedEvent }: MapCenterProps) {
  const map = useMap()

  useEffect(() => {
    if (!selectedEvent) {
      return
    }

    map.flyTo(safeLatLng(selectedEvent.latitude, selectedEvent.longitude), 18, {
      duration: 1.8,
    })
  }, [selectedEvent, map])

  return null
}

export default function MapPage() {
  const { events } = useTanager()
  const [freshEvents, setFreshEvents] = useState<EventItem[] | null>(null)
  const [selectedId, setSelectedId] = useState('')

  const contextEvents = useMemo(() => {
    return events.filter(
      (event) => event.status === 'approved' && event.date >= todayInZone(),
    )
  }, [events])

  const mapEvents = freshEvents ?? contextEvents

  const mapEventsWithCoords = useMemo(() => {
    return mapEvents.filter(
      (event) =>
        typeof event.latitude === 'number' &&
        typeof event.longitude === 'number' &&
        Number.isFinite(event.latitude) &&
        Number.isFinite(event.longitude),
    )
  }, [mapEvents])

  const selected = mapEventsWithCoords.find((event) => event.id === selectedId) ?? null

  useEffect(() => {
    let active = true

    const load = () => {
      api
        .events({ from: todayInZone(), size: 100, sort: 'startsAt', direction: 'asc' })
        .then((response) => {
          if (active) {
            setFreshEvents(response.content.map(toEventItem))
          }
        })
        .catch(() => undefined)
    }

    load()

    const refresh = () => load()

    window.addEventListener('focus', refresh)

    return () => {
      active = false
      window.removeEventListener('focus', refresh)
    }
  }, [])

  return (
    <>
      <PageTitle
        eyebrow="No mapa"
        title="Encontre seu caminho."
        description="Eventos e lugares especiais, espalhados pela nossa cidade."
      />

      <div className="map-layout">
        <div className="map-canvas">
          <MapContainer
            center={CARAGUATUBA_CENTER}
            zoom={13}
            style={{ height: '100%', width: '100%' }}
            attributionControl={false}
            zoomControl={false}
          >
            <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
            <MapBounds events={mapEventsWithCoords} />
 <MapCenter selectedEvent={selected} />

            {mapEventsWithCoords.map((event) => (
              <Marker
                key={event.id}
                position={[event.latitude, event.longitude]}
                icon={eventMarkerIcon}
                eventHandlers={{
                  click: () => setSelectedId(event.id),
                }}
              >
                <Popup>
                  <strong>{event.title}</strong>
                  <br />
                  {event.venue} — {event.neighborhood}
                </Popup>
              </Marker>
            ))}
          </MapContainer>
        </div>

        <aside className="map-side panel">
          <div className="map-side-head">
            <div>
              <p className="eyebrow">Perto de você</p>
              <h2>Na cidade</h2>
              <span>{mapEventsWithCoords.length} eventos no mapa</span>
            </div>
            <span className="map-side-pin">
              <MapPin size={19} />
            </span>
          </div>

          <div className="map-event-list">
            {mapEventsWithCoords.map((event, index) => (
              <button
                key={event.id}
                className={`map-event-row${selected?.id === event.id ? ' selected' : ''}`}
                onClick={() => setSelectedId(event.id)}
              >
                <span className="map-event-index">{index + 1}</span>
                <span className="map-event-info">
                  <strong>{event.title}</strong>
                  <small>
                    {event.venue} ·{' '}
                    {format(parseISO(event.date), 'd MMM', { locale: ptBR })},{' '}
                    {event.time}
                  </small>
                  <AccessPills tags={event.tags} limit={1} />
                </span>
                <ArrowRight size={15} />
              </button>
            ))}
          </div>

          {selected && (
            <Link
              className="button button-primary map-details-link"
              to={`/eventos/${selected.id}?origem=mapa`}
            >
              Ver detalhes do evento <ArrowRight size={16} />
            </Link>
          )}
        </aside>
      </div>
    </>
  )
}
