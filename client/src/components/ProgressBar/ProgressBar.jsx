import './ProgressBar.css'

/** 얼마나 했는지 보여주는 글과 막대 */
function ProgressBar({ label, done, total }) {
  const percent = total ? Math.round((done / total) * 100) : 0

  return (
    <>
      <p className="progress-count">{label} {done} / {total} 완료 <span>{percent}%</span></p>
      <div className="progress-bar" aria-hidden="true"><div style={{ width: `${percent}%` }} /></div>
    </>
  )
}

export default ProgressBar
