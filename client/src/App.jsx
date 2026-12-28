import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import Start from './pages/Start/Start.jsx'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Start />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
