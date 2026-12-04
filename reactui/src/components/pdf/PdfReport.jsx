export default function PdfReport() {
  const download = () => {
    window.open('http://localhost:8080/api/pdf/drivers', '_blank')
  }

  return (
    <div>
      <h2>PDF Report</h2>
      <button onClick={download}>Download Driver Report (PDF)</button>
    </div>
  )
}