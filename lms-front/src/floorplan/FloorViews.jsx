import { useEffect, useState } from 'react'
import { formatFloor, formatPlaceType, formatReadableDate } from '../utils/format'
import FloorPlanSvg from './FloorPlanSvg'
import { AREAS, areaOf } from './layout'

// KAN-72: screen 02 (both floors with counters and areas) and screens 02b, 02c (one floor as a
// plan with the side panel), docs/10-ui-design.md Sections 4.2 and 4.3.

const FLOORS = ['GROUND', 'FIRST']
const TYPES = [
  { type: 'SEAT', label: 'seats free' },
  { type: 'INDIVIDUAL_ROOM', label: 'individual rooms free' },
  { type: 'GROUP_ROOM', label: 'group rooms free' },
]

function floorName(floor) {
  return `${formatFloor(floor)} floor`
}

export function PlanLegend({ typeFilter }) {
  return (
    <ul className="fp-legend small" aria-label="Legend">
      <li>
        <span className="fp-swatch fp-swatch-free" /> free for the whole time
      </li>
      <li>
        <span className="fp-swatch fp-swatch-booked" /> booked or closed
      </li>
      {typeFilter && (
        <li>
          <span className="fp-swatch fp-swatch-other" /> other place type
        </li>
      )}
      <li>
        <span className="fp-swatch-dot" /> accessibility seat
      </li>
      <li>
        <span className="fp-swatch-ring" /> selected
      </li>
    </ul>
  )
}

function AreaTable({ floor, availability, onOpenArea }) {
  const rows = AREAS.filter((area) => area.floor === floor)
    .map((area) => ({ area, count: availability.byArea(area.id) }))
    .filter((row) => row.count.all > 0)
  return (
    <div className="table-wrap">
      <table className="fp-area-table">
        <tbody>
          {rows.map(({ area, count }) => (
            <tr key={area.id}>
              <td>
                {onOpenArea ? (
                  <button type="button" className="link-btn fp-area-link" onClick={onOpenArea}>
                    {area.name}
                  </button>
                ) : (
                  area.name
                )}{' '}
                <span className="muted">
                  {area.range}
                  {area.note ? ` · ${area.note}` : ''}
                </span>
              </td>
              <td className="fp-count-cell">
                {count.free} of {count.all}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

// Screen 02: counters, and per floor a small plan and the areas with "free of all".
export function FloorOverview({ availability, query, typeFilter, onOpenFloor }) {
  const { total } = availability
  const types = TYPES.filter((item) => !typeFilter || item.type === typeFilter)
  return (
    <section aria-live="polite">
      <div className="fp-counters">
        <div className="fp-counter">
          <div className="fp-counter-value">
            {total.free} <span className="fp-counter-of">of {total.all}</span>
          </div>
          <div className="muted small">
            places free {query.start}–{query.end}
          </div>
        </div>
        {types.map((item) => {
          const count = availability.byType(item.type)
          return (
            <div className="fp-counter" key={item.type}>
              <div className="fp-counter-value">
                {count.free} of {count.all}
              </div>
              <div className="muted small">{item.label}</div>
            </div>
          )
        })}
      </div>

      {total.free === 0 && (
        <div className="empty" style={{ marginBottom: 12 }}>
          No place is free for this time.
        </div>
      )}

      <div className="fp-floor-cards">
        {FLOORS.map((floor) => {
          const count = availability.byFloor(floor)
          if (count.all === 0) return null
          return (
            <div className="box fp-floor-card" key={floor}>
              <div className="fp-floor-card-head">
                <h2>{floorName(floor)}</h2>
                <span className="muted small">
                  {count.free} of {count.all} free
                </span>
              </div>
              <button
                type="button"
                className="fp-mini"
                onClick={() => onOpenFloor(floor)}
                aria-label={`Open the ${floorName(floor).toLowerCase()} plan`}
              >
                <FloorPlanSvg
                  floor={floor}
                  placesByCode={availability.placesByCode}
                  stateOf={availability.stateOf}
                  title={`${floorName(floor)}: small plan`}
                />
              </button>
              <AreaTable floor={floor} availability={availability} onOpenArea={() => onOpenFloor(floor)} />
              <button type="button" className="btn" onClick={() => onOpenFloor(floor)}>
                Open {floorName(floor).toLowerCase()} plan →
              </button>
            </div>
          )
        })}
      </div>
      <PlanLegend typeFilter={typeFilter} />
      <p className="muted small" style={{ margin: '4px 0 0' }}>
        Counts are &quot;free of all&quot; for the whole chosen time.
      </p>
    </section>
  )
}

function SelectedPanel({ place, query, onBook }) {
  if (!place) {
    return (
      <div className="box fp-panel">
        <p className="muted" style={{ margin: 0 }}>
          Click a free place to see it.
        </p>
      </div>
    )
  }
  const area = AREAS.find((item) => item.id === areaOf(place))
  return (
    <div className="box fp-panel fp-panel-selected" aria-live="polite">
      <div className="muted small">Selected</div>
      <h3 className="fp-panel-title">
        {place.code} · {formatPlaceType(place.type)}
      </h3>
      <p style={{ margin: '4px 0' }}>
        {area?.name} · {floorName(place.floor).toLowerCase()}
        {place.capacity > 1 ? ` · ${place.capacity} people` : ''}
      </p>
      {place.accessible && <span className="tag">♿ Accessibility seat</span>}
      <p style={{ margin: '8px 0 12px' }}>
        Free on {formatReadableDate(query.date)}, {query.start}–{query.end}
      </p>
      <button type="button" className="btn primary btn-full" onClick={() => onBook(place)}>
        Book {place.code}
      </button>
    </div>
  )
}

// Screens 02b and 02c: one floor as a plan. A free place opens the side panel; Book opens 03.
export function FloorPlanView({
  floor,
  availability,
  query,
  typeFilter,
  onFloorChange,
  onShowList,
  onShowFloors,
  onBook,
}) {
  const [selectedCode, setSelectedCode] = useState(null)
  const [zoom, setZoom] = useState(1)
  const [fullScreen, setFullScreen] = useState(false)
  const count = availability.byFloor(floor)
  // A place that is no longer free after a new search is not selected any more.
  const selected = selectedCode && availability.stateOf(selectedCode) === 'free' ? selectedCode : null
  const selectedPlace = selected ? availability.placesByCode[selected] : null

  useEffect(() => {
    if (!fullScreen) return undefined
    function handleKey(event) {
      if (event.key === 'Escape') setFullScreen(false)
    }
    window.addEventListener('keydown', handleKey)
    return () => window.removeEventListener('keydown', handleKey)
  }, [fullScreen])

  return (
    <section>
      <div className="small fp-breadcrumb">
        <button type="button" className="link-btn" onClick={onShowList}>
          ← List
        </button>
        {' · '}
        <button type="button" className="link-btn" onClick={onShowFloors}>
          All floors
        </button>
      </div>

      <div className="fp-plan-head">
        <h2 className="fp-plan-title">
          {floorName(floor)} · {count.free} of {count.all} free
        </h2>
        <div className="fp-query-tags small">
          <span className="tag">{formatReadableDate(query.date)}</span>
          <span className="tag">
            {query.start}–{query.end}
          </span>
          <span className="tag">{typeFilter ? formatPlaceType(typeFilter) : 'All types'}</span>
          <button type="button" className="link-btn" onClick={onShowFloors}>
            Change
          </button>
        </div>
      </div>

      <div className="tabs" role="tablist" aria-label="Floors">
        {FLOORS.map((item) => (
          <button
            key={item}
            type="button"
            role="tab"
            aria-selected={item === floor}
            className={`tab${item === floor ? ' active' : ''}`}
            onClick={() => onFloorChange(item)}
          >
            {floorName(item)}
          </button>
        ))}
      </div>

      <PlanLegend typeFilter={typeFilter} />

      {count.free === 0 && (
        <div className="empty" style={{ margin: '8px 0' }}>
          No place is free on this floor for this time.
        </div>
      )}

      <div className={`box fp-plan-box${fullScreen ? ' fp-fullscreen' : ''}`}>
        <div className="fp-plan-tools small">
          <span className="muted">Zoom</span>
          <button type="button" className="btn small" onClick={() => setZoom((z) => Math.max(1, z - 0.5))} disabled={zoom <= 1} aria-label="Zoom out">
            −
          </button>
          <button type="button" className="btn small" onClick={() => setZoom((z) => Math.min(3, z + 0.5))} disabled={zoom >= 3} aria-label="Zoom in">
            +
          </button>
          <button type="button" className="btn small" onClick={() => setFullScreen((f) => !f)}>
            {fullScreen ? 'Close full screen' : 'Full screen'}
          </button>
        </div>
        <div className="fp-plan-scroll">
          <FloorPlanSvg
            floor={floor}
            placesByCode={availability.placesByCode}
            stateOf={availability.stateOf}
            selectedCode={selected}
            onSelect={(code) => {
              setSelectedCode(code)
              setFullScreen(false)
            }}
            title={`${floorName(floor)} plan`}
            className="fp-plan-large"
            style={{ width: `${zoom * 100}%` }}
          />
        </div>
      </div>

      <div className="fp-below-plan">
        <SelectedPanel place={selectedPlace} query={query} onBook={onBook} />
        <div className="box fp-panel">
          <h3 className="fp-panel-heading">On this floor</h3>
          <AreaTable floor={floor} availability={availability} />
        </div>
      </div>
    </section>
  )
}
