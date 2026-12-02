# lms-front

React + Vite frontend for the Library Study Room Reservation System.

## Requirements
- Node.js 20.19+ or 22.12+
- Backend (`lms-back`) running on http://localhost:8080
## Requirements
- Node.js 20.19+ or 22.12+
- Backend (`lms-back`) running on http://localhost:8080

## Commands
```
npm install      # install dependencies
npm run dev      # start dev server on http://localhost:5173
npm run lint     # run ESLint
npm run build    # production build
```

## Backend connection
In development, requests starting with `/api` are forwarded to
http://localhost:8080 by the Vite proxy (`vite.config.js`).