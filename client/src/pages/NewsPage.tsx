import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { ArrowRight, BookOpen, Clock3, Mail } from 'lucide-react'
import { api, ApiError, toNewsItem, type Article } from '../api/client'
import { PageTitle } from '../components/UI'
import type { NewsItem } from '../types'

export default function NewsPage() {
  const [email, setEmail] = useState('')
  const [subscribed, setSubscribed] = useState(false)
  const [articles, setArticles] = useState<NewsItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [category, setCategory] = useState('Todas')
  const [expandedId, setExpandedId] = useState('')
  const [bodies, setBodies] = useState<Record<string, string>>({})
  const [readingId, setReadingId] = useState('')

  useEffect(() => {
    let active = true

    api
      .articles({ size: 30 })
      .then((response) => {
        if (active) {
          setArticles(response.content.map((article: Article) => toNewsItem(article)))
        }
      })
      .catch((cause: unknown) => {
        if (active) {
          setError(
            cause instanceof ApiError ? cause.message : 'Não foi possível carregar as notícias.',
          )
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false)
        }
      })

    return () => {
      active = false
    }
  }, [])

  const categories = useMemo(
    () => ['Todas', ...Array.from(new Set(articles.map((item) => item.category)))],
    [articles],
  )

  const filtered = useMemo(
    () =>
      category === 'Todas'
        ? articles
        : articles.filter((article) => article.category === category),
    [articles, category],
  )

  const featured = filtered[0]

 const loadBody = async (id: string) => {
 if (bodies[id]) {
 return
 }

 setReadingId(id)

 try {
 const article = await api.article(id)
 setBodies((current) => ({ ...current, [id]: article.body ?? article.excerpt }))
 } catch (cause) {
 setError(cause instanceof ApiError ? cause.message : 'Não foi possível abrir a notícia.')
 } finally {
 setReadingId('')
 }
 }

 const openArticle = async (item: NewsItem) => {
 if (expandedId === item.id) {
 setExpandedId('')
 return
 }

 setExpandedId(item.id)
 await loadBody(item.id)
 }

 const openFeatured = async () => {
 if (!featured) {
 return
 }

 if (expandedId === featured.id) {
 setExpandedId('')
 return
 }

 setExpandedId(featured.id)
 await loadBody(featured.id)
 }


  const handleSubscribe = async (event: FormEvent) => {
    event.preventDefault()
    setError('')

    try {
      await api.subscribe(email.trim())
      setSubscribed(true)
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'Não foi possível inscrever seu e-mail.')
    }
  }

  return (
    <div className="news-page">
      <PageTitle
        eyebrow="Histórias da cidade"
        title="Notícias & descobertas"
        description="O que acontece em Caraguá, contado por quem vive aqui."
      />

      <div className="filter-chips news-filter-chips">
        {categories.map((item) => (
          <button
            key={item}
            className={'filter-chip' + (category === item ? ' active' : '')}
            onClick={() => setCategory(item)}
          >
            {item}
          </button>
        ))}
      </div>

      {error && <p className="form-error">{error}</p>}

      {loading ? (
        <p className="page-description">Carregando histórias…</p>
      ) : featured ? (
        <>
          <section className={'news-featured' + (expandedId === featured.id ? ' expanded' : '')}>
            <img src={featured.image} alt="" />

            <div className="news-featured-copy">
              <span className="news-category-tag">{featured.category}</span>
              <span className="news-meta">
                <Clock3 size={14} />
                {featured.minutes} min de leitura · {featured.date}
              </span>
              <h2>{featured.title}</h2>
              <p>{featured.excerpt}</p>
 <button type="button" className="news-read-button" onClick={() => void openFeatured()}>
 {readingId === featured.id
 ? 'Carregando…'
 : expandedId === featured.id
 ? 'Fechar história'
 : 'Ler história'}{' '}
 <ArrowRight size={16} />
 </button>

 <div className="news-extra">
 {readingId === featured.id ? (
 <p>Carregando a história completa…</p>
 ) : (
 <p>{bodies[featured.id] || featured.excerpt}</p>
 )}
 </div>
 </div>
          </section>

          <section className="content-section news-section" id="latest-news">
            <div className="section-heading">
              <div>
                <p className="eyebrow">Daqui para você</p>
                <h2>Últimas da cidade</h2>
              </div>
              <span className="news-section-label">
                <BookOpen size={15} /> Boas histórias locais
              </span>
            </div>

            <div className="news-grid">
              {filtered.slice(1).map((item) => (
                <article
                  key={item.id}
                  className={'news-card' + (expandedId === item.id ? ' expanded' : '')}
                >
                  <img src={item.image} alt="" />

                  <div className="news-card-copy">
                    <div className="news-card-top">
                      <span className="news-category-tag">{item.category}</span>
                      <span>{item.minutes} min</span>
                    </div>

                    <h3>{item.title}</h3>
                    <p>{item.excerpt}</p>

                    <div className="news-card-bottom">
                      <time>{item.date}</time>
                      <button type="button" className="news-read-button" onClick={() => void openArticle(item)}>
                        {readingId === item.id
                          ? 'Carregando…'
                          : expandedId === item.id
                            ? 'Fechar história'
                            : 'Ler história'}{' '}
                        <ArrowRight size={14} />
                      </button>
                    </div>

                    <div className="news-extra">
                      {readingId === item.id ? (
                        <p>Carregando a história completa…</p>
                      ) : (
                        <p>
                          {bodies[item.id] ||
                            item.excerpt}
                        </p>
                      )}
                    </div>
                  </div>
                </article>
              ))}
            </div>
          </section>
        </>
      ) : (
        <p className="page-description">Ainda não há notícias publicadas nesta categoria.</p>
      )}

      <section className="newsletter-panel">
        <div className="newsletter-icon">
          <Mail size={21} />
        </div>

        <div className="newsletter-copy">
          <span className="eyebrow">A cidade no seu e-mail</span>
          <h2>Receba boas novas de Caraguá.</h2>
          <p>Uma seleção de eventos e histórias locais, sem complicação.</p>
        </div>

        {subscribed ? (
          <div className="subscribe-success">Pronto! Você entrou para a lista 💌</div>
        ) : (
          <form className="newsletter-form" onSubmit={handleSubscribe}>
            <label className="sr-only" htmlFor="newsletter-email">
              Seu e-mail
            </label>
            <input
              id="newsletter-email"
              required
              type="email"
              placeholder="Seu melhor e-mail"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
            <button className="button button-primary">
              Quero receber <ArrowRight size={15} />
            </button>
          </form>
        )}
      </section>
    </div>
  )
}
