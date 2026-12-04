import { useEffect, useState } from 'react'
import axios from 'axios'

const API         = 'http://localhost:8080/api/assignments'
const DRIVER_API  = 'http://localhost:8080/api/drivers'
const VEHICLE_API = 'http://localhost:8080/api/vehicles'

export default function Assignment() {
  const [assignments, setAssignments] = useState([])
  const [drivers, setDrivers]         = useState([])
  const [vehicles, setVehicles]       = useState([])
  const [form, setForm] = useState({ driverId: '', vehicleId: '', assignedDate: '', returnDate: '' })
  const [editId, setEditId] = useState(null)

  const load = () => axios.get(API).then(r => setAssignments(r.data))

  useEffect(() => {
    load()
    axios.get(DRIVER_API).then(r => setDrivers(r.data))
    axios.get(VEHICLE_API).then(r => setVehicles(r.data))
  }, [])

  const save = async () => {
    const body = {
      driver:       { id: form.driverId },
      vehicle:      { id: form.vehicleId },
      assignedDate: form.assignedDate,
      returnDate:   form.returnDate
    }
    if (editId) {
      await axios.put(`${API}/${editId}`, body)
      setEditId(null)
    } else {
      await axios.post(API, body)
    }
    setForm({ driverId: '', vehicleId: '', assignedDate: '', returnDate: '' })
    load()
  }

  const startEdit = (a) => {
    setEditId(a.id)
    setForm({
      driverId:     a.driver?.id,
      vehicleId:    a.vehicle?.id,
      assignedDate: a.assignedDate,
      returnDate:   a.returnDate
    })
  }

  const cancel = () => {
    setEditId(null)
    setForm({ driverId: '', vehicleId: '', assignedDate: '', returnDate: '' })
  }

  const del = async (id) => {
      if (!window.confirm('Are you sure you want to delete this assignment?')) return
    await axios.delete(`${API}/${id}`)
    load()
  }

  return (
    <div>
      <h2>Assignments</h2>
      <select value={form.driverId} onChange={e => setForm({ ...form, driverId: e.target.value })}>
        <option value="">Select Driver</option>
        {drivers.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
      </select>
      <select value={form.vehicleId} onChange={e => setForm({ ...form, vehicleId: e.target.value })}>
        <option value="">Select Vehicle</option>
        {vehicles.map(v => <option key={v.id} value={v.id}>{v.brand} {v.model}</option>)}
      </select>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                <label style={{ fontSize: '12px', color: '#555' }}>Assigned Date</label>
                <input type="date" value={form.assignedDate} onChange={e => setForm({ ...form, assignedDate: e.target.value })} />
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                <label style={{ fontSize: '12px', color: '#555' }}>Return Date</label>
                <input type="date" value={form.returnDate} onChange={e => setForm({ ...form, returnDate: e.target.value })} />
              </div>
      <button onClick={save}>{editId ? 'Update' : 'Assign'}</button>
      {editId && <button onClick={cancel}>Cancel</button>}

      <table border="1" style={{ marginTop: '20px', width: '100%' }}>
        <thead>
          <tr><th>ID</th><th>Driver</th><th>Vehicle</th><th>Assigned Date</th><th>Return Date</th><th>Edit</th><th>Delete</th></tr>
        </thead>
        <tbody>
          {assignments.map(a => (
            <tr key={a.id}>
              <td>{a.id}</td>
              <td>{a.driver?.name}</td>
              <td>{a.vehicle?.brand} {a.vehicle?.model}</td>
              <td>{a.assignedDate}</td>
              <td>{a.returnDate}</td>
              <td><button onClick={() => startEdit(a)}>Edit</button></td>
              <td><button onClick={() => del(a.id)}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}