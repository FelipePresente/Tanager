import { useState, type FormEvent, type ReactNode } from 'react'
import {
  ArrowLeft,
  ArrowRight,
   Check,
  Eye,
  EyeOff,
  LockKeyhole,
  Mail,
  UserRound,
} from 'lucide-react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { Brand } from '../components/Brand'
import { useTanager } from '../hooks/useTanager'
import type { UserRole } from '../types'

function AuthFrame({ children }: { children: ReactNode }) {
  return (
    <main className="auth-frame">
      <Link to="/" className="auth-back">
        <ArrowLeft size={16} /> Voltar para a agenda
      </Link>

      <div className="auth-card">
        <aside className="auth-intro">
          <Brand className="auth-brand" />

          <div>
            <span className="eyebrow eyebrow-light">Sua cidade, mais perto</span>
            <h1>
              Viva Caraguá<br />por inteiro.
            </h1>
            <p>
              Encontre eventos, conheça pessoas e guarde histórias que só acontecem aqui.
            </p>
          </div>

          <span className="auth-intro-foot">Uma agenda feita para todo mundo.</span>
        </aside>

        <section className="auth-form-area">{children}</section>
      </div>

      <p className="auth-footer">Tanager · Caraguatatuba, litoral norte de São Paulo</p>
    </main>
  )
}

function routeFor(role: UserRole) {
  if (role === 'promoter') {
    return '/promotor'
  }

  if (role === 'admin') {
    return '/admin'
  }

  return '/'
}

function roleLabel(role: UserRole) {
  if (role === 'promoter') {
    return 'Promotor de eventos'
  }

  if (role === 'admin') {
    return 'Administrador'
  }

  return 'Público'
}

export function LoginPage() {
  const { user, signIn } = useTanager()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  if (user) {
    return <Navigate to={routeFor(user.role)} replace />
  }

  const submit = async (event: FormEvent) => {
    event.preventDefault()

    if (password.length < 8) {
      setError('Use uma senha com pelo menos 8 caracteres.')
      return
    }

    setError('')
    setSubmitting(true)

    try {
      const next = await signIn(email.trim(), password)
      navigate(routeFor(next.role))
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Não foi possível entrar.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthFrame>
      <span className="eyebrow">Que bom ter você de volta</span>
      <h2>Entre na sua conta</h2>
      <p className="auth-lead">Acesse seus eventos e continue explorando a cidade.</p>

      <form className="auth-form" onSubmit={submit}>
        <label>
          E-mail
          <span className="input-icon">
            <Mail size={16} />
            <input
              required
              type="email"
              autoComplete="email"
              placeholder="voce@email.com"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </span>
        </label>

        <label>
          Senha
          <span className="input-icon">
            <LockKeyhole size={16} />
            <input
              required
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              placeholder="Sua senha"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
            <button
              type="button"
              aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
              onClick={() => setShowPassword((value) => !value)}
            >
              {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
            </button>
          </span>
        </label>

        {error && <p className="form-error">{error}</p>}

        <button className="button button-primary auth-submit" disabled={submitting}>
          {submitting ? 'Entrando…' : 'Entrar'} <ArrowRight size={16} />
        </button>
      </form>

      <p className="auth-switch">
        Ainda não tem conta? <Link to="/cadastro">Criar conta</Link>
      </p>
    </AuthFrame>
  )
}

export function SignupPage() {
  const { user, signUp } = useTanager()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [role, setRole] = useState<'consumer' | 'promoter'>('consumer')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  if (user) {
    return <Navigate to={routeFor(user.role)} replace />
  }

  const submit = async (event: FormEvent) => {
    event.preventDefault()

    if (password.length < 8) {
      setError('A senha precisa ter pelo menos 8 caracteres.')
      return
    }

    if (password !== confirm) {
      setError('As senhas não são iguais.')
      return
    }

    setError('')
    setSubmitting(true)

    try {
      const next = await signUp({ name: name.trim(), email: email.trim(), password, role })
      navigate(routeFor(next.role))
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Não foi possível criar a conta.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthFrame>
      <span className="eyebrow">Comece agora</span>
      <h2>Crie sua conta</h2>
      <p className="auth-lead">Escolha como você quer fazer parte do Tanager.</p>

      <form className="auth-form" onSubmit={submit}>
        <label>
          Quero participar como
          <select
            value={role}
            onChange={(event) => setRole(event.target.value as 'consumer' | 'promoter')}
          >
            <option value="consumer">Pessoa visitante</option>
            <option value="promoter">Promotor de eventos</option>
          </select>
        </label>

        <label>
          Nome completo
          <span className="input-icon">
            <UserRound size={16} />
            <input
              required
              autoComplete="name"
              placeholder="Como podemos chamar você?"
              value={name}
              onChange={(event) => setName(event.target.value)}
            />
          </span>
        </label>

        <label>
          E-mail
          <span className="input-icon">
            <Mail size={16} />
            <input
              required
              type="email"
              autoComplete="email"
              placeholder="voce@email.com"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </span>
        </label>

        <label>
          Senha
          <span className="input-icon">
            <LockKeyhole size={16} />
            <input
              required
              type="password"
              autoComplete="new-password"
              placeholder="Pelo menos 8 caracteres"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </span>
        </label>

        <label>
          Confirmar senha
          <span className="input-icon">
            <LockKeyhole size={16} />
            <input
              required
              type="password"
              autoComplete="new-password"
              placeholder="Digite sua senha novamente"
              value={confirm}
              onChange={(event) => setConfirm(event.target.value)}
            />
          </span>
        </label>

        {error && <p className="form-error">{error}</p>}

        <button className="button button-primary auth-submit" disabled={submitting}>
          {submitting ? 'Criando conta…' : 'Criar minha conta'} <ArrowRight size={16} />
        </button>
      </form>

      <p className="auth-switch">
        Já tem uma conta? <Link to="/entrar">Entrar</Link>
      </p>

      <p className="auth-privacy">
        Ao continuar, você concorda com os termos de uso e a política de privacidade.
      </p>
    </AuthFrame>
  )
}

export function AccountPage() {
  const { user, loading, updateProfile } = useTanager()
 const [saved, setSaved] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')



 if (loading) {
 return <p className="page-description">Carregando seu perfil…</p>
 }

 if (!user) {
    return <Navigate to="/entrar" replace />
  }

 const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
 event.preventDefault()
 const name = String(new FormData(event.currentTarget).get('name') ?? '').trim()

 if (name.length < 2) {
      setError('Informe um nome com pelo menos 2 caracteres.')
      return
    }

    setError('')
    setSaving(true)

    try {
      await updateProfile(name)
      setSaved(true)
      window.setTimeout(() => setSaved(false), 2000)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Não foi possível salvar.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="account-page">
      <span className="eyebrow">Seu perfil Tanager</span>
      <h1>Olá, {user.name.split(' ')[0]}.</h1>
      <p className="page-description">Mantenha suas informações atualizadas.</p>

      <form className="account-form panel" onSubmit={handleSubmit} key={user.id}>
        <label>
          Nome
 <input
 name="name"
 required
 minLength={2}
 defaultValue={user.name}
 />
        </label>

        <label>
          E-mail
          <input type="email" value={user.email} readOnly />
        </label>

        <label>
          Perfil
          <input value={roleLabel(user.role)} readOnly />
        </label>

        {error && <p className="form-error">{error}</p>}

        <div className="account-form-bottom">
          <small>
            Seu e-mail e perfil são definidos pela equipe Tanager.
          </small>
          <button className="button button-primary" disabled={saving}>
            {saved ? (
              <>
                <Check size={16} /> Salvo
              </>
            ) : saving ? (
              'Salvando…'
            ) : (
              'Salvar alterações'
            )}
          </button>
        </div>
      </form>
    </div>
  )
}
