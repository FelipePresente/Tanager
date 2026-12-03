import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import {
  api,
  ApiError,
  toEventItem,
  todayInZone,
  toUser,
  type AccessibilityTag,
  type Category,
  type CreateEventInput,
  type EventSummary,
} from '../api/client'
import type { AccessTag, EventItem, TanagerUser } from '../types'

interface TanagerContextValue {
  events: EventItem[]
  eventCategories: string[]
  categoryOptions: Category[]
  accessTags: AccessTag[]
  tagOptions: AccessibilityTag[]
  attendanceIds: string[]
  ratings: Record<string, number>
  user: TanagerUser | null
  loading: boolean
  error: string
  clearError: () => void
  refresh: () => Promise<void>
  refreshCatalogs: () => Promise<void>
  toggleAttendance: (id: string) => Promise<void>
  rateEvent: (id: string, rating: number) => Promise<void>
  saveEvent: (input: CreateEventInput) => Promise<EventItem>
 updateEvent: (id: string, input: CreateEventInput) => Promise<EventItem>
  addCategory: (name: string) => Promise<void>
  removeCategory: (name: string) => Promise<void>
  signIn: (email: string, password: string) => Promise<TanagerUser>
  signUp: (input: {
    name: string
    email: string
    password: string
    birthDate: string
    role: 'consumer' | 'promoter'
  }) => Promise<TanagerUser>
  signOut: () => Promise<void>
  updateProfile: (name: string) => Promise<TanagerUser>
  changePassword: (currentPassword: string, newPassword: string) => Promise<void>
}

const TanagerContext = createContext<TanagerContextValue | null>(null)

function messageOf(error: unknown): string {
  if (error instanceof ApiError) {
    return error.message
  }

  if (error instanceof Error) {
    return error.message
  }

  return 'Não foi possível concluir a operação.'
}



function shiftDate(date: string, days: number): string {
  const value = new Date(`${date}T12:00:00Z`)
  value.setUTCDate(value.getUTCDate() + days)

  return value.toISOString().slice(0, 10)
}

function dedupe(items: EventItem[]): EventItem[] {
  const byId = new Map<string, EventItem>()

  for (const item of items) {
    byId.set(item.id, item)
  }

  return [...byId.values()]
}

async function loadVisibleEvents(currentUser: TanagerUser | null): Promise<EventItem[]> {
  const today = todayInZone()
  const [upcoming, past] = await Promise.all([
    api.events({ from: today, size: 48, sort: 'startsAt', direction: 'asc' }),
    api.events({ to: shiftDate(today, -1), size: 24, sort: 'startsAt', direction: 'desc' }),
  ])

  const publicEvents = [...upcoming.content, ...past.content]
  let ownEvents: EventSummary[] = []

  if (currentUser && currentUser.role !== 'consumer') {
    const own = await api.promoterEvents({ size: 48 })
    ownEvents = own.content
  }

  return dedupe([...publicEvents, ...ownEvents].map(toEventItem)).sort(
    (a, b) => a.date.localeCompare(b.date) || a.time.localeCompare(b.time),
  )
}

async function includeAttendedEvents(
  items: EventItem[],
  attendance: string[],
): Promise<EventItem[]> {
  const missing = attendance.filter((id) => !items.some((event) => event.id === id))

  if (!missing.length) {
    return items
  }

  const details = await Promise.all(
    missing.map((id) =>
      api
        .event(id)
        .then((event) => toEventItem(event))
        .catch(() => null),
    ),
  )

  return dedupe([...items, ...details.filter((event): event is EventItem => event !== null)])
}

export function TanagerProvider({ children }: { children: ReactNode }) {
  const [events, setEvents] = useState<EventItem[]>([])
  const [categoryOptions, setCategoryOptions] = useState<Category[]>([])
  const [tagOptions, setTagOptions] = useState<AccessibilityTag[]>([])
  const [attendanceIds, setAttendanceIds] = useState<string[]>([])
  const [ratings, setRatings] = useState<Record<string, number>>({})
  const [user, setUser] = useState<TanagerUser | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const clearError = useCallback(() => setError(''), [])

  const refreshCatalogs = useCallback(async () => {
    const [categories, tags] = await Promise.all([api.categories(), api.accessibilityTags()])

    setCategoryOptions(categories)
    setTagOptions(tags)
  }, [])

  const refresh = useCallback(async () => {
    setEvents(await loadVisibleEvents(user))
  }, [user])

  useEffect(() => {
    let active = true

    const bootstrap = async () => {
      try {
        const [backendUser, categories, tags] = await Promise.all([
          api.me().catch((cause: unknown) => {
            if (cause instanceof ApiError && cause.status === 401) {
              return null
            }

            throw cause
          }),
          api.categories(),
          api.accessibilityTags(),
        ])

        if (!active) {
          return
        }

        const currentUser = backendUser ? toUser(backendUser) : null

        setUser(currentUser)
        setCategoryOptions(categories)
        setTagOptions(tags)

        let attendance: string[] = []

        if (currentUser) {
          const [attendanceResponse, myRatings] = await Promise.all([
            api.myAttendance(),
            api.myRatings(),
          ])

          if (!active) {
            return
          }

          attendance = attendanceResponse
          setAttendanceIds(attendance)
          setRatings(
            Object.fromEntries(myRatings.map((rating) => [rating.eventId, rating.rating])),
          )
        }

        const visible = await includeAttendedEvents(
          await loadVisibleEvents(currentUser),
          attendance,
        )

        if (active) {
          setEvents(visible)
        }
      } catch (cause) {
        if (active) {
          setError(messageOf(cause))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    void bootstrap()

    return () => {
      active = false
    }
  }, [])

  const toggleAttendance = useCallback(
    async (id: string) => {
      if (!user) {
        setError('Entre na sua conta para confirmar presença.')
        return
      }

      const attending = attendanceIds.includes(id)

      try {
        if (attending) {
          await api.cancelAttendance(id)
        } else {
          await api.confirmAttendance(id)
        }

        setAttendanceIds((current) =>
          attending ? current.filter((eventId) => eventId !== id) : [...current, id],
        )
        setEvents((current) =>
          current.map((event) =>
            event.id === id
              ? {
                  ...event,
                  confirmations: Math.max(
                    0,
                    event.confirmations + (attending ? -1 : 1),
                  ),
                }
              : event,
          ),
        )
        setError('')
      } catch (cause) {
        setError(messageOf(cause))
      }
    },
    [attendanceIds, user],
  )

  const rateEvent = useCallback(
    async (id: string, rating: number) => {
      if (!user) {
        setError('Entre na sua conta para avaliar este evento.')
        return
      }

      try {
        await api.rateEvent(id, rating)
        setRatings((current) => ({ ...current, [id]: rating }))
        setError('')
      } catch (cause) {
        setError(messageOf(cause))
      }
    },
    [user],
  )

  const saveEvent = useCallback(
    async (input: CreateEventInput) => {
      const created = toEventItem(await api.createEvent(input))

      setEvents((current) => dedupe([created, ...current]))
      setError('')

      return created
    },
    [],
  )

  const updateEvent = useCallback(
 async (id: string, input: CreateEventInput) => {
 const updated = toEventItem(await api.updateEvent(id, input))

 setEvents((current) => dedupe(current.map((item) => (item.id === id ? updated : item))))
 setError('')

 return updated
 },
 [],
 )

 const addCategory = useCallback(async (name: string) => {
    await api.createCategory(name)
    await refreshCatalogs()
  }, [refreshCatalogs])

  const removeCategory = useCallback(
    async (name: string) => {
      const category = categoryOptions.find((item) => item.name === name)

      if (!category) {
        throw new ApiError('Categoria não encontrada.')
      }

      await api.deleteCategory(category.id)
      await refreshCatalogs()
    },
    [categoryOptions, refreshCatalogs],
  )

  const afterAuthentication = useCallback(async (nextUser: TanagerUser) => {
    setUser(nextUser)
    const [attendance, myRatings, baseEvents] = await Promise.all([
      api.myAttendance(),
      api.myRatings(),
      loadVisibleEvents(nextUser),
    ])

    setAttendanceIds(attendance)
    setRatings(Object.fromEntries(myRatings.map((rating) => [rating.eventId, rating.rating])))
    setEvents(await includeAttendedEvents(baseEvents, attendance))
    setError('')
  }, [])

  const signIn = useCallback(
    async (email: string, password: string) => {
      const response = await api.login(email, password)
      const next = toUser(response.user)

      await afterAuthentication(next)

      return next
    },
    [afterAuthentication],
  )

  const signUp = useCallback(
    async (input: {
      name: string
      email: string
      password: string
      birthDate: string
      role: 'consumer' | 'promoter'
    }) => {
      const response = await api.register({
        ...input,
        role: input.role === 'promoter' ? 'PROMOTER' : 'CONSUMER',
      })
      const next = toUser(response.user)

      await afterAuthentication(next)

      return next
    },
    [afterAuthentication],
  )

  const signOut = useCallback(async () => {
    try {
      await api.logout()
    } catch {
         }

    setUser(null)
    setAttendanceIds([])
    setRatings({})

    try {
      setEvents(await loadVisibleEvents(null))
    } catch (cause) {
      setError(messageOf(cause))
    }
  }, [])

  const updateProfile = useCallback(async (name: string) => {
    const updated = toUser(await api.updateProfile({ name }))

    setUser(updated)

    return updated
  }, [])

  const changePassword = useCallback(async (currentPassword: string, newPassword: string) => {
    await api.changePassword({ currentPassword, newPassword })
  }, [])

  const eventCategories = useMemo(
    () => categoryOptions.map((category) => category.name),
    [categoryOptions],
  )

  const accessTags = useMemo(
    () => tagOptions.map((tag) => tag.label as AccessTag),
    [tagOptions],
  )

  const value = useMemo(
    () => ({
      events,
      eventCategories,
      categoryOptions,
      accessTags,
      tagOptions,
      attendanceIds,
      ratings,
      user,
      loading,
      error,
      clearError,
      refresh,
      refreshCatalogs,
      toggleAttendance,
      rateEvent,
      saveEvent,
 updateEvent,
      addCategory,
      removeCategory,
      signIn,
      signUp,
      signOut,
      updateProfile,
      changePassword,
    }),
    [
      accessTags,
      addCategory,
      attendanceIds,
      categoryOptions,
      clearError,
      error,
      eventCategories,
      events,
      loading,
      rateEvent,
      ratings,
      refresh,
      refreshCatalogs,
      removeCategory,
      saveEvent,
 updateEvent,
      signIn,
      signOut,
      signUp,
      tagOptions,
      toggleAttendance,
      updateProfile,
      changePassword,
      user,
    ],
  )

  return <TanagerContext.Provider value={value}>{children}</TanagerContext.Provider>
}

export function useTanager() {
  const context = useContext(TanagerContext)

  if (!context) {
    throw new Error('useTanager precisa estar dentro de TanagerProvider')
  }

  return context
}
