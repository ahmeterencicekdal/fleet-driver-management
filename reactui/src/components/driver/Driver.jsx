import { useEffect, useState } from 'react'
import axios from 'axios'

const API = 'http://localhost:8080/api/drivers'
const IMG = 'http://localhost:8080/api/images/download'

export default function Driver() {
  const [drivers, setDrivers] = useState([])
  const [form, setForm] = useState({ name: '', address: '', phone: '' })
  const [file, setFile] = useState(null)
  const [editId, setEditId] = useState(null)

  const load = () => axios.get(API).then(r => setDrivers(r.data))
  useEffect(() => { load() }, [])

  const save = async () => {
      const formData = new FormData()
      formData.append('name', form.name)
      formData.append('address', form.address)
      formData.append('phone', form.phone)
      if (file) formData.append('file', file)

      if (editId) {
        await axios.put(`${API}/${editId}`, formData)
        setEditId(null)
      } else {
        await axios.post(API, formData)
      }

      setForm({ name: '', address: '', phone: '' })
      setFile(null)
      load()
  }

  const startEdit = (d) => {
    setEditId(d.id)
    setForm({ name: d.name, address: d.address, phone: d.phone })
    setFile(null)
  }

  const cancel = () => {
    setEditId(null)
    setForm({ name: '', address: '', phone: '' })
    setFile(null)
  }

  const del = async (id) => {
      if (!window.confirm('Are you sure you want to delete this driver?')) return
    await axios.delete(`${API}/${id}`)
    load()
  }

  return (
    <div>
      <h2>Drivers</h2>
      <input placeholder="Name"    value={form.name}    onChange={e => setForm({ ...form, name: e.target.value })} />
      <input placeholder="Address" value={form.address} onChange={e => setForm({ ...form, address: e.target.value })} />
      <input placeholder="Phone"   value={form.phone}   onChange={e => setForm({ ...form, phone: e.target.value })} />
      <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                <label style={{ fontSize: '12px', color: '#555' }}>Profile Photo</label>
                <input type="file" accept="image/*" onChange={e => setFile(e.target.files[0])} />
      </div>
      <button onClick={save}>{editId ? 'Update' : 'Add'}</button>
      {editId && <button onClick={cancel}>Cancel</button>}

      <table border="1" style={{ marginTop: '20px', width: '100%' }}>
        <thead>
          <tr><th>ID</th><th>Photo</th><th>Name</th><th>Address</th><th>Phone</th><th>Edit</th><th>Delete</th></tr>
        </thead>
        <tbody>
          {drivers.map(d => (
            <tr key={d.id}>
                <td>{d.id}</td>
                              <td>
                                {d.imageName
                                  ? <img src={`${IMG}/${d.imageName}`} alt="profile" style={{ width: '50px', height: '50px', objectFit: 'cover', borderRadius: '50%' }} />
                                  : 'No photo'}
                </td>
              <td>{d.name}</td><td>{d.address}</td><td>{d.phone}</td>
              <td><button onClick={() => startEdit(d)}>Edit</button></td>
              <td><button onClick={() => del(d.id)}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}