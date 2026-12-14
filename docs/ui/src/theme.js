// Dark mode for the wireframes: open a page with ?dark (render.sh does this for the *-dark.png files).
// In the application the choice comes from the switch in the menu bar and is kept in the browser.
if (/[?&]dark\b/.test(location.search)) document.documentElement.classList.add("dark");
