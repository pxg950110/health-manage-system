# -*- coding: utf-8 -*-
"""
健康管理系统文档PDF生成器
"""

from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import cm
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak
from reportlab.lib import colors
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.enums import TA_CENTER, TA_LEFT
import os

# 输出文件路径
output_path = r"E:\appData\health-manager-system\doc_v3\健康管理系统文档汇编_V3.pdf"

# 创建PDF文档
doc = SimpleDocTemplate(
    output_path,
    pagesize=A4,
    rightMargin=2*cm,
    leftMargin=2*cm,
    topMargin=2*cm,
    bottomMargin=2*cm
)

# 注册中文字体
font_paths = [
    "C:/Windows/Fonts/simhei.ttf",  # 黑体
    "C:/Windows/Fonts/simsun.ttc",  # 宋体
    "C:/Windows/Fonts/msyh.ttc",    # 微软雅黑
]

chinese_font = "Helvetica"
for font_path in font_paths:
    if os.path.exists(font_path):
        try:
            pdfmetrics.registerFont(TTFont('ChineseFont', font_path))
            chinese_font = 'ChineseFont'
            print(f"成功加载字体: {font_path}")
            break
        except:
            continue

# 创建样式
styles = getSampleStyleSheet()

# 封面标题
cover_title = ParagraphStyle(
    'CoverTitle',
    parent=styles['Title'],
    fontName=chinese_font,
    fontSize=36,
    leading=48,
    alignment=TA_CENTER,
    spaceAfter=20
)

cover_subtitle = ParagraphStyle(
    'CoverSubtitle',
    parent=styles['Normal'],
    fontName=chinese_font,
    fontSize=18,
    leading=24,
    alignment=TA_CENTER,
    textColor=colors.grey
)

# 一级标题
h1_style = ParagraphStyle(
    'Heading1',
    parent=styles['Heading1'],
    fontName=chinese_font,
    fontSize=22,
    leading=30,
    spaceBefore=30,
    spaceAfter=15,
    textColor=colors.HexColor('#1a1f36')
)

# 二级标题
h2_style = ParagraphStyle(
    'Heading2',
    parent=styles['Heading2'],
    fontName=chinese_font,
    fontSize=16,
    leading=24,
    spaceBefore=20,
    spaceAfter=10,
    textColor=colors.HexColor('#252d4a')
)

# 三级标题
h3_style = ParagraphStyle(
    'Heading3',
    parent=styles['Heading3'],
    fontName=chinese_font,
    fontSize=14,
    leading=20,
    spaceBefore=15,
    spaceAfter=8
)

# 正文
body_style = ParagraphStyle(
    'Body',
    parent=styles['Normal'],
    fontName=chinese_font,
    fontSize=11,
    leading=18,
    spaceBefore=6,
    spaceAfter=6
)

# 代码块
code_style = ParagraphStyle(
    'Code',
    parent=styles['Code'],
    fontName='Courier',
    fontSize=9,
    leading=12,
    backColor=colors.HexColor('#f5f7fa'),
    leftIndent=10,
    rightIndent=10,
    spaceBefore=10,
    spaceAfter=10
)

# 构建内容
story = []

# 封面
story.append(Spacer(1, 5*cm))
story.append(Paragraph("健康管理系统", cover_title))
story.append(Paragraph("Health Manager System", cover_subtitle))
story.append(Spacer(1, 2*cm))
story.append(Paragraph("版本 V3.0", cover_subtitle))
story.append(Paragraph("2024年2月", cover_subtitle))
story.append(Spacer(1, 3*cm))
story.append(Paragraph("产品需求文档 | 系统架构文档", cover_subtitle))
story.append(Paragraph("CDR数据模型 | API接口文档 | 操作手册", cover_subtitle))
story.append(PageBreak())

# 目录
story.append(Paragraph("目录", h1_style))
toc_items = [
    "第一部分：产品需求文档（PRD）",
    "    1. 产品概述",
    "    2. 用户角色",
    "    3. 功能模块",
    "    4. 技术架构",
    "第二部分：系统架构文档",
    "    1. 架构概述",
    "    2. 微服务设计",
    "第三部分：CDR数据模型",
    "    1. CDR概述",
    "    2. 数据域划分",
    "    3. 核心表结构",
    "第四部分：API接口文档",
    "第五部分：操作手册",
]
for item in toc_items:
    story.append(Paragraph(item, body_style))
story.append(PageBreak())

# 第一部分：PRD
story.append(Paragraph("第一部分：产品需求文档（PRD）", h1_style))

story.append(Paragraph("文档信息", h2_style))
info_data = [
    ["项目", "内容"],
    ["产品名称", "健康管理系统（Health Manager System）"],
    ["版本", "V3.0"],
    ["编写日期", "2024年2月"],
    ["文档状态", "正式发布"],
]
info_table = Table(info_data, colWidths=[4*cm, 10*cm])
info_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 8),
]))
story.append(info_table)
story.append(Spacer(1, 0.5*cm))

story.append(Paragraph("1. 产品概述", h2_style))
story.append(Paragraph("1.1 产品背景", h3_style))
story.append(Paragraph(
    "随着人口老龄化加剧和慢性病患者数量持续增长，传统的医疗健康管理模式已难以满足日益增长的健康管理需求。"
    "本系统旨在通过信息化手段，整合医疗机构的患者数据，建立以患者为中心的健康档案管理体系，"
    "实现对慢性病患者的全生命周期管理。",
    body_style
))

story.append(Paragraph("1.2 产品定位", h3_style))
story.append(Paragraph("本系统定位为医疗机构级健康管理系统，主要服务于：", body_style))
story.append(Paragraph("• 医院慢病管理中心", body_style))
story.append(Paragraph("• 社区卫生服务中心", body_style))
story.append(Paragraph("• 健康体检机构", body_style))
story.append(Paragraph("• 养老服务机构", body_style))

story.append(Paragraph("1.3 核心价值", h3_style))
story.append(Paragraph("1. 数据整合：整合HIS、LIS、PACS等多系统数据，建立统一的患者主索引（EMPI）", body_style))
story.append(Paragraph("2. 智能管理：AI辅助疾病风险评估、随访计划制定、健康干预建议", body_style))
story.append(Paragraph("3. 全流程追踪：实现患者从入院到出院、从门诊到随访的全流程健康管理", body_style))
story.append(Paragraph("4. 决策支持：提供多维度统计分析，辅助管理决策", body_style))

story.append(Paragraph("2. 用户角色", h2_style))
role_data = [
    ["角色", "职责", "主要功能"],
    ["系统管理员", "系统配置、用户管理", "用户管理、权限配置"],
    ["医生", "诊疗、慢病管理", "患者管理、慢病档案"],
    ["护士", "护理、随访执行", "随访执行、健康档案"],
    ["健康管理师", "健康评估、干预", "健康评估、干预计划"],
    ["操作员", "数据录入、维护", "数据录入、信息维护"],
]
role_table = Table(role_data, colWidths=[3*cm, 4*cm, 7*cm])
role_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(role_table)
story.append(Spacer(1, 0.5*cm))

story.append(Paragraph("3. 功能模块", h2_style))
story.append(Paragraph("• 患者管理：患者列表、患者详情、AI智能检索、患者导入", body_style))
story.append(Paragraph("• 慢病管理：慢病档案、风险评估、管理计划", body_style))
story.append(Paragraph("• 随访管理：随访计划、随访执行、随访记录", body_style))
story.append(Paragraph("• 问卷管理：问卷模板、问卷填写、问卷分析", body_style))
story.append(Paragraph("• CDR数据中心：检验数据、检查数据、处方数据", body_style))
story.append(Paragraph("• 系统管理：用户管理、科室管理、标签管理", body_style))

story.append(Paragraph("4. 技术架构", h2_style))
tech_data = [
    ["层次", "技术选型"],
    ["前端", "Vue 3 + TypeScript + Element Plus"],
    ["后端", "Spring Boot 3 + Spring Cloud"],
    ["数据库", "PostgreSQL 15"],
    ["缓存", "Redis 7"],
    ["AI服务", "Python + FastAPI + GLM"],
]
tech_table = Table(tech_data, colWidths=[4*cm, 10*cm])
tech_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(tech_table)
story.append(PageBreak())

# 第二部分：架构
story.append(Paragraph("第二部分：系统架构文档", h1_style))

story.append(Paragraph("1. 架构概述", h2_style))
story.append(Paragraph("1.1 设计目标", h3_style))
story.append(Paragraph("• 高可用：系统可用性 ≥ 99.9%", body_style))
story.append(Paragraph("• 高性能：页面响应 < 2秒，支持100+并发", body_style))
story.append(Paragraph("• 可扩展：支持水平扩展，模块化设计", body_style))
story.append(Paragraph("• 安全性：数据加密传输，权限精细控制", body_style))

story.append(Paragraph("2. 微服务设计", h2_style))
service_data = [
    ["服务", "端口", "说明"],
    ["health-gateway", "8080", "API网关"],
    ["health-auth-service", "8081", "认证授权"],
    ["health-user-service", "8082", "用户管理"],
    ["health-management-service", "8083", "核心业务"],
    ["health-questionnaire-service", "8084", "问卷管理"],
    ["health-ai-service", "8086", "AI智能服务"],
]
service_table = Table(service_data, colWidths=[5*cm, 2*cm, 7*cm])
service_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(service_table)
story.append(PageBreak())

# 第三部分：CDR
story.append(Paragraph("第三部分：CDR数据模型", h1_style))

story.append(Paragraph("1. CDR概述", h2_style))
story.append(Paragraph(
    "CDR（Clinical Data Repository，临床数据仓库）是医疗机构的临床数据集中存储中心，"
    "整合来自HIS、LIS、PACS、EMR等多个业务系统的临床数据。",
    body_style
))

story.append(Paragraph("2. 数据域划分", h2_style))
domain_data = [
    ["数据域", "主要实体"],
    ["患者域", "Patient, EMPI"],
    ["诊疗域", "Visit, Diagnosis"],
    ["检验域", "LabOrder, LabReport, LabResult"],
    ["检查域", "ExamOrder, ExamReport"],
    ["处方域", "Prescription, PrescriptionItem"],
    ["手术域", "Surgery, Anesthesia"],
    ["病案域", "MedicalRecord"],
]
domain_table = Table(domain_data, colWidths=[4*cm, 10*cm])
domain_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(domain_table)
story.append(Spacer(1, 0.5*cm))

story.append(Paragraph("3. 核心表结构", h2_style))
story.append(Paragraph("3.1 检验报告表 (cdr_lab_report)", h3_style))
lab_data = [
    ["字段", "类型", "说明"],
    ["id", "BIGSERIAL", "主键"],
    ["empi", "VARCHAR(50)", "EMPI编号"],
    ["report_no", "VARCHAR(50)", "报告编号"],
    ["exam_type", "VARCHAR(50)", "检验类型"],
    ["report_date", "TIMESTAMP", "报告时间"],
]
lab_table = Table(lab_data, colWidths=[4*cm, 4*cm, 6*cm])
lab_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(lab_table)
story.append(Spacer(1, 0.3*cm))

story.append(Paragraph("3.2 手术记录表 (cdr_surgery_record)", h3_style))
surgery_data = [
    ["字段", "类型", "说明"],
    ["id", "BIGSERIAL", "主键"],
    ["empi", "VARCHAR(50)", "EMPI编号"],
    ["surgery_name", "VARCHAR(200)", "手术名称"],
    ["surgery_date", "TIMESTAMP", "手术时间"],
    ["surgeon", "VARCHAR(50)", "术者"],
]
surgery_table = Table(surgery_data, colWidths=[4*cm, 4*cm, 6*cm])
surgery_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(surgery_table)
story.append(PageBreak())

# 第四部分：API
story.append(Paragraph("第四部分：API接口文档", h1_style))

story.append(Paragraph("1. 认证接口", h2_style))
story.append(Paragraph("POST /auth/login - 用户登录", h3_style))
story.append(Paragraph("请求参数：username, password", body_style))
story.append(Paragraph("返回：token, user信息", body_style))

story.append(Paragraph("2. 患者管理接口", h2_style))
story.append(Paragraph("GET /management/patients/search - 获取患者列表", h3_style))
story.append(Paragraph("POST /management/patients/ai-search - AI智能搜索", h3_style))
story.append(Paragraph("GET /management/patients/{id} - 获取患者详情", h3_style))
story.append(Paragraph("POST /management/patients - 创建患者", h3_style))

story.append(Paragraph("3. CDR数据接口", h2_style))
story.append(Paragraph("GET /cdr/lab/reports - 获取检验报告", h3_style))
story.append(Paragraph("GET /cdr/exam/reports - 获取检查报告", h3_style))
story.append(Paragraph("GET /cdr/diagnosis - 获取诊断记录", h3_style))
story.append(PageBreak())

# 第五部分：操作手册
story.append(Paragraph("第五部分：操作手册", h1_style))

story.append(Paragraph("1. 系统登录", h2_style))
story.append(Paragraph("1. 打开浏览器，访问系统地址", body_style))
story.append(Paragraph("2. 输入用户名和密码", body_style))
story.append(Paragraph("3. 点击「登录」按钮", body_style))

story.append(Paragraph("2. 患者管理", h2_style))
story.append(Paragraph("2.1 搜索患者：输入姓名、病历号或手机号，点击搜索", body_style))
story.append(Paragraph("2.2 AI智能检索：点击「对话检索」按钮，输入自然语言查询", body_style))
story.append(Paragraph("2.3 新增患者：点击「新增患者」，填写信息，保存", body_style))

story.append(Paragraph("3. 慢病管理", h2_style))
story.append(Paragraph("3.1 新建慢病档案：选择患者→选择疾病类型→填写诊断信息→设置管理计划→保存", body_style))

story.append(Paragraph("4. 随访管理", h2_style))
story.append(Paragraph("4.1 执行随访：在待办列表选择患者→开始随访→记录内容→完成", body_style))

story.append(Paragraph("5. 问卷管理", h2_style))
story.append(Paragraph("5.1 创建问卷模板：点击「新增问卷」→填写基本信息→添加问题→保存", body_style))
story.append(PageBreak())

# 附录
story.append(Paragraph("附录：术语表", h1_style))
term_data = [
    ["术语", "说明"],
    ["EMPI", "企业级主患者索引（Enterprise Master Patient Index）"],
    ["CDR", "临床数据仓库（Clinical Data Repository）"],
    ["HIS", "医院信息系统（Hospital Information System）"],
    ["LIS", "实验室信息系统（Laboratory Information System）"],
    ["PACS", "影像归档和通信系统"],
]
term_table = Table(term_data, colWidths=[3*cm, 11*cm])
term_table.setStyle(TableStyle([
    ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#f5f7fa')),
    ('FONTNAME', (0, 0), (-1, -1), chinese_font),
    ('FONTSIZE', (0, 0), (-1, -1), 10),
    ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
    ('PADDING', (0, 0), (-1, -1), 6),
]))
story.append(term_table)

# 页脚
story.append(Spacer(1, 2*cm))
story.append(Paragraph("健康管理系统 V3.0", cover_subtitle))
story.append(Paragraph("© 2024 All Rights Reserved", cover_subtitle))

# 生成PDF
print("正在生成PDF...")
doc.build(story)
print(f"PDF生成成功: {output_path}")
