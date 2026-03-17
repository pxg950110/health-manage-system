const fs = require('fs');
const path = require('path');
const { createCanvas } = require('canvas');

// 图标尺寸
const ICON_SIZE = 81;
const ACTIVE_COLOR = '#00d4aa'; // 主题色
const NORMAL_COLOR = '#999999'; // 普通状态颜色

// 图标输出目录
const iconsDir = path.join(__dirname, 'assets', 'icons');

// 确保目录存在
if (!fs.existsSync(iconsDir)) {
  fs.mkdirSync(iconsDir, { recursive: true });
}

// 绘制图标函数
function drawIcon(ctx, type, color) {
  const center = ICON_SIZE / 2;
  ctx.fillStyle = color;
  ctx.strokeStyle = color;
  ctx.lineWidth = 4;
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';

  switch (type) {
    case 'home':
      // 房子图标
      ctx.beginPath();
      // 屋顶
      ctx.moveTo(center - 28, 30);
      ctx.lineTo(center, 6);
      ctx.lineTo(center + 28, 30);
      ctx.closePath();
      ctx.stroke();
      // 房身
      ctx.fillRect(center - 24, 30, 48, 40);
      // 门
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(center - 8, 50, 16, 20);
      break;

    case 'health':
      // 心形图标
      ctx.beginPath();
      const x = center;
      const y = center - 5;
      ctx.moveTo(x, y + 15);
      ctx.bezierCurveTo(x, y + 10, x - 25, y - 10, x - 25, y + 5);
      ctx.bezierCurveTo(x - 25, y + 20, x, y + 35, x, y + 35);
      ctx.bezierCurveTo(x, y + 35, x + 25, y + 20, x + 25, y + 5);
      ctx.bezierCurveTo(x + 25, y - 10, x, y + 10, x, y + 15);
      ctx.fill();
      break;

    case 'followup':
      // 日历图标
      ctx.fillRect(center - 25, 18, 50, 45);
      // 日历头部
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(center - 25, 18, 50, 15);
      // 钉子
      ctx.fillStyle = color;
      ctx.fillRect(center - 18, 12, 6, 10);
      ctx.fillRect(center + 12, 12, 6, 10);
      // 日历网格
      ctx.strokeStyle = color;
      ctx.lineWidth = 2;
      ctx.strokeRect(center - 25, 33, 50, 30);
      // 日期点
      ctx.beginPath();
      ctx.arc(center - 15, 43, 4, 0, Math.PI * 2);
      ctx.fill();
      ctx.beginPath();
      ctx.arc(center + 5, 43, 4, 0, Math.PI * 2);
      ctx.fill();
      ctx.beginPath();
      ctx.arc(center + 15, 53, 4, 0, Math.PI * 2);
      ctx.fill();
      break;

    case 'profile':
      // 人形图标
      // 头
      ctx.beginPath();
      ctx.arc(center, 25, 14, 0, Math.PI * 2);
      ctx.fill();
      // 身体
      ctx.beginPath();
      ctx.moveTo(center - 18, 65);
      ctx.quadraticCurveTo(center, 35, center + 18, 65);
      ctx.fill();
      break;
  }
}

// 生成图标
function generateIcon(type, isActive) {
  const canvas = createCanvas(ICON_SIZE, ICON_SIZE);
  const ctx = canvas.getContext('2d');
  const color = isActive ? ACTIVE_COLOR : NORMAL_COLOR;

  // 清空画布（透明背景）
  ctx.clearRect(0, 0, ICON_SIZE, ICON_SIZE);

  drawIcon(ctx, type, color);

  // 保存为PNG
  const filename = `${type}${isActive ? '-active' : ''}.png`;
  const outputPath = path.join(iconsDir, filename);
  const buffer = canvas.toBuffer('image/png');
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
