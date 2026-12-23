// KAN-72, UQ-09: static layout of the two floors (place code -> area and position on the plan).
// Taken from the wireframes (docs/ui/src/places.js), which follow the floor plans of profile 1.5;
// simplified, not to scale. Coordinates use a 1900 x 840 drawing area per floor. The example
// availability of the wireframes is not copied: free and booked come from the API.

export const VIEW_BOX = '0 0 1900 840'

// Areas of profile 1.5 (docs/10-ui-design.md Section 4.2).
export const AREAS = [
  { id: 'IND', floor: 'GROUND', name: 'Individual study rooms', range: 'I-01 … I-20' },
  { id: 'REF', floor: 'GROUND', name: 'Reference reading hall', range: '1–100', note: '♿ 95–100' },
  { id: 'PC', floor: 'GROUND', name: 'Internet center: computer desks', range: '101–130' },
  { id: 'TAB', floor: 'GROUND', name: 'Internet center: study tables', range: '131–154' },
  { id: 'SAL', floor: 'FIRST', name: 'Reading salon', range: '155–288' },
  { id: 'G4', floor: 'FIRST', name: 'Group rooms, 4 people', range: 'G-03 … G-14' },
  { id: 'G6', floor: 'FIRST', name: 'Group rooms, 6 people', range: 'G-02, G-15' },
  { id: 'G8', floor: 'FIRST', name: 'Group rooms, 8 people', range: 'G-01, G-16' },
]

// Area of a place from its code (and, for group rooms, its capacity).
export function areaOf(place) {
  const code = place.code || ''
  if (code.startsWith('I-')) return 'IND'
  if (code.startsWith('G-')) return `G${place.capacity}`
  const n = Number(code.slice(2))
  if (n <= 100) return 'REF'
  if (n <= 130) return 'PC'
  if (n <= 154) return 'TAB'
  return 'SAL'
}

const pad = (n, w) => String(n).padStart(w, '0')
const CW = 20
const CH = 18

// Builds the drawing of one floor: `decor` (walls, tables, areas, labels) and `places`
// (one box per bookable place, with its code).
function builder() {
  const decor = []
  const places = []
  const rect = (x, y, w, h, kind, extra = {}) => decor.push({ t: 'rect', x, y, w, h, kind, ...extra })
  const line = (x1, y1, x2, y2, kind = 'inner', sw = 8) => decor.push({ t: 'line', x1, y1, x2, y2, kind, sw })
  const path = (d, kind, sw) => decor.push({ t: 'path', d, kind, sw })
  const text = (x, y, s, o = {}) =>
    decor.push({ t: 'text', x, y, s, size: o.size || 20, bold: !!o.bold, anchor: o.anchor || 'start', kind: o.kind || 'label' })
  const seat = (n, x, y) => places.push({ code: `S-${pad(n, 3)}`, shape: 'chair', x, y, w: CW, h: CH })
  const room = (code, x, y, w, h, small) => places.push({ code, shape: 'room', x, y, w, h, small })

  // Horizontal table: k chairs on the top side, k on the bottom side (top row first).
  const hTable = (first, k, x, y, w, h = 36) => {
    rect(x, y, w, h, 'table')
    const step = w / k
    for (let i = 0; i < k; i++) {
      const cx = x + step * i + (step - CW) / 2
      seat(first + i, cx, y - CH - 4)
      seat(first + k + i, cx, y + h + 4)
    }
  }
  // Vertical table: k chairs on the left side, k on the right side (left column first).
  const vTable = (first, k, x, y, h, w = 36) => {
    rect(x, y, w, h, 'table')
    const step = h / k
    for (let i = 0; i < k; i++) {
      const cy = y + step * i + (step - CH) / 2
      seat(first + i, x - CW - 4, cy)
      seat(first + k + i, x + w + 4, cy)
    }
  }
  // Desk with chairs on one side: 'left', 'right' or 'top'.
  const desk = (first, k, x, y, len, side) => {
    const step = len / k
    if (side === 'top') {
      rect(x, y, len, 22, 'table')
      for (let i = 0; i < k; i++) seat(first + i, x + step * i + (step - CW) / 2, y - CH - 4)
    } else {
      rect(x, y, 22, len, 'table')
      for (let i = 0; i < k; i++) seat(first + i, side === 'left' ? x - CW - 4 : x + 26, y + step * i + (step - CH) / 2)
    }
  }
  // Area that cannot be booked (grey, dashed), label lines separated by '|'.
  const area = (x, y, w, h, label, size = 20) => {
    rect(x, y, w, h, 'area')
    const lines = label.split('|')
    lines.forEach((s, i) =>
      text(x + w / 2, y + h / 2 + 7 + (i - (lines.length - 1) / 2) * 24, s, { anchor: 'middle', size, kind: 'area' }),
    )
  }
  const stairs = (x, y, w, h, vertical) => {
    rect(x, y, w, h, 'stairs')
    if (vertical) for (let k = y + 14; k < y + h; k += 14) line(x, k, x + w, k, 'step', 1.5)
    else for (let k = x + 14; k < x + w; k += 14) line(k, y, k, y + h, 'step', 1.5)
  }
  const shelf = (x, y, w, h) => {
    rect(x, y, w, h, 'shelf')
    for (let k = y + 6; k < y + h; k += 9) line(x + 3, k, x + w - 3, k, 'shelf-line', 1.5)
  }
  const door = (x, y, r, dir) => {
    const ey = dir === 'up' ? y - r : y + r
    line(x, y, x, ey, 'ink', 2.5)
    decor.push({ t: 'path', d: `M ${x} ${ey} A ${r} ${r} 0 0 ${dir === 'up' ? 1 : 0} ${x + r} ${y}`, kind: 'door', sw: 1.5 })
  }
  return { decor, places, rect, line, path, text, seat, room, hTable, vTable, desk, area, stairs, shelf, door }
}

function groundFloor() {
  const b = builder()
  b.path('M60,10 H1870 V700 Q1862,792 1700,798 H200 Q68,792 60,700 Z', 'wall', 7)
  // Individual study rooms I-01 … I-20 (top left)
  for (let c = 0; c < 5; c++) {
    for (let r = 0; r < 4; r++) {
      b.room(`I-${pad(c * 4 + r + 1, 2)}`, 100 + c * 78, 28 + r * 64, 70, 58, true)
    }
  }
  b.text(100, 330, 'INDIVIDUAL STUDY ROOMS  I-01 … I-20', { size: 22, bold: true })
  // Accessibility unit (seats 95–100)
  b.line(490, 300, 790, 300)
  b.line(790, 15, 790, 300)
  b.desk(95, 3, 525, 90, 150, 'right')
  b.desk(98, 3, 680, 90, 150, 'left')
  b.text(640, 280, 'ACCESSIBILITY UNIT', { size: 19, bold: true, anchor: 'middle' })
  b.text(600, 62, 'seats 95–100', { size: 17, anchor: 'middle', kind: 'muted' })
  // Reference reading hall (seats 1–94)
  b.hTable(1, 7, 110, 375, 210)
  b.hTable(15, 6, 135, 490, 190)
  b.hTable(27, 5, 135, 640, 150)
  b.vTable(37, 4, 375, 370, 110)
  b.vTable(45, 4, 480, 370, 110)
  b.vTable(53, 4, 585, 370, 110)
  b.vTable(61, 2, 700, 420, 60)
  b.vTable(65, 4, 370, 610, 110)
  b.vTable(73, 8, 470, 545, 200)
  b.desk(89, 3, 98, 625, 90, 'right')
  b.desk(92, 3, 150, 740, 80, 'top')
  ;[555, 615, 672, 730].forEach((x) => b.shelf(x, 530, 26, 180))
  b.text(110, 594, 'REFERENCE READING HALL', { size: 20, bold: true })
  b.stairs(12, 575, 48, 165, true)
  // Centre: WCs, stairs, loan desk, training hall, main entrance
  b.line(790, 300, 790, 340)
  b.line(790, 470, 790, 505)
  b.area(680, 15, 110, 190, 'WC')
  b.stairs(925, 15, 210, 215, true)
  b.text(1030, 255, 'Stairs', { anchor: 'middle', size: 18, kind: 'muted' })
  b.area(1275, 15, 135, 270, 'WC')
  b.area(1420, 15, 445, 270, 'Offices')
  b.path('M960 420 Q1035 350 1110 420', 'loan-desk', 16)
  b.text(1035, 460, 'LOAN AND INFORMATION DESK', { anchor: 'middle', size: 18, bold: true, kind: 'muted' })
  b.area(790, 505, 150, 255, 'Training|hall')
  b.rect(945, 788, 190, 20, 'gap')
  b.line(945, 778, 945, 806, 'ink', 6)
  b.line(1135, 778, 1135, 806, 'ink', 6)
  b.text(1040, 770, '▲ MAIN ENTRANCE', { anchor: 'middle', size: 20, bold: true })
  // Internet access center (right)
  b.line(1135, 293, 1530, 293)
  b.line(1262, 293, 1262, 340)
  b.line(1262, 470, 1262, 515)
  b.vTable(131, 4, 1515, 345, 105)
  b.vTable(139, 4, 1615, 345, 105)
  b.vTable(147, 4, 1720, 345, 105)
  b.desk(101, 4, 1300, 500, 160, 'top')
  b.desk(105, 7, 1520, 520, 225, 'left')
  b.vTable(112, 6, 1610, 570, 175)
  b.desk(124, 7, 1720, 545, 200, 'left')
  b.text(1285, 400, 'INTERNET ACCESS', { size: 20, bold: true })
  b.text(1285, 424, 'CENTER', { size: 20, bold: true })
  b.text(1285, 448, 'seats 101–154', { size: 17, kind: 'muted' })
  b.area(1265, 525, 210, 235, 'Cafeteria')
  // Staff desks
  b.rect(705, 315, 55, 38, 'table')
  b.rect(1405, 312, 55, 38, 'table')
  return { decor: b.decor, places: b.places }
}

function firstFloor() {
  const b = builder()
  b.path('M30,80 H200 Q950,-25 1700,80 H1870 V812 H30 Z', 'wall', 7)
  // Book shelves in the middle of the reading salon
  for (let k = 0; k < 26; k++) b.shelf(265 + k * 52.6, 140, 26, 185)
  // Reading salon tables (seats 155–276)
  b.hTable(155, 5, 100, 185, 140)
  b.hTable(165, 6, 85, 318, 170)
  b.hTable(177, 6, 85, 445, 165)
  b.vTable(189, 4, 335, 392, 100)
  b.vTable(197, 4, 480, 392, 100)
  b.vTable(205, 4, 625, 392, 100)
  b.vTable(213, 1, 772, 50, 36)
  b.vTable(215, 1, 930, 42, 36)
  b.vTable(217, 1, 1088, 50, 36)
  b.vTable(219, 3, 1230, 392, 100)
  b.vTable(225, 3, 1335, 392, 100)
  b.vTable(231, 3, 1440, 392, 100)
  b.vTable(237, 3, 1545, 392, 100)
  b.hTable(243, 6, 1645, 445, 170)
  b.hTable(255, 5, 1660, 185, 140)
  b.hTable(265, 6, 1640, 318, 170)
  // Armchairs in the corners (seats 277–288)
  const arm = (first, x, y, vertical) => {
    for (let i = 0; i < 3; i++) b.seat(first + i, vertical ? x : x + i * 28, vertical ? y + i * 26 : y)
  }
  arm(277, 85, 95, false)
  arm(280, 42, 140, true)
  arm(283, 1735, 95, false)
  arm(286, 1838, 140, true)
  b.text(950, 372, 'READING SALON  seats 155–288', { anchor: 'middle', size: 24, bold: true })
  // Salon entrance and staff desks
  b.line(735, 492, 905, 492)
  b.line(985, 492, 1150, 492)
  b.door(905, 492, 40, 'down')
  b.text(945, 540, 'Salon entrance', { anchor: 'middle', size: 18, kind: 'muted' })
  b.rect(790, 432, 55, 38, 'table')
  b.rect(1045, 432, 55, 38, 'table')
  // Corridor wall and group study rooms (numbers as on the plan: 1–8 right, 9–16 left)
  b.line(55, 548, 735, 548)
  b.line(1150, 548, 1845, 548)
  const rooms = {
    16: [60, 590, 105, 205], 15: [170, 590, 100, 205], 14: [285, 560, 95, 70], 13: [285, 635, 95, 65],
    12: [285, 705, 125, 90], 9: [485, 560, 120, 70], 10: [485, 635, 120, 65], 11: [460, 705, 145, 90],
    8: [1285, 560, 120, 70], 7: [1285, 635, 120, 65], 6: [1285, 705, 140, 90], 3: [1510, 560, 95, 70],
    4: [1510, 635, 95, 65], 5: [1475, 705, 130, 90], 2: [1615, 590, 105, 205], 1: [1730, 590, 110, 205],
  }
  Object.entries(rooms).forEach(([n, [x, y, w, h]]) => b.room(`G-${pad(Number(n), 2)}`, x, y, w, h, h < 100))
  b.text(60, 535, 'GROUP STUDY ROOMS  G-09 … G-16', { size: 19, bold: true })
  b.text(1840, 535, 'GROUP STUDY ROOMS  G-01 … G-08', { size: 19, bold: true, anchor: 'end' })
  b.area(612, 630, 100, 180, 'WC')
  b.area(718, 640, 112, 170, 'Office', 18)
  b.stairs(840, 565, 205, 245, false)
  b.area(1175, 640, 105, 170, 'WC')
  b.rect(902, 672, 80, 28, 'gap')
  b.text(942, 693, 'Stairs', { anchor: 'middle', size: 18, kind: 'muted' })
  return { decor: b.decor, places: b.places }
}

export const FLOOR_PLANS = {
  GROUND: groundFloor(),
  FIRST: firstFloor(),
}
