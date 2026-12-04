import { type MediaType } from '../api/media'
import { getRecommendations } from '../api/recommendations'
import MediaTypeRows from '../components/MediaTypeRows'

const loadRecommendations = (mediaType: MediaType) =>
  getRecommendations({ mediaType, limit: 30 })

export default function RecommendationsPage() {
  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold">Recommended for you</h1>
        <p className="text-gray-600">
          Based on the tags of the media you have favorited.
        </p>
      </div>
      <MediaTypeRows
        load={loadRecommendations}
        emptyText="Erm, someone (me) hasn't implemented any of this yet."
      />
    </section>
  )
}
