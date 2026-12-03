import type { ReactNode } from 'react'
import { Link, Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from './components/AppLayout'
import { useTanager } from './hooks/useTanager'
import AdminPage from './pages/AdminPage'
import { AccountPage, LoginPage, SignupPage } from './pages/AuthPages'
import EventDetails from './pages/EventDetails'
import Explore from './pages/Explore'
import Home from './pages/Home'
import MapPage from './pages/MapPage'
import MyEvents from './pages/MyEvents'
import NewsPage from './pages/NewsPage'
import PromoterPages, { NewEventPage } from './pages/PromoterPages'

interface GuardProps {
  role: 'promoter' | 'admin'
  children: ReactNode
}

function Guard({ role, children }: GuardProps) {
  const { user, loading } = useTanager()

  if (loading) {
 return <div className="panel page-wrap">Carregando sua sessão…</div>
 }

 if (!user) {
    return <Navigate to="/entrar" replace />
  }

  if (user.role !== role && user.role !== 'admin') {
    return <Navigate to="/" replace />
  }

  return children
}

function NotFound() {
  return (
    <section className="not-found panel">
      <span className="empty-icon">404</span>
      <h1>Essa página saiu para passear.</h1>
      <p>Mas ainda há muito para descobrir pela cidade.</p>
        <Link className="button button-primary" to="/">
          Ir para a agenda
        </Link>
    </section>
  )
}

export default function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<Home />} />
        <Route path="explorar" element={<Explore />} />
        <Route path="mapa" element={<MapPage />} />
        <Route path="meus-eventos" element={<MyEvents />} />
        <Route path="noticias" element={<NewsPage />} />
        <Route path="eventos/:id" element={<EventDetails />} />
        <Route path="conta" element={<AccountPage />} />
        <Route
          path="promotor"
          element={
            <Guard role="promoter">
              <PromoterPages />
            </Guard>
          }
        />
        <Route
          path="promotor/eventos/novo"
          element={
            <Guard role="promoter">
              <NewEventPage />
            </Guard>
          }
        />
        <Route
          path="promotor/eventos/:id/editar"
 element={
 <Guard role="promoter">
 <NewEventPage />
 </Guard>
 }
 />
 <Route
 path="promotor/eventos/:id"
          element={
            <Guard role="promoter">
              <PromoterPages analyticsOnly />
            </Guard>
          }
        />
        <Route
          path="admin"
          element={
            <Guard role="admin">
              <AdminPage />
            </Guard>
          }
        />
        <Route path="*" element={<NotFound />} />
      </Route>

      <Route path="entrar" element={<LoginPage />} />
      <Route path="cadastro" element={<SignupPage />} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  )
}
