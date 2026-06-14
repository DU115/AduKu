/**
 * 生成 TabBar PNG 图标
 * 使用纯 Node.js 生成最小化的 PNG 图标
 */

const fs = require('fs')
const path = require('path')

const outputDir = path.join(__dirname, 'src/static/tabbar')

// 确保目录存在
if (!fs.existsSync(outputDir)) {
  fs.mkdirSync(outputDir, { recursive: true })
}

// 最小 PNG 文件 (1x1 像素，灰色和橙色)
// 这是 PNG 文件的二进制数据
function createMinimalPNG(r, g, b) {
  // PNG 文件头
  const header = Buffer.from([
    0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, // PNG signature
    0x00, 0x00, 0x00, 0x0D, // IHDR length
    0x49, 0x48, 0x44, 0x52, // IHDR
    0x00, 0x00, 0x00, 0x01, // width: 1
    0x00, 0x00, 0x00, 0x01, // height: 1
    0x08, 0x02,             // bit depth: 8, color type: 2 (RGB)
    0x00, 0x00, 0x00,       // compression, filter, interlace
    0x90, 0x77, 0x53, 0xDE, // CRC
    0x00, 0x00, 0x00, 0x0C, // IDAT length
    0x49, 0x44, 0x41, 0x54, // IDAT
    0x08, 0xD7,             // zlib header
    0x63, 0xF8, 0xCF, 0xC0, 0x00, 0x00, 0x01, 0x01, 0x01, 0x00, // compressed data
    0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, // padding
    0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44, 0xAE, 0x42, 0x60, 0x82 // IEND
  ])
  return header
}

// 创建简单的占位 PNG
// 实际项目中应使用设计好的图标
const normalColor = [153, 153, 153] // #999
const activeColor = [255, 107, 53]  // #ff6b35

const icons = ['home', 'category', 'cart', 'my']

icons.forEach(name => {
  // Normal icon
  const normalPath = path.join(outputDir, `${name}.png`)
  fs.writeFileSync(normalPath, createMinimalPNG(...normalColor))
  console.log(`Created: ${normalPath}`)

  // Active icon
  const activePath = path.join(outputDir, `${name}-active.png`)
  fs.writeFileSync(activePath, createMinimalPNG(...activeColor))
  console.log(`Created: ${activePath}`)
})

console.log('\n✅ PNG icons created!')
console.log('These are placeholder icons. Replace with proper designed icons for production.')
console.log('Recommended size: 81x81px PNG with transparent background')
