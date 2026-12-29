import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import AppLayout from './components/AppLayout/AppLayout.jsx'
import ServerNotice from './components/ServerNotice/ServerNotice.jsx'
import Home from './pages/Home/Home.jsx'
import Login from './pages/Login/Login.jsx'
import My from './pages/My/My.jsx'
import Search from './pages/Search/Search.jsx'
import SignupFlow from './pages/Signup/SignupFlow.jsx'
import Soon from './pages/Soon/Soon.jsx'
import Start from './pages/Start/Start.jsx'

function App() {
  return (
    <BrowserRouter>
      <ServerNotice />
      <Routes>
        <Route path="/" element={<Start />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<SignupFlow />} />
        <Route element={<AppLayout />}>
          <Route path="/home" element={<Home />} />
          <Route path="/search" element={<Search />} />
          <Route path="/plan" element={<Soon title="플랜" />} />
          <Route path="/prepare" element={<Soon title="준비" />} />
          <Route path="/my" element={<My />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
