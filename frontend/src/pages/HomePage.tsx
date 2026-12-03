import { Link } from 'react-router-dom'

export default function HomePage() {
  return (
    <section className="space-y-4">
      <h1 className="text-3xl font-semibold">Media Finder</h1>
      <p>Find movies, TV shows and music based on what you already like.</p>
      <Link
        to="/media"
        className="inline-block rounded bg-blue-600 px-4 py-2 font-medium text-white hover:bg-blue-700"
      >
        Browse media
      </Link>
    </section>
  )
}
