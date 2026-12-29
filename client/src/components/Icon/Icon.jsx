import './Icon.css'

// img/icons 폴더의 svg를 파일 이름으로 쓴다. (Google Material Symbols, Apache 2.0)
const files = import.meta.glob('../../img/icons/*.svg', { eager: true, query: '?url', import: 'default' })

/** 색은 글자색(color)을, 크기는 size를 따른다. */
function Icon({ name, size = 24 }) {
  const image = `url("${files[`../../img/icons/${name}.svg`]}")`
  return <span className="icon" aria-hidden="true" style={{ width: size, height: size, maskImage: image, WebkitMaskImage: image }} />
}

export default Icon
