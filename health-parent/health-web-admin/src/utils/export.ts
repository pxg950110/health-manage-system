/**
 * 数据导出工具
 */

import * as XLSX from 'xlsx'

/**
 * 导出数据为 Excel 文件
 * @param data 要导出的数据数组
 * @param filename 文件名（不含扩展名）
 * @param sheetName 工作表名
 */
export function exportToExcel(
  data: Record<string, any>[],
  filename: string,
  sheetName: string = 'Sheet1'
): void {
  try {
    // 创建工作簿
    const worksheet = XLSX.utils.json_to_sheet(data)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, sheetName)

    // 生成文件名
    const fileName = `${filename}_${new Date().getTime()}.xlsx`

    // 下载文件
    XLSX.writeFile(workbook, fileName)
  } catch (error) {
    console.error('导出 Excel 失败:', error)
    throw new Error('导出 Excel 失败')
  }
}

/**
 * 导出表格为 Excel 文件（带标题）
 * @param headers 表头配置 [{ key: '字段名', label: '显示名称', width: 列宽 }]
 * @param data 要导出的数据数组
 * @param filename 文件名（不含扩展名）
 * @param sheetName 工作表名
 */
export function exportTableToExcel(
  headers: Array<{ key: string; label: string; width?: number }>,
  data: Record<string, any>[],
  filename: string,
  sheetName: string = 'Sheet1'
): void {
  try {
    // 转换数据格式
    const exportData = data.map((row) => {
      const newRow: Record<string, any> = {}
      headers.forEach((header) => {
        newRow[header.label] = row[header.key] ?? ''
      })
      return newRow
    })

    // 创建工作簿
    const worksheet = XLSX.utils.json_to_sheet(exportData)

    // 设置列宽
    const colWidths = headers.map((h) => ({ wch: h.width || 15 }))
    worksheet['!cols'] = colWidths

    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, sheetName)

    const fileName = `${filename}_${new Date().getTime()}.xlsx`
    XLSX.writeFile(workbook, fileName)
  } catch (error) {
    console.error('导出表格 Excel 失败:', error)
    throw new Error('导出表格 Excel 失败')
  }
}

/**
 * 导出数据为 CSV 文件
 * @param data 要导出的数据数组
 * @param filename 文件名（不含扩展名）
 */
export function exportToCSV(
  data: Record<string, any>[],
  filename: string
): void {
  try {
    const worksheet = XLSX.utils.json_to_sheet(data)
    const csv = XLSX.utils.sheet_to_csv(worksheet)

    const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `${filename}_${new Date().getTime()}.csv`
    link.click()

    URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出 CSV 失败:', error)
    throw new Error('导出 CSV 失败')
  }
}

/**
 * 导出 HTML 表格为 Excel
 * @param tableId 表格元素的 ID
 * @param filename 文件名（不含扩展名）
 */
export function exportHtmlTableToExcel(
  tableId: string,
  filename: string
): void {
  try {
    const table = document.getElementById(tableId)
    if (!table) {
      throw new Error('找不到指定的表格')
    }

    const worksheet = XLSX.utils.table_to_sheet(table)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Sheet1')

    const fileName = `${filename}_${new Date().getTime()}.xlsx`
    XLSX.writeFile(workbook, fileName)
  } catch (error) {
    console.error('导出表格 Excel 失败:', error)
    throw new Error('导出表格 Excel 失败')
  }
}

/**
 * 打印页面区域
 * @param elementId 要打印的元素 ID
 */
export function printElement(elementId: string): void {
  const element = document.getElementById(elementId)
  if (!element) {
    throw new Error('找不到指定的元素')
  }

  // 创建新窗口用于打印
  const printWindow = window.open('', '', 'width=800,height=600')
  if (!printWindow) {
    throw new Error('无法打开打印窗口，请检查浏览器弹窗设置')
  }

  // 复制样式
  const styles = Array.from(document.styleSheets)
    .map((styleSheet) => {
      try {
        return Array.from(styleSheet.cssRules)
          .map((rule) => rule.cssText)
          .join('')
      } catch {
        return ''
      }
    })
    .join('')

  // 写入内容
  printWindow.document.write(`
    <!DOCTYPE html>
    <html>
      <head>
        <title>打印</title>
        <style>${styles}</style>
        <style>
          body { padding: 20px; }
          @media print {
            body { padding: 0; }
            .no-print { display: none !important; }
          }
        </style>
      </head>
      <body>
        ${element.innerHTML}
      </body>
    </html>
  `)

  printWindow.document.close()

  // 等待加载完成后打印
  printWindow.onload = () => {
    printWindow.print()
    printWindow.close()
  }
}

/**
 * 导出为 PDF（使用浏览器打印功能）
 * @param elementId 要导出的元素 ID
 * @param filename 文件名
 */
export function exportToPDF(elementId: string, filename: string): void {
  const element = document.getElementById(elementId)
  if (!element) {
    throw new Error('找不到指定的元素')
  }

  // 保存原始内容
  const originalContent = document.body.innerHTML
  const originalTitle = document.title

  // 替换内容
  document.body.innerHTML = element.innerHTML
  document.title = filename

  // 打印
  window.print()

  // 恢复原始内容（需要在打印后手动刷新页面或使用其他方式恢复）
  // 注意：由于浏览器限制，打印对话框关闭后无法自动恢复
  window.onafterprint = () => {
    document.body.innerHTML = originalContent
    document.title = originalTitle
    window.location.reload()
  }
}

/**
 * 导出 JSON 数据为文件
 * @param data JSON 数据
 * @param filename 文件名（不含扩展名）
 */
export function exportJSON(data: any, filename: string): void {
  try {
    const json = JSON.stringify(data, null, 2)
    const blob = new Blob([json], { type: 'application/json;charset=utf-8;' })
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `${filename}_${new Date().getTime()}.json`
    link.click()

    URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出 JSON 失败:', error)
    throw new Error('导出 JSON 失败')
  }
}

/**
 * 导出文本文件
 * @param text 文本内容
 * @param filename 文件名（不含扩展名）
 */
export function exportText(text: string, filename: string): void {
  try {
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8;' })
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `${filename}_${new Date().getTime()}.txt`
    link.click()

    URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出文本文件失败:', error)
    throw new Error('导出文本文件失败')
  }
}

/**
 * 下载文件（通过 URL）
 * @param url 文件 URL
 * @param filename 保存的文件名
 */
export async function downloadFile(url: string, filename: string): Promise<void> {
  try {
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error('下载失败')
    }

    const blob = await response.blob()
    const blobUrl = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = blobUrl
    link.download = filename
    link.click()

    URL.revokeObjectURL(blobUrl)
  } catch (error) {
    console.error('下载文件失败:', error)
    throw new Error('下载文件失败')
  }
}

/**
 * 导出图片（将 canvas 或 img 元素导出为图片）
 * @param element canvas 或 img 元素
 * @param filename 文件名（不含扩展名）
 * @param format 图片格式 'png' | 'jpeg' | 'webp'
 */
export function exportImage(
  element: HTMLCanvasElement | HTMLImageElement,
  filename: string,
  format: 'png' | 'jpeg' | 'webp' = 'png'
): void {
  try {
    let dataUrl: string

    if (element instanceof HTMLCanvasElement) {
      dataUrl = element.toDataURL(`image/${format}`)
    } else {
      // 对于 img 元素，需要先绘制到 canvas
      const canvas = document.createElement('canvas')
      canvas.width = element.naturalWidth
      canvas.height = element.naturalHeight
      const ctx = canvas.getContext('2d')
      if (ctx) {
        ctx.drawImage(element, 0, 0)
        dataUrl = canvas.toDataURL(`image/${format}`)
      } else {
        throw new Error('无法创建 canvas 上下文')
      }
    }

    const link = document.createElement('a')
    link.href = dataUrl
    link.download = `${filename}_${new Date().getTime()}.${format}`
    link.click()
  } catch (error) {
    console.error('导出图片失败:', error)
    throw new Error('导出图片失败')
  }
}
