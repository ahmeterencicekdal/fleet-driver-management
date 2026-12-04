import { useEffect, useState } from 'react'
import axios from 'axios'

const API = 'http://localhost:8080/api/images'

export default function ImageUpload() {
  const [images, setImages] = useState([])
  const [file, setFile] = useState(null)

  const load = () => axios.get(`${API}/list`).then(r => setImages(r.data))
  useEffect(() => { load() }, [])

  const upload = async () => {
    if (!file) return
    const formData = new FormData()
    formData.append('file', file)
    await axios.post(`${API}/upload`, formData)
    setFile(null)
    load()
  }

  return (
    <div>
      <h2>Image Upload</h2>
      <input
        type="file"
        onChange={e => setFile(e.target.files[0])}
      />
      <button onClick={upload}>Upload</button>

      <table border="1" style={{ marginTop: '20px', width: '100%' }}>
        <thead>
          <tr>
            <th>Filename</th>
            <th>Preview (HDFS)</th>
            <th>Download</th>
          </tr>
        </thead>
        <tbody>
          {images.map(img => (
            <tr key={img}>
              <td>{img}</td>
              <td>
                <img
                  src={`${API}/download/${img}`}
                  alt={img}
                  style={{ width: '60px', height: '60px', objectFit: 'cover' }}
                />
              </td>
              <td>
                <a href={`${API}/download/${img}`} target="_blank" rel="noreferrer">
                  <button>Download</button>
                </a>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}