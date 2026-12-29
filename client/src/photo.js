const WIDTH = 360
const HEIGHT = 480

/**
 * 고른 사진의 가운데를 3:4로 자르고 작게 줄여 base64 JPEG로 바꾼다.
 * 새로 그린 그림이라 원본에 들어 있던 촬영 위치 같은 정보는 남지 않는다.
 */
export async function shrinkPhoto(file) {
  let image
  try {
    image = await createImageBitmap(file, { imageOrientation: 'from-image' })
  } catch {
    throw new Error('이 사진은 열 수 없어요. 다른 사진을 골라주세요.')
  }
  const canvas = document.createElement('canvas')
  canvas.width = WIDTH
  canvas.height = HEIGHT
  const context = canvas.getContext('2d')
  // 투명한 부분이 검게 나오지 않게 한다.
  context.fillStyle = '#ffffff'
  context.fillRect(0, 0, WIDTH, HEIGHT)
  const scale = Math.max(WIDTH / image.width, HEIGHT / image.height)
  const width = image.width * scale
  const height = image.height * scale
  context.imageSmoothingQuality = 'high'
  context.drawImage(image, (WIDTH - width) / 2, (HEIGHT - height) / 2, width, height)
  image.close()
  return canvas.toDataURL('image/jpeg', 0.8).split(',')[1]
}
