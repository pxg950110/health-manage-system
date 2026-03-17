const fs = require('fs');
const path = require('path');
const { PNG } = require('pngjs');

// 图标尺寸
const ICON_SIZE = 81;
const ACTIVE_COLOR = '#00d4aa'; // 主题色 (0, 212, 170)
const NORMAL_COLOR = '#999999'; // 普通状态颜色 (153, 153, 153)

// 颜色解析
function hexToRgb(hex) {
  const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
  return result ? {
    r: parseInt(result[1], 16),
    g: parseInt(result[2], 16),
    b: parseInt(result[3], 16)
  } : { r: 0, g: 0, b: 0 };
}

const activeRgb = hexToRgb(ACTIVE_COLOR);
const normalRgb = hexToRgb(NORMAL_COLOR);

// 图标输出目录
const iconsDir = path.join(__dirname, 'assets', 'icons');

// 确保目录存在
if (!fs.existsSync(iconsDir)) {
  fs.mkdirSync(iconsDir, { recursive: true });
}

// 画点函数
function setPixel(png, x, y, r, g, b, alpha = 255) {
  if (x < 0 || x >= ICON_SIZE || y < 0 || y >= ICON_SIZE) return;
  const idx = (y * ICON_SIZE + x) << 2;
  png.data[idx] = r;
  png.data[idx + 1] = g;
  png.data[idx + 2] = b;
  png.data[idx + 3] = alpha;
}

// 画线函数 (Bresenham算法)
function drawLine(png, x0, y0, x1, y1, color, alpha = 255) {
  const dx = Math.abs(x1 - x0);
  const dy = Math.abs(y1 - y0);
  const sx = x0 < x1 ? 1 : -1;
  const sy = y0 < y1 ? 1 : -1;
  let err = dx - dy;

  while (true) {
    setPixel(png, x0, y0, color.r, color.g, color.b, alpha);
    if (x0 === x1 && y0 === y1) break;
    const e2 = 2 * err;
    if (e2 > -dy) { err -= dy; x0 += sx; }
    if (e2 < dx) { err += dx; y0 += sy; }
  }
}

// 画填充矩形
function fillRect(png, x, y, width, height, color, alpha = 255) {
  for (let py = y; py < y + height; py++) {
    for (let px = x; px < x + width; px++) {
      setPixel(png, px, py, color.r, color.g, color.b, alpha);
    }
  }
}

// 画矩形边框
function strokeRect(png, x, y, width, height, color, alpha = 255) {
  drawLine(png, x, y, x + width - 1, y, color, alpha);           // 上
  drawLine(png, x, y + height - 1, x + width - 1, y + height - 1, color, alpha); // 下
  drawLine(png, x, y, x, y + height - 1, color, alpha);         // 左
  drawLine(png, x + width - 1, y, x + width - 1, y + height - 1, color, alpha); // 右
}

// 画圆（简化版，使用近似方法）
function drawCircle(png, cx, cy, radius, color, fill = true, alpha = 255) {
  for (let y = cy - radius; y <= cy + radius; y++) {
    for (let x = cx - radius; x <= cx + radius; x++) {
      const dx = x - cx;
      const dy = y - cy;
      const dist = Math.sqrt(dx * dx + dy * dy);

      if (fill) {
        if (dist <= radius) {
          setPixel(png, x, y, color.r, color.g, color.b, alpha);
        }
      } else {
        if (dist >= radius - 2 && dist <= radius + 2) {
          setPixel(png, x, y, color.r, color.g, color.b, alpha);
        }
      }
    }
  }
}

// 画二次贝塞尔曲线（简化版）
function drawQuadraticCurve(png, x0, y0, x1, y1, cx, cy, color, alpha = 255) {
  const steps = 20;
  for (let i = 0; i <= steps; i++) {
    const t = i / steps;
    const x = (1 - t) * (1 - t) * x0 + 2 * (1 - t) * t * cx + t * t * x1;
    const y = (1 - t) * (1 - t) * y0 + 2 * (1 - t) * t * cy + t * t * y1;
    setPixel(png, Math.round(x), Math.round(y), color.r, color.g, color.b, alpha);
  }
}

// 绘制图标
function drawIcon(png, type, color) {
  const center = Math.floor(ICON_SIZE / 2);

  switch (type) {
    case 'home':
      // 房子图标
      // 屋顶 - 三角形
      drawLine(png, center - 28, 30, center, 6, color);
      drawLine(png, center, 6, center + 28, 30, color);
      drawLine(png, center - 28, 30, center + 28, 30, color);
      // 房身
      fillRect(png, center - 24, 30, 48, 40, color);
      // 门（白色）
      fillRect(png, center - 8, 50, 16, 20, { r: 255, g: 255, b: 255 });
      break;

    case 'health':
      // 心形图标
      for (let y = 0; y < ICON_SIZE; y++) {
        for (let x = 0; x < ICON_SIZE; x++) {
          // 心形方程
          const dx = (x - center) / 14;
          const dy = (y - center + 5) / 14;
          const heart = Math.pow(dx * dx + dy * dy - 1, 3) - dx * dx * dy * dy * dy;

          if (heart <= 0) {
            setPixel(png, x, y, color.r, color.g, color.b);
          }
        }
      }
      break;

    case 'followup':
      // 日历图标
      fillRect(png, center - 25, 18, 50, 45, color);
      // 日历头部（白色）
      fillRect(png, center - 25, 18, 50, 15, { r: 255, g: 255, b: 255 });
      // 钉子
      fillRect(png, center - 18, 12, 6, 10, color);
      fillRect(png, center + 12, 12, 6, 10, color);
      // 日历网格线
      strokeRect(png, center - 25, 33, 50, 30, color);
      // 日期点
      drawCircle(png, center - 15, 43, 4, color, true);
      drawCircle(png, center + 5, 43, 4, color, true);
      drawCircle(png, center + 15, 53, 4, color, true);
      break;

    case 'profile':
      // 人形图标
      // 头
      drawCircle(png, center, 25, 14, color, true);
      // 身体 - 使用曲线近似
      for (let y = 35; y < 70; y++) {
        const dy = (y - 35) / 35;
        const halfWidth = 18 * Math.sin(dy * Math.PI / 2);
        for (let x = center - halfWidth; x <= center + halfWidth; x++) {
          setPixel(png, Math.round(x), y, color.r, color.g, color.b);
        }
      }
      break;
  }
}

// 生成图标
function generateIcon(type, isActive) {
  const color = isActive ? activeRgb : normalRgb;
  const filename = `${type}${isActive ? '-active' : ''}.png`;
  const outputPath = path.join(iconsDir, filename);

  // 创建 PNG 对象
  const png = new PNG({ width: ICON_SIZE, height: ICON_SIZE });
  // 画布已经是透明的（alpha = 0）

  // 绘制图标
  drawIcon(png, type, color);

  // 保存为文件
  const buffer = PNG.sync.write(png);
  fs.writeFileSync(outputPath, buffer);

  console.log(`✓ 生成图标: ${filename}`);
}

// 生成所有需要的图标
console.log('开始生成图标...\n');

const iconTypes = ['home', 'health', 'followup', 'profile'];

iconTypes.forEach(type => {
  generateIcon(type, false);  // 普通状态
  generateIcon(type, true);   // 激活状态
});

console.log('\n✅ 所有图标生成完成！');
console.log(`图标保存路径: ${iconsDir}`);
