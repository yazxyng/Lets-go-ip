import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import ServerNotice from './components/ServerNotice/ServerNotice.jsx'
import Home from './pages/Home/Home.jsx'
import Login from './pages/Login/Login.jsx'
import SignupFlow from './pages/Signup/SignupFlow.jsx'
import Start from './pages/Start/Start.jsx'

function App() {
  return (
    <BrowserRouter>
      <ServerNotice />
      <Routes>
        <Route path="/" element={<Start />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<SignupFlow />} />
        <Route path="/home" element={<Home />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
