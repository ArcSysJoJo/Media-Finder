import { getMedia, type MediaType } from '../api/media'
import MediaTypeRows from '../components/MediaTypeRows'

const loadMedia = (mediaType: MediaType) => getMedia({ mediaType, limit: 30 })

export default function HomePage() {
  return <MediaTypeRows load={loadMedia} />
}
