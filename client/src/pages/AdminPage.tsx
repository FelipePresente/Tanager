import { useCallback, useEffect, useState, type FormEvent } from 'react'
import {
  Check,
  CheckCircle2,
  Clock3,
  Eye,
  FolderKanban,
  Plus,
  ShieldCheck,
  Trash2,
  Users,
  X,
} from 'lucide-react'
import { format, parseISO } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { api, ApiError, toEventItem, type BackendUser, type EventDetail } from '../api/client'
import EventDetails from './EventDetails'
import { useTanager } from '../hooks/useTanager'
import type { EventItem } from '../types'
import { AccessPills, EmptyState, PageTitle } from '../components/UI'

function roleLabel(role: BackendUser['role']) {
  if (role === 'PROMOTER') {
    return 'Promotor'
  }

  if (role === 'ADMIN') {
    return 'Administrador'
  }

  return 'Público'
}

function errorMessage(cause: unknown) {
  return cause instanceof ApiError ? cause.message : 'Não foi possível concluir a ação.'
}

async function loadEveryPendingEvent() {
  const all: EventDetail[] = []

  for (let page = 0; page < 20; page += 1) {
    const response = await api.adminEvents('PENDING', page)
    all.push(...response.content)

    if (page + 1 >= response.totalPages) {
      break
    }
  }

  return all
}

async function loadEveryUser() {
  const all: BackendUser[] = []

  for (let page = 0; page < 20; page += 1) {
    const response = await api.adminUsers(page)
    all.push(...response.content)

    if (page + 1 >= response.totalPages) {
      break
    }
  }

  return all
}

export default function AdminPage() {
  const { user: currentUser, categoryOptions, addCategory, removeCategory, refresh } = useTanager()
  const [tab, setTab] = useState<'events' | 'categories' | 'accounts'>('events')
  const [newCategory, setNewCategory] = useState('')
  const [pending, setPending] = useState<EventItem[]>([])
  const [users, setUsers] = useState<BackendUser[]>([])
  const [busyId, setBusyId] = useState('')
  const [error, setError] = useState('')
    const [rejecting, setRejecting] = useState<EventItem | null>(null)
  const [rejectionReason, setRejectionReason] = useState('')
  const [rejectError, setRejectError] = useState('')
  const [reviewing, setReviewing] = useState<EventItem | null>(null)

  useEffect(() => {
    if (!rejecting) {
      return
    }

    const handleKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setRejecting(null)
      }
    }

    window.addEventListener('keydown', handleKey)

    return () => window.removeEventListener('keydown', handleKey)
  }, [rejecting])

  const loadPending = useCallback(async () => {
    const events = await loadEveryPendingEvent()
    setPending(events.map((event: EventDetail) => toEventItem(event)))
  }, [])

  const loadUsers = useCallback(async () => {
    setUsers(await loadEveryUser())
  }, [])

  useEffect(() => {
    let active = true

    Promise.all([loadEveryPendingEvent(), loadEveryUser()])
      .then(([pendingEvents, userList]) => {
        if (!active) {
          return
        }

        setPending(pendingEvents.map((event: EventDetail) => toEventItem(event)))
        setUsers(userList)
      })
      .catch((cause: unknown) => {
        if (active) {
          setError(errorMessage(cause))
        }
      })

    return () => {
      active = false
    }
  }, [])



  const runAction = async (id: string, action: () => Promise<unknown>) => {
    setBusyId(id)
    setError('')

    try {
      await action()
      await Promise.all([loadPending(), loadUsers(), refresh()])
      return true
    } catch (cause) {
      setError(errorMessage(cause))
      return false
    } finally {
      setBusyId('')
    }
  }

  const approve = async (event: EventItem) => {
    const approved = await runAction(event.id, () => api.approve(event.id))

    if (approved) {
      setReviewing(null)
    }
  }

  const openReview = (event: EventItem) => {
    setError('')
    setReviewing(event)
  }

  const reject = async () => {
    if (!rejecting) {
      return
    }

    const reason = rejectionReason.trim()

    if (reason.length < 3) {
      setRejectError('Informe o motivo da recusa para avisar o promotor.')
      return
    }

    const target = rejecting

    setBusyId(target.id)
    setRejectError('')
    setError('')
    try {
      await api.reject(target.id, reason)
      setRejecting(null)
      setReviewing(null)
      setRejectionReason('')
      await Promise.all([loadPending(), loadUsers(), refresh()])
    } catch (cause) {
      setRejectError(errorMessage(cause))
    } finally {
      setBusyId('')
    }
  }

  const toggleAccount = (user: BackendUser) => {
    const nextStatus = user.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE'

    void runAction(user.id, async () => {
      const updated = await api.changeUserStatus(user.id, nextStatus)
      setUsers((current) =>
        current.map((item) => (item.id === updated.id ? updated : item)),
      )
    })
  }

  const addCategoryFromForm = async (event: FormEvent) => {
    event.preventDefault()
    const name = newCategory.trim()

    if (!name) {
      return
    }

    setError('')
    try {
      await addCategory(name)
      setNewCategory('')
    } catch (cause) {
      setError(errorMessage(cause))
    }
  }

  const deleteCategory = async (name: string) => {
    setError('')
    try {
      await removeCategory(name)
    } catch (cause) {
      setError(errorMessage(cause))
    }
  }

  const renderRejectModal = () => (
    rejecting && (
      <div
        className="modal-backdrop"
        role="presentation"
        onMouseDown={(event) => {
          if (event.target === event.currentTarget) {
            setRejecting(null)
          }
        }}
      >
        <section
          className="reject-modal panel"
          role="dialog"
          aria-modal="true"
          aria-labelledby="reject-title"
        >
          <button
            type="button"
            className="icon-button modal-close"
            aria-label="Fechar"
            onClick={() => setRejecting(null)}
          >
            <X size={16} />
          </button>

          <span className="eyebrow">Curadoria Tanager</span>
          <h2 id="reject-title">Recusar evento</h2>
          <p>
            Explique o que precisa ser ajustado. O promotor de {rejecting.title} recebe esse
            motivo e pode editar o evento para reenviar.
          </p>

          <label className="reject-reason-field">
            Motivo da recusa
            <textarea
              value={rejectionReason}
              onChange={(event) => setRejectionReason(event.target.value)}
              rows={4}
              placeholder="Ex.: a data informada não confere com o cartaz divulgado."
            />
          </label>

          {rejectError && <p className="form-error">{rejectError}</p>}

          <div className="moderation-actions">
            <button
              type="button"
              className="button button-outline"
              disabled={busyId === rejecting.id}
              onClick={() => setRejecting(null)}
            >
              Cancelar
            </button>
            <button
              type="button"
              className="button button-reject"
              disabled={busyId === rejecting.id}
              onClick={() => void reject()}
            >
              <X size={16} /> Confirmar recusa
            </button>
          </div>
        </section>
      </div>
    )
  )

  if (reviewing) {
    const current = pending.find((item) => item.id === reviewing.id) ?? reviewing

    return (
      <>
        <EventDetails
          id={current.id}
          key={current.id}
          moderation={{
            busy: busyId === current.id,
            onBack: () => setReviewing(null),
            onApprove: () => void approve(current),
            onReject: () => {
              setError('')
              setRejectError('')
              setRejectionReason('')
              setRejecting(current)
            },
          }}
        />
        {renderRejectModal()}
      </>
    )
  }

  return (
    <>
      <PageTitle
        eyebrow="Curadoria Tanager"
        title="Painel administrativo"
        description="Cuide do que aparece na agenda e ajude a manter a cidade bem informada."
      />

      <div className="admin-welcome">
        <span className="admin-welcome-icon">
          <ShieldCheck size={22} />
        </span>
        <div>
          <strong>Área de administração</strong>
          <p>Suas ações são aplicadas diretamente na agenda da plataforma.</p>
        </div>
        <span className="admin-welcome-count">
          <Clock3 size={15} />
          {pending.length} pendentes
        </span>
      </div>

      {error && (
        <div
          className={'admin-feedback' + (error ? ' admin-feedback-error' : '')}
          role="status"
        >
          <span>{error}</span>
          <button
            type="button"
            className="icon-button"
            aria-label="Fechar aviso"
            onClick={() => {
              setError('')
            }}
          >
            <X size={15} />
          </button>
        </div>
      )}

      <div className="admin-tabs" role="tablist">
        <button
          role="tab"
          aria-selected={tab === 'events'}
          className={tab === 'events' ? 'active' : ''}
          onClick={() => setTab('events')}
        >
          <CheckCircle2 size={16} /> Eventos <span>{pending.length}</span>
        </button>

        <button
          role="tab"
          aria-selected={tab === 'categories'}
          className={tab === 'categories' ? 'active' : ''}
          onClick={() => setTab('categories')}
        >
          <FolderKanban size={16} /> Categorias
        </button>

        <button
          role="tab"
          aria-selected={tab === 'accounts'}
          className={tab === 'accounts' ? 'active' : ''}
          onClick={() => setTab('accounts')}
        >
          <Users size={16} /> Contas
        </button>
      </div>

      {tab === 'events' && (
        <section className="admin-content">
          {pending.length ? (
            <div className="moderation-list">
              {pending.map((event) => (
                <article key={event.id} className="moderation-card">
                  <img src={event.image} alt="" />

                  <div className="moderation-copy">
                    <div className="moderation-card-top">
                      <span className="event-category">{event.category}</span>
                      <span>
                        <Clock3 size={13} /> Enviado por {event.organizer}
                      </span>
                    </div>

                    <h2>{event.title}</h2>
                    <p>{event.description}</p>

                    <div className="moderation-meta">
                      <span>
                        {format(parseISO(event.date), "d 'de' MMMM, 'às' HH:mm", {
                          locale: ptBR,
                        })}
                      </span>
                      <span>
                        {event.venue} · {event.neighborhood}
                      </span>
                      <span>{event.price}</span>
                    </div>

                    <AccessPills tags={event.tags} limit={5} />

                                <div className="moderation-actions">
                      <button
                        className="button button-outline"
                        disabled={busyId === event.id}
                        onClick={() => openReview(event)}
                      >
                        <Eye size={16} /> Ver detalhes
                      </button>
                      <button
                        className="button button-reject"
                        disabled={busyId === event.id}
                        onClick={() => { setError(''); setRejectError(''); setRejectionReason(''); setRejecting(event) }}
                      >
                        <X size={16} /> Recusar
                      </button>
                      <button
                        className="button button-approve"
                        disabled={busyId === event.id}
                        onClick={() => approve(event)}
                      >
                        <Check size={16} /> Aprovar e publicar
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          ) : (
            <EmptyState
              icon={<CheckCircle2 size={24} />}
              title="Tudo em dia por aqui"
              description="Novos eventos enviados pelos promotores vão aparecer nesta fila para análise."
            />
          )}
        </section>
      )}

      {tab === 'categories' && (
        <section className="admin-manage-panel panel">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Organização da agenda</p>
              <h2>Categorias de eventos</h2>
            </div>
            <span className="admin-count-label">{categoryOptions.length} categorias</span>
          </div>

          <p className="admin-helper">
            Use categorias claras para ajudar visitantes a encontrar programas do seu interesse.
          </p>

          <form className="add-category-form" onSubmit={addCategoryFromForm}>
            <input
              maxLength={30}
              required
              value={newCategory}
              onChange={(event) => setNewCategory(event.target.value)}
              placeholder="Nome da nova categoria"
            />
            <button className="button button-primary">
              <Plus size={16} /> Adicionar categoria
            </button>
          </form>

          <div className="managed-category-list">
            {categoryOptions.map((category) => (
              <div key={category.id} className="managed-category">
                <span
                  className="category-color-dot"
                  style={{ background: category.color || undefined }}
                />
                {category.name}
                <span className="category-use-count">
                  {category.eventCount} eventos
                </span>

                <button
                  className="icon-button remove-category"
                  onClick={() => void deleteCategory(category.name)}
                  aria-label={'Remover categoria ' + category.name}
                >
                  <Trash2 size={15} />
                </button>
              </div>
            ))}
          </div>
        </section>
      )}

      {tab === 'accounts' && (
        <section className="admin-manage-panel panel">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Comunidade Tanager</p>
              <h2>Contas da plataforma</h2>
            </div>
            <span className="admin-count-label">{users.length} contas</span>
          </div>

          <p className="admin-helper">
            Suspender uma conta remove temporariamente o acesso do perfil à plataforma.
          </p>

          <div className="account-moderation-list">
            {users.map((user) => {
              const isSuspended = user.status === 'SUSPENDED'
 const isSelf = currentUser?.id === user.id

              return (
                <article key={user.id} className="account-moderation-row">
                  <span className="account-avatar">{user.name.charAt(0)}</span>

                  <div className="account-moderation-copy">
                    <strong>{user.name}</strong>
                    <span>{user.email}</span>
                  </div>

                  <span className="account-role-label">{roleLabel(user.role)}</span>
                  <span className={'account-state' + (isSuspended ? ' suspended' : '')}>
                    {isSuspended ? 'Suspensa' : 'Ativa'}
                  </span>

                  <button
                    className={
                      'button ' +
                      (isSuspended ? 'button-outline' : 'button-reject') +
                      ' suspend-button'
                    }
                    disabled={busyId === user.id || isSelf}
                    onClick={() => toggleAccount(user)}
                  >
                    {isSelf ? 'Sua conta' : isSuspended ? 'Reativar' : 'Suspender'}
                  </button>
                </article>
              )
            })}
          </div>
        </section>
      )}

      {renderRejectModal()}
    </>
  )
}