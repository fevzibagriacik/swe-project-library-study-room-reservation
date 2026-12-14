// Example data and simplified floor plans for the wireframes (not production code).
// 324 places as in profile 1.5 and the seed data: S-001 … S-288, I-01 … I-20, G-01 … G-16.
// The plans follow the layout of the floor plans that profile 1.5 is based on (simplified,
// not to scale). Coordinates use a 1900 × 840 drawing area per floor.
// Example availability for Tue 15 Dec 2026, 10:00–12:00 (deterministic, synthetic).
(function () {
  const pad = (n, w) => String(n).padStart(w, "0");
  let seed = 15;
  const rnd = () => { seed = (seed * 1103515245 + 12345) % 2147483648; return seed / 2147483648; };

  const AREAS = [
    { id: "IND", floor: "Ground", name: "Individual study rooms" },
    { id: "REF", floor: "Ground", name: "Reference reading hall" },
    { id: "PC", floor: "Ground", name: "Internet access center: computer desks" },
    { id: "TAB", floor: "Ground", name: "Internet access center: study tables" },
    { id: "SAL", floor: "First", name: "Reading salon" },
    { id: "G4", floor: "First", name: "Group rooms for 4 people" },
    { id: "G6", floor: "First", name: "Group rooms for 6 people" },
    { id: "G8", floor: "First", name: "Group rooms for 8 people" },
  ];

  const places = [];
  for (let i = 1; i <= 288; i++) {
    const area = i <= 100 ? "REF" : i <= 130 ? "PC" : i <= 154 ? "TAB" : "SAL";
    places.push({ code: "S-" + pad(i, 3), n: i, area, cap: 1, acc: i >= 95 && i <= 100,
      state: rnd() < 0.17 ? "free" : "booked" });
  }
  for (let i = 1; i <= 20; i++) {
    places.push({ code: "I-" + pad(i, 2), n: i, area: "IND", cap: 1, state: rnd() < 0.25 ? "free" : "booked" });
  }
  const gcap = (i) => (i === 1 || i === 16 ? 8 : i === 2 || i === 15 ? 6 : 4);
  const gfree = [3, 7, 12, 15];
  for (let i = 1; i <= 16; i++) {
    places.push({ code: "G-" + pad(i, 2), n: i, area: "G" + gcap(i), cap: gcap(i),
      state: i === 5 ? "closed" : gfree.includes(i) ? "free" : "booked" });
  }
  const byCode = Object.fromEntries(places.map((p) => [p.code, p]));
  ["S-012", "S-096", "S-160", "I-07"].forEach((c) => (byCode[c].state = "free"));
  byCode["I-02"].state = "closed";

  const count = (filter) => {
    const list = places.filter(filter);
    return { free: list.filter((p) => p.state === "free").length, all: list.length };
  };

  // ---------- SVG helpers (drawing area 1900 × 840) ----------
  const FONT = "Segoe UI, Arial, sans-serif";
  // Colour theme of the wireframes (blue, client review 2026-12-14). The colours of free, booked
  // and closed places come from wireframe.css (--plan-*), so the legends and the plans match.
  // Dark mode (html.dark, see theme.js) uses DARK and maps the plain greys of the drawing.
  const css = (v, d) => (getComputedStyle(document.documentElement).getPropertyValue(v).trim() || d);
  const DARKMODE = document.documentElement.classList.contains("dark");
  const LIGHT = { table: "#EDF1F6", tableLine: "#8795A6", area: "#F0F3F7", areaLine: "#B9C4D1", areaText: "#748194", wall: "#2B3A4C",
    inner: "#B0BCCB", bookedText: "#233142", text: "#1E2A38", muted: "#5D6B7C", selected: "#173E66", shelf: "#F4EFE6" };
  const DARK = { table: "#313849", tableLine: "#7D889C", area: "#2B3140", areaLine: "#4A5366", areaText: "#9AA6B8", wall: "#A9B6CC",
    inner: "#4A5366", bookedText: "#C9D1DD", text: "#E3E8F0", muted: "#9AA6B8", selected: "#F5E27A", shelf: "#3A3528" };
  const THEME = Object.assign({}, DARKMODE ? DARK : LIGHT, {
    free: css("--plan-free", "#E3EEFA"), freeLine: css("--plan-free-line", "#2F5D8A"), booked: css("--plan-booked", "#B7C0CB"),
    closedBg: css("--plan-closed", "#FFF3DC"), closedLine: css("--plan-closed-line", "#D98E04"),
    selected: css("--plan-selected", DARKMODE ? DARK.selected : LIGHT.selected) });
  // Plain colours used in the drawing → dark mode colours (paper, ink, grey text, thin lines).
  const DARKMAP = { "#fff": "#262B38", "#222": "#C9D1DD", "#555": "#9AA6B8", "#666": "#9AA6B8", "#999": "#5A6478", "#aaa": "#5A6478", "#dedede": "#313849" };
  const darken = (svg) => (DARKMODE ? svg.replace(/"(#fff|#222|#555|#666|#999|#aaa|#dedede)"/g, (m, c) => '"' + DARKMAP[c] + '"') : svg);
  let TH = THEME, HID = "hatch0", drawCount = 0;
  const DEFS_ = () => `<defs><pattern id="${HID}" width="10" height="10" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">
    <rect width="10" height="10" fill="${TH.closedBg}"/><line x1="0" y1="0" x2="0" y2="10" stroke="${TH.closedLine}" stroke-width="3"/></pattern></defs>`;
  const fill = (p) => (p.state === "free" ? TH.free : p.state === "closed" ? `url(#${HID})` : TH.booked);
  const txt = (x, y, s, o = {}) =>
    `<text x="${x}" y="${y}" font-size="${o.size || 20}" font-weight="${o.bold ? 700 : 400}" fill="${o.fill || TH.text}" text-anchor="${o.anchor || "start"}" font-family="${FONT}">${s}</text>`;
  const rect = (x, y, w, h, o = {}) =>
    `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${o.fill || "none"}" stroke="${o.stroke || "#222"}" stroke-width="${o.sw || 2}"${o.dash ? ` stroke-dasharray="${o.dash}"` : ""}${o.rx ? ` rx="${o.rx}"` : ""}/>`;
  const line = (x1, y1, x2, y2, sw = 8, c = TH.inner) => `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${c}" stroke-width="${sw}"/>`;
  const S = (n) => byCode["S-" + pad(n, 3)];
  let SEL = null;

  const CW = 20, CH = 18;
  function chair(n, x, y) {
    const p = S(n);
    return rect(x, y, CW, CH, { fill: fill(p), stroke: p.state === "free" ? TH.freeLine : TH.tableLine, sw: SEL === p.code ? 6 : 1.5, rx: 4 }) +
      (p.acc ? `<circle cx="${x + CW / 2}" cy="${y + CH / 2}" r="4" fill="${p.state === "free" ? TH.freeLine : "#fff"}"/>` : "") +
      (SEL === p.code ? `<circle cx="${x + CW / 2}" cy="${y + CH / 2}" r="26" fill="none" stroke="${TH.selected}" stroke-width="5"/>` : "");
  }
  const tableFill = () => ({ fill: TH.table, stroke: TH.tableLine, sw: 2 });
  // Horizontal table: k chairs on the top side, k on the bottom side (top row first).
  function hTable(first, k, x, y, w, h = 36) {
    let s = rect(x, y, w, h, tableFill());
    const step = w / k;
    for (let i = 0; i < k; i++) {
      const cx = x + step * i + (step - CW) / 2;
      s += chair(first + i, cx, y - CH - 4) + chair(first + k + i, cx, y + h + 4);
    }
    return s;
  }
  // Vertical table: k chairs on the left side, k on the right side (left column first).
  function vTable(first, k, x, y, h, w = 36) {
    let s = rect(x, y, w, h, tableFill());
    const step = h / k;
    for (let i = 0; i < k; i++) {
      const cy = y + step * i + (step - CH) / 2;
      s += chair(first + i, x - CW - 4, cy) + chair(first + k + i, x + w + 4, cy);
    }
    return s;
  }
  // Desk with chairs on one side: side = "left" | "right" | "top".
  function desk(first, k, x, y, len, side) {
    let s = "";
    if (side === "top") {
      s += rect(x, y, len, 22, tableFill());
      const step = len / k;
      for (let i = 0; i < k; i++) s += chair(first + i, x + step * i + (step - CW) / 2, y - CH - 4);
    } else {
      s += rect(x, y, 22, len, tableFill());
      const step = len / k;
      for (let i = 0; i < k; i++) s += chair(first + i, side === "left" ? x - CW - 4 : x + 26, y + step * i + (step - CH) / 2);
    }
    return s;
  }
  function room(p, x, y, w, h, o = {}) {
    const dark = p.state === "booked", sel = SEL === p.code;
    let s = rect(x, y, w, h, { fill: fill(p), stroke: sel ? TH.selected : p.state === "free" ? TH.freeLine : TH.tableLine, sw: sel ? 8 : 2.5 });
    const cx = x + w / 2, cy = y + h / 2;
    if (p.state === "closed") {
      const bw = Math.min(90, w - 10);
      s += rect(cx - bw / 2, cy - 14, bw, 26, { fill: "#fff", stroke: "#222", sw: 2 }) + txt(cx, cy + 5, "closed", { anchor: "middle", size: w < 100 ? 15 : 18 });
    } else {
      s += txt(cx, cy + (o.small ? 7 : -2), o.label || p.code, { anchor: "middle", bold: true, size: o.small ? 18 : 24, fill: dark ? TH.bookedText : TH.text });
      if (p.cap > 1) s += txt(cx, cy + 24, p.cap + " people", { anchor: "middle", size: 17, fill: dark ? TH.bookedText : TH.muted });
    }
    return s;
  }
  const area = (x, y, w, h, label, o = {}) =>
    rect(x, y, w, h, { fill: TH.area, stroke: TH.areaLine, sw: 2, dash: "10 6" }) +
    (label || "").split("|").map((t, i, a) => txt(x + w / 2, y + h / 2 + 7 + (i - (a.length - 1) / 2) * 24, t, { anchor: "middle", size: o.size || 20, fill: TH.areaText })).join("");
  const stairs = (x, y, w, h, vertical) => {
    let s = rect(x, y, w, h, { fill: "#fff", stroke: "#666", sw: 2 });
    if (vertical) for (let k = y + 14; k < y + h; k += 14) s += `<line x1="${x}" y1="${k}" x2="${x + w}" y2="${k}" stroke="#999" stroke-width="1.5"/>`;
    else for (let k = x + 14; k < x + w; k += 14) s += `<line x1="${k}" y1="${y}" x2="${k}" y2="${y + h}" stroke="#999" stroke-width="1.5"/>`;
    return s;
  };
  const shelf = (x, y, w, h) => {
    let s = rect(x, y, w, h, { fill: TH.shelf, stroke: TH.tableLine, sw: 2 });
    for (let k = y + 6; k < y + h; k += 9) s += `<line x1="${x + 3}" y1="${k}" x2="${x + w - 3}" y2="${k}" stroke="#aaa" stroke-width="1.5"/>`;
    return s;
  };
  const door = (x, y, r, dir) => { // quarter arc, dir: "up" | "down"
    const ey = dir === "up" ? y - r : y + r;
    return `<line x1="${x}" y1="${y}" x2="${x}" y2="${ey}" stroke="#222" stroke-width="2.5"/>` +
      `<path d="M ${x} ${ey} A ${r} ${r} 0 0 ${dir === "up" ? 1 : 0} ${x + r} ${y}" fill="none" stroke="#222" stroke-width="1.5" stroke-dasharray="5 4"/>`;
  };

  // ---------- Ground floor ----------
  function ground() {
    let s = DEFS_();
    s += `<path d="M60,10 H1870 V700 Q1862,792 1700,798 H200 Q68,792 60,700 Z" fill="#fff" stroke="${TH.wall}" stroke-width="7"/>`;
    // Individual study rooms I-01 … I-20 (top left)
    for (let c = 0; c < 5; c++) for (let r = 0; r < 4; r++) {
      const p = byCode["I-" + pad(c * 4 + r + 1, 2)];
      s += room(p, 100 + c * 78, 28 + r * 64, 70, 58, { small: true, label: p.code });
    }
    s += txt(100, 330, "INDIVIDUAL STUDY ROOMS  I-01 … I-20", { size: 22, bold: true });
    // Accessibility unit (seats 95–100)
    s += line(490, 300, 790, 300) + line(790, 15, 790, 300);
    s += desk(95, 3, 525, 90, 150, "right") + desk(98, 3, 680, 90, 150, "left");
    s += txt(640, 280, "ACCESSIBILITY UNIT", { size: 19, bold: true, anchor: "middle" }) + txt(600, 62, "seats 95–100", { size: 17, anchor: "middle", fill: "#555" });
    // Reference reading hall (seats 1–94)
    s += hTable(1, 7, 110, 375, 210) + hTable(15, 6, 135, 490, 190) + hTable(27, 5, 135, 640, 150);
    s += vTable(37, 4, 375, 370, 110) + vTable(45, 4, 480, 370, 110) + vTable(53, 4, 585, 370, 110) + vTable(61, 2, 700, 420, 60);
    s += vTable(65, 4, 370, 610, 110) + vTable(73, 8, 470, 545, 200);
    s += desk(89, 3, 98, 625, 90, "right").replace(/fill="#dedede"/g, 'fill="#fff"') + desk(92, 3, 150, 740, 80, "top").replace(/fill="#dedede"/g, 'fill="#fff"');
    [555, 615, 672, 730].forEach((x) => (s += shelf(x, 530, 26, 180)));
    s += txt(110, 594, "REFERENCE READING HALL", { size: 20, bold: true });
    s += stairs(12, 575, 48, 165, true);
    // Centre: WCs, stairs, loan desk, training hall, main entrance
    s += line(790, 300, 790, 340) + line(790, 470, 790, 505);
    s += area(680, 15, 110, 190, "WC") + stairs(925, 15, 210, 215, true) + txt(1030, 255, "Stairs", { anchor: "middle", size: 18, fill: "#666" });
    s += area(1275, 15, 135, 270, "WC") + area(1420, 15, 445, 270, "Offices");
    s += `<path d="M960 420 Q1035 350 1110 420" fill="none" stroke="${TH.tableLine}" stroke-width="16"/>` +
      txt(1035, 460, "LOAN AND INFORMATION DESK", { anchor: "middle", size: 18, bold: true, fill: "#555" });
    s += area(790, 505, 150, 255, "Training|hall");
    s += rect(945, 788, 190, 20, { fill: "#fff", stroke: "#fff" }) + line(945, 778, 945, 806, 6, "#222") + line(1135, 778, 1135, 806, 6, "#222");
    s += txt(1040, 770, "▲ MAIN ENTRANCE", { anchor: "middle", size: 20, bold: true });
    // Internet access center (right)
    s += line(1135, 293, 1530, 293) + line(1262, 293, 1262, 340) + line(1262, 470, 1262, 515);
    s += vTable(131, 4, 1515, 345, 105) + vTable(139, 4, 1615, 345, 105) + vTable(147, 4, 1720, 345, 105);
    s += desk(101, 4, 1300, 500, 160, "top") + desk(105, 7, 1520, 520, 225, "left") + vTable(112, 6, 1610, 570, 175) + desk(124, 7, 1720, 545, 200, "left");
    s += txt(1285, 400, "INTERNET ACCESS", { size: 20, bold: true }) + txt(1285, 424, "CENTER", { size: 20, bold: true }) + txt(1285, 448, "seats 101–154", { size: 17, fill: "#555" });
    s += area(1265, 525, 210, 235, "Cafeteria");
    [[705, 315], [1405, 312]].forEach(([x, y]) => (s += rect(x, y, 55, 38, { fill: TH.table, stroke: TH.tableLine })));
    return s;
  }

  // ---------- First floor ----------
  function first() {
    let s = DEFS_();
    s += `<path d="M30,80 H200 Q950,-25 1700,80 H1870 V812 H30 Z" fill="#fff" stroke="${TH.wall}" stroke-width="7"/>`;
    // Book shelves in the middle of the reading salon
    for (let k = 0; k < 26; k++) s += shelf(265 + k * 52.6, 140, 26, 185);
    // Reading salon tables (seats 155–288)
    s += hTable(155, 5, 100, 185, 140) + hTable(165, 6, 85, 318, 170) + hTable(177, 6, 85, 445, 165);
    s += vTable(189, 4, 335, 392, 100) + vTable(197, 4, 480, 392, 100) + vTable(205, 4, 625, 392, 100);
    s += vTable(213, 1, 772, 50, 36) + vTable(215, 1, 930, 42, 36) + vTable(217, 1, 1088, 50, 36);
    s += vTable(219, 3, 1230, 392, 100) + vTable(225, 3, 1335, 392, 100) + vTable(231, 3, 1440, 392, 100) + vTable(237, 3, 1545, 392, 100);
    s += hTable(243, 6, 1645, 445, 170) + hTable(255, 5, 1660, 185, 140) + hTable(265, 6, 1640, 318, 170);
    // Armchairs in the corners (12 seats)
    const arm = (first, x, y, vertical) => { let a = ""; for (let i = 0; i < 3; i++) a += chair(first + i, vertical ? x : x + i * 28, vertical ? y + i * 26 : y); return a; };
    s += arm(277, 85, 95, false) + arm(280, 42, 140, true) + arm(283, 1735, 95, false) + arm(286, 1838, 140, true);
    s += txt(950, 372, "READING SALON  seats 155–288", { anchor: "middle", size: 24, bold: true });
    // Salon entrance and staff desks
    s += line(735, 492, 905, 492) + line(985, 492, 1150, 492) + door(905, 492, 40, "down") + txt(945, 540, "Salon entrance", { anchor: "middle", size: 18, fill: "#555" });
    [[790, 432], [1045, 432]].forEach(([x, y]) => (s += rect(x, y, 55, 38, { fill: TH.table, stroke: TH.tableLine })));
    // Corridor wall and group study rooms (numbers as on the plan: 1–8 right, 9–16 left)
    s += line(55, 548, 735, 548) + line(1150, 548, 1845, 548);
    const R = { 16: [60, 590, 105, 205], 15: [170, 590, 100, 205], 14: [285, 560, 95, 70], 13: [285, 635, 95, 65], 12: [285, 705, 125, 90],
      9: [485, 560, 120, 70], 10: [485, 635, 120, 65], 11: [460, 705, 145, 90],
      8: [1285, 560, 120, 70], 7: [1285, 635, 120, 65], 6: [1285, 705, 140, 90], 3: [1510, 560, 95, 70], 4: [1510, 635, 95, 65],
      5: [1475, 705, 130, 90], 2: [1615, 590, 105, 205], 1: [1730, 590, 110, 205] };
    Object.entries(R).forEach(([n, [x, y, w, h]]) => { s += room(byCode["G-" + pad(+n, 2)], x, y, w, h, { small: h < 100 }); });
    s += txt(60, 535, "GROUP STUDY ROOMS  G-09 … G-16", { size: 19, bold: true }) + txt(1840, 535, "GROUP STUDY ROOMS  G-01 … G-08", { size: 19, bold: true, anchor: "end" });
    s += area(612, 630, 100, 180, "WC") + area(718, 640, 112, 170, "Office", { size: 18 }) + stairs(840, 565, 205, 245, false) + area(1175, 640, 105, 170, "WC");
    s += rect(902, 672, 80, 28, { fill: "#fff", stroke: "#fff" }) + txt(942, 693, "Stairs", { anchor: "middle", size: 18, fill: "#666" });
    return s;
  }

  window.LIB = {
    AREAS, places, byCode, count,
    areaCount: (id) => count((p) => p.area === id),
    floorCount: (f) => count((p) => AREAS.find((a) => a.id === p.area).floor === f),
    THEME,
    draw(el, floor, sel, theme) { SEL = sel || null; TH = Object.assign({}, THEME, theme || {}); HID = "hatch" + drawCount++; el.setAttribute("viewBox", "0 0 1900 840"); el.innerHTML = darken(floor === "First" ? first() : ground()); },
    fill: (root) => root.querySelectorAll("[data-count]").forEach((e) => {
      const [kind, id] = e.dataset.count.split(":");
      const c = kind === "area" ? LIB.areaCount(id) : kind === "floor" ? LIB.floorCount(id)
        : kind === "type" ? count((p) => p.code.startsWith(id)) : count(() => true);
      e.textContent = e.dataset.fmt === "free" ? c.free : e.dataset.fmt === "all" ? c.all : `${c.free} of ${c.all}`;
    }),
  };
})();
