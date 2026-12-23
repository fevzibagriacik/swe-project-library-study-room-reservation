import { areaOf } from './layout'

// KAN-72, docs/10-ui-design.md Section 4.2: the browser combines all places (GET /api/places)
// with the free ones for the chosen time (GET /api/places/free) and counts per floor, area and
// type. No new endpoint is needed.
export function buildAvailability(allPlaces, freePlaces, type) {
  const placesByCode = Object.fromEntries(allPlaces.map((place) => [place.code, place]))
  const freeCodes = new Set(freePlaces.map((place) => place.code))
  const inFilter = (place) => !type || place.type === type

  function stateOf(code) {
    const place = placesByCode[code]
    if (!place || !inFilter(place)) return 'other'
    return freeCodes.has(code) ? 'free' : 'booked'
  }

  function count(predicate) {
    const list = allPlaces.filter((place) => inFilter(place) && predicate(place))
    return { free: list.filter((place) => freeCodes.has(place.code)).length, all: list.length }
  }

  return {
    placesByCode,
    stateOf,
    total: count(() => true),
    byType: (placeType) => count((place) => place.type === placeType),
    byFloor: (floor) => count((place) => place.floor === floor),
    byArea: (areaId) => count((place) => areaOf(place) === areaId),
  }
}
