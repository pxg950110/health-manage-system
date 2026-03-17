const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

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

// 生成SVG图标
function getSVG(type, color) {
  const center = ICON_SIZE / 2;

  const svgTemplates = {
    home: `<svg width="${ICON_SIZE}" height="${ICON_SIZE}" viewBox="0 0 ${ICON_SIZE} ${ICON_SIZE}" xmlns="http://www.w3.org/2000/svg">
      <path d="M${center - 28} 30 L${center} 6 L${center + 28} 30" fill="none" stroke="${color}" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
      <rect x="${center - 24}" y="30" width="48" height="40" fill="${color}"/>
      <rect x="${center - 8}" y="50" width="16" height="20" fill="#ffffff"/>
    </svg>`,

    health: `<svg width="${ICON_SIZE}" height="${ICON_SIZE}" viewBox="0 0 ${ICON_SIZE} ${ICON_SIZE}" xmlns="http://www.w3.org/2000/svg">
      <path d="M${center} ${center + 15} C${center} ${center + 10} ${center - 25} ${center - 10} ${center - 25} ${center + 5} C${center - 25} ${center + 20} ${center} ${center + 35} ${center} ${center + 35} C${center} ${center + 35} ${center + 25} ${center + 20} ${center + 25} ${center + 5} C${center + 25} ${center - 10} ${center} ${center + 10} ${center} ${center + 15}" fill="${color}"/>
    </svg>`,

    followup: `<svg width="${ICON_SIZE}" height="${ICON_SIZE}" viewBox="0 0 ${ICON_SIZE} ${ICON_SIZE}" xmlns="http://www.w3.org/2000/svg">
      <rect x="${center - 25}" y="18" width="50" height="45" fill="${color}"/>
      <rect x="${center - 25}" y="18" width="50" height="15" fill="#ffffff"/>
      <rect x="${center - 18}" y="12" width="6" height="10" fill="${color}"/>
      <rect x="${center + 12}" y="12" width="6" height="10" fill="${color}"/>
      <rect x="${center - 25}" y="33" width="50" height="30" fill="none" stroke="${color}" stroke-width="2"/>
      <circle cx="${center - 15}" cy="43" r="4" fill="${color}"/>
      <circle cx="${center + 5}" cy="43" r="4" fill="${color}"/>
      <circle cx="${center + 15}" cy="53" r="4" fill="${color}"/>
    </svg>`,

    profile: `<svg width="${ICON_SIZE}" height="${ICON_SIZE}" viewBox="0 0 ${ICON_SIZE} ${ICON_SIZE}" xmlns="http://www.w3.org/2000/svg">
      <circle cx="${center}" cy="25" r="14" fill="${color}"/>
      <path d="M${center - 18} 65 Q${center} 35 ${center + 18} 65" fill="${color}"/>
    </svg>`
  };

  return svgTemplates[type];
}

// 尝试使用 ImageMagick 转换 SVG 到 PNG
function convertSVGtoPNG(svgContent, outputPath) {
  try {
    // 保存临时 SVG 文件
    const tempSvgPath = outputPath.replace('.png', '-temp.svg');
    fs.writeFileSync(tempSvgPath, svgContent);

    // 使用 magick 命令转换
    execSync(`magick "${tempSvgPath}" -transparent white "${outputPath}"`, { stdio: 'inherit' });

    // 删除临时文件
    fs.unlinkSync(tempSvgPath);
    return true;
  } catch (error) {
    return false;
  }
}

// 生成图标
function generateIcon(type, isActive) {
  const color = isActive ? ACTIVE_COLOR : NORMAL_COLOR;
  const filename = `${type}${isActive ? '-active' : ''}.png`;
  const outputPath = path.join(iconsDir, filename);

  // 生成 SVG 内容
  const svgContent = getSVG(type, color);

  // 尝试转换为 PNG
  const success = convertSVGtoPNG(svgContent, outputPath);

  if (success) {
    console.log(`✓ 生成图标: ${filename}`);
  } else {
    // 如果转换失败，保存为 SVG 格式
    const svgPath = outputPath.replace('.png', '.svg');
    fs.writeFileSync(svgPath, svgContent);
    console.log(`✓ 生成图标(SVG): ${path.basename(svgPath)} (未找到 ImageMagick，已生成 SVG 格式)`);
  }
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
