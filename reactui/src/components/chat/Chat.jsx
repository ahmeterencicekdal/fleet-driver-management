import { useState } from 'react'
import axios from 'axios'

const CHAT_API = 'http://localhost:8080/api/chat'

export default function Chat() {
  const [prompt, setPrompt] = useState('')
  const [messages, setMessages] = useState([])
  const [loading, setLoading] = useState(false)

  const sendMessage = async () => {
    if (!prompt.trim()) return

    const userMessage = { sender: 'Sen', text: prompt }
    setMessages(prev => [...prev, userMessage])
    setPrompt('')
    setLoading(true)

    try {
      const res = await axios.post(CHAT_API, { prompt: userMessage.text })
      const botMessage = { sender: 'Llama 3.2', text: res.data.reply }
      setMessages(prev => [...prev, botMessage])
    } catch {
      setMessages(prev => [
        ...prev,
        { sender: 'Sistem', text: 'Hata: Ollama veya Backend bağlantısı kurulamadı.' }
      ])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{ maxWidth: '700px', margin: '20px auto' }}>
      <h2>Ollama (Llama 3.2) AI Chat</h2>

      <div
        style={{
          border: '1px solid #ccc',
          borderRadius: '8px',
          padding: '15px',
          height: '350px',
          overflowY: 'auto',
          marginBottom: '15px',
          backgroundColor: '#f9f9f9'
        }}
      >
        {messages.length === 0 && (
          <p style={{ color: '#777' }}>Henüz mesaj yok. Llama 3.2 modeline bir soru sor!</p>
        )}
        {messages.map((m, i) => (
          <div
            key={i}
            style={{
              marginBottom: '12px',
              textAlign: m.sender === 'Sen' ? 'right' : 'left'
            }}
          >
            <strong>{m.sender}: </strong>
            <span
              style={{
                display: 'inline-block',
                padding: '8px 12px',
                borderRadius: '6px',
                backgroundColor: m.sender === 'Sen' ? '#d1e7dd' : '#e2e3e5',
                maxWidth: '80%',
                whiteSpace: 'pre-wrap'
              }}
            >
              {m.text}
            </span>
          </div>
        ))}
        {loading && <p><em>Llama 3.2 düşünüyor...</em></p>}
      </div>

      <div style={{ display: 'flex', gap: '10px' }}>
        <input
          type="text"
          value={prompt}
          onChange={e => setPrompt(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && sendMessage()}
          placeholder="Mesajınızı yazın..."
          style={{ flex: 1, padding: '10px' }}
        />
        <button onClick={sendMessage} disabled={loading} style={{ padding: '10px 20px' }}>
          Gönder
        </button>
      </div>
    </div>
  )
}