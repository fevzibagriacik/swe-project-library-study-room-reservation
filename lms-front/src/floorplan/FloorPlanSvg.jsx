import { formatPlaceType } from '../utils/format'
import { FLOOR_PLANS, VIEW_BOX } from './layout'

// KAN-72, screens 02, 02b, 02c: one floor as a simplified plan (not to scale). Every bookable
// place is one box; its state ('free', 'booked' or 'other' for a place outside the chosen
// place type) sets its look. A member cannot tell a booked place from one closed for
// maintenance (GET /api/closures is for staff only, KAN-48), so both are 'booked or closed'.
// Colours come from the CSS variables (light and dark mode).

const STATE_TEXT = {
  free: 'free',
  booked: 'booked or closed',
  other: 'other place type',
}

function Decor({ item }) {
  switch (item.t) {
    case 'rect':
      return (
        <rect
          x={item.x}
          y={item.y}
          width={item.w}
          height={item.h}
          className={`fp-${item.kind}`}
        />
      )
    case 'line':
      return (
        <line
          x1={item.x1}
          y1={item.y1}
          x2={item.x2}
          y2={item.y2}
          className={`fp-${item.kind}`}
          strokeWidth={item.sw}
        />
      )
    case 'path':
      return <path d={item.d} className={`fp-${item.kind}`} strokeWidth={item.sw} />
    case 'text':
      return (
        <text
          x={item.x}
          y={item.y}
          fontSize={item.size}
          fontWeight={item.bold ? 700 : 400}
          textAnchor={item.anchor}
          className={`fp-text-${item.kind}`}
        >
          {item.s}
        </text>
      )
    default:
      return null
  }
}

function PlaceBox({ box, place, state, selected, onSelect }) {
  const selectable = Boolean(onSelect) && state === 'free'
  const className = `fp-place fp-${state}${selected ? ' fp-selected' : ''}${selectable ? ' fp-selectable' : ''}`
  const cx = box.x + box.w / 2
  const cy = box.y + box.h / 2
  const label = place
    ? `${box.code}, ${formatPlaceType(place.type)}${place.capacity > 1 ? `, ${place.capacity} people` : ''}${place.accessible ? ', accessibility seat' : ''}: ${STATE_TEXT[state]}`
    : `${box.code}: ${STATE_TEXT[state]}`

  function handleKeyDown(event) {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault()
      onSelect(box.code)
    }
  }

  const interaction = selectable
    ? {
        role: 'button',
        tabIndex: 0,
        'aria-label': label,
        'aria-pressed': selected,
        onClick: () => onSelect(box.code),
        onKeyDown: handleKeyDown,
      }
    : { 'aria-label': label, role: 'img' }

  if (box.shape === 'chair') {
    return (
      <g className={className} {...interaction}>
        <title>{label}</title>
        {/* A larger invisible target, so that a small seat is easier to click. */}
        <rect x={box.x - 5} y={box.y - 5} width={box.w + 10} height={box.h + 10} className="fp-hit" />
        <rect x={box.x} y={box.y} width={box.w} height={box.h} rx={4} className="fp-box" />
        {place?.accessible && <circle cx={cx} cy={cy} r={4} className="fp-dot" />}
        {selected && <circle cx={cx} cy={cy} r={26} className="fp-ring" />}
      </g>
    )
  }

  return (
    <g className={className} {...interaction}>
      <title>{label}</title>
      <rect x={box.x} y={box.y} width={box.w} height={box.h} className="fp-box fp-room" />
      <text
        x={cx}
        y={cy + (box.small ? 7 : -2)}
        textAnchor="middle"
        fontSize={box.small ? 18 : 24}
        fontWeight={700}
        className="fp-room-code"
      >
        {box.code}
      </text>
      {place && place.capacity > 1 && (
        <text x={cx} y={cy + 24} textAnchor="middle" fontSize={17} className="fp-room-size">
          {place.capacity} people
        </text>
      )}
    </g>
  )
}

export default function FloorPlanSvg({ floor, placesByCode, stateOf, selectedCode, onSelect, title, className, style }) {
  const plan = FLOOR_PLANS[floor]
  return (
    <svg viewBox={VIEW_BOX} className={`fp-svg ${className || ''}`} style={style} role="group" aria-label={title}>
      {plan.decor.map((item, index) => (
        <Decor key={index} item={item} />
      ))}
      {plan.places.map((box) => (
        <PlaceBox
          key={box.code}
          box={box}
          place={placesByCode[box.code]}
          state={stateOf(box.code)}
          selected={selectedCode === box.code}
          onSelect={onSelect}
        />
      ))}
    </svg>
  )
}
