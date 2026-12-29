import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import './styles/common.css'
import App from './App.jsx'
import ServerGate from './components/ServerGate/ServerGate.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ServerGate>
      <App />
    </ServerGate>
  </StrictMode>,
)
