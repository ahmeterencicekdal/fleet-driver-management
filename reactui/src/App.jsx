import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Driver from './components/driver/Driver'
import Vehicle from './components/vehicle/Vehicle'
import Assignment from './components/assignment/Assignment'
import ImageUpload from './components/image/ImageUpload'
import PdfReport from './components/pdf/PdfReport'
import MyNavbar from './components/MyNavbar'
import Chat from './components/chat/Chat'

export default function App() {
  return (
    <BrowserRouter>
      <MyNavbar />
      <div style={{ padding: '20px' }}>
        <Routes>
          <Route path="/drivers"     element={<Driver />} />
          <Route path="/vehicles"    element={<Vehicle />} />
          <Route path="/assignments" element={<Assignment />} />
          <Route path="/images"      element={<ImageUpload />} />
          <Route path="/pdf"         element={<PdfReport />} />
          <Route path="/chat"        element={<Chat />} />
        </Routes>
      </div>
    </BrowserRouter>
  )
}