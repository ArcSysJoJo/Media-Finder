import { Link } from 'react-router-dom'

export default function HomePage() {
  return (
    <section>
      <h1>Media Finder</h1>
      <p>Find movies, TV shows and music based on what you already like.</p>
      <Link to="/media">Browse media</Link>
    </section>
  )
}
