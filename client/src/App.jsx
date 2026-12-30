import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import AppLayout from './components/AppLayout/AppLayout.jsx'
import ServerNotice from './components/ServerNotice/ServerNotice.jsx'
import Contact from './pages/Contact/Contact.jsx'
import Faq from './pages/Faq/Faq.jsx'
import Home from './pages/Home/Home.jsx'
import Login from './pages/Login/Login.jsx'
import Materials from './pages/Materials/Materials.jsx'
import My from './pages/My/My.jsx'
import MyEdit from './pages/MyEdit/MyEdit.jsx'
import Plan from './pages/Plan/Plan.jsx'
import Prepare from './pages/Prepare/Prepare.jsx'
import PrepareTrack from './pages/Prepare/PrepareTrack.jsx'
import Search from './pages/Search/Search.jsx'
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
        <Route element={<AppLayout />}>
          <Route path="/home" element={<Home />} />
          <Route path="/search" element={<Search />} />
          <Route path="/plan" element={<Plan />} />
          <Route path="/prepare" element={<Prepare />} />
          <Route path="/prepare/application" element={<PrepareTrack key="application" title="원서" />} />
          <Route path="/prepare/interview" element={<PrepareTrack key="interview" title="면접" interview />} />
          <Route path="/materials" element={<Materials />} />
          <Route path="/my" element={<My />} />
          <Route path="/my/edit" element={<MyEdit />} />
          <Route path="/my/faq" element={<Faq />} />
          <Route path="/my/contact" element={<Contact />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
