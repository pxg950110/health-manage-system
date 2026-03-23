-- 组件库配置表
-- PostgreSQL 版本

-- 创建枚举类型
DO $$ BEGIN
    CREATE TYPE component_type_enum AS ('common', 'specialized', 'composite');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE component_status_enum AS ('draft', 'published', 'archived');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- 组件库表
CREATE TABLE IF NOT EXISTS component_library (
    id BIGSERIAL PRIMARY KEY,
    component_code VARCHAR(100) NOT NULL UNIQUE,
    component_name VARCHAR(200) NOT NULL,
    component_type VARCHAR(20) NOT NULL DEFAULT 'specialized',
    component_path VARCHAR(500),
    disease_codes JSONB DEFAULT '[]'::jsonb,
    icon VARCHAR(100),
    description TEXT,
    sort_order INT DEFAULT 0,
    props_schema JSONB,
    default_props JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'published',
    version VARCHAR(20) DEFAULT '1.0.0',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_component_library_type ON component_library(component_type);
CREATE INDEX IF NOT EXISTS idx_component_library_status ON component_library(status);
CREATE INDEX IF NOT EXISTS idx_component_library_sort_order ON component_library(sort_order);

-- 添加注释
COMMENT ON TABLE component_library IS '组件库配置表';
COMMENT ON COLUMN component_library.id IS '主键ID';
COMMENT ON COLUMN component_library.component_code IS '组件唯一标识';
COMMENT ON COLUMN component_library.component_name IS '组件显示名称';
COMMENT ON COLUMN component_library.component_type IS '组件类型: common-通用, specialized-专病, composite-组合';
COMMENT ON COLUMN component_library.component_path IS '组件文件路径';
COMMENT ON COLUMN component_library.disease_codes IS '适用疾病代码列表';
COMMENT ON COLUMN component_library.icon IS '图标名称';
COMMENT ON COLUMN component_library.description IS '组件描述';
COMMENT ON COLUMN component_library.sort_order IS '排序权重';
COMMENT ON COLUMN component_library.props_schema IS '组件属性配置模式';
COMMENT ON COLUMN component_library.default_props IS '默认属性值';
COMMENT ON COLUMN component_library.status IS '状态: draft-草稿, published-已发布, archived-已归档';
COMMENT ON COLUMN component_library.version IS '版本号';

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_component_library_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器
DROP TRIGGER IF EXISTS trigger_component_library_updated_at ON component_library;
CREATE TRIGGER trigger_component_library_updated_at
    BEFORE UPDATE ON component_library
    FOR EACH ROW
    EXECUTE FUNCTION update_component_library_updated_at();

-- 插入初始数据
INSERT INTO component_library (component_code, component_name, component_type, component_path, disease_codes, icon, description, sort_order, status) VALUES
-- 通用组件
('patient-summary', '患者基本信息', 'common', '@/components/specialized/Common/PatientSummary.vue', '[]'::jsonb, 'User', '显示患者的基本信息和健康指标概览', 1, 'published'),

-- 高血压专病组件
('blood-pressure-monitor', '血压监测', 'specialized', '@/components/specialized/Specialized/Hypertension/BloodPressureMonitor.vue', '["HYPERTENSION"]'::jsonb, 'Odometer', '定期监测血压，守护心血管健康', 1, 'published'),
('blood-pressure-chart', '血压趋势图表', 'specialized', '@/components/specialized/Specialized/Hypertension/BloodPressureChart.vue', '["HYPERTENSION"]'::jsonb, 'TrendCharts', '血压变化趋势可视化分析', 2, 'published'),
('cardiovascular-risk', '心血管风险评估', 'specialized', '@/components/specialized/Hypertension/CardiovascularRisk.vue', '["HYPERTENSION"]'::jsonb, 'Warning', '评估心血管疾病风险等级', 3, 'published'),
('antihypertensive-plan', '降压方案', 'specialized', '@/components/specialized/Hypertension/AntihypertensivePlan.vue', '["HYPERTENSION"]'::jsonb, 'Document', '个性化降压治疗方案', 4, 'published'),

-- 糖尿病专病组件
('diabetes-monitor', '糖尿病血糖监测', 'specialized', '@/components/specialized/Specialized/DiabetesMonitor.vue', '["DIABETES"]'::jsonb, 'TrendCharts', '监测糖尿病患者的血糖水平、记录历史数据和趋势分析', 1, 'published'),
('blood-glucose-monitor', '血糖监测', 'specialized', '@/components/specialized/Specialized/Diabetes/BloodGlucoseMonitor.vue', '["DIABETES"]'::jsonb, 'Odometer', '血糖数据录入和监测', 2, 'published'),
('glucose-chart', '血糖趋势图表', 'specialized', '@/components/specialized/Specialized/Diabetes/GlucoseChart.vue', '["DIABETES"]'::jsonb, 'DataLine', '血糖变化趋势可视化分析', 3, 'published'),
('complication-screening', '并发症筛查', 'specialized', '@/components/specialized/Specialized/Diabetes/ComplicationScreening.vue', '["DIABETES"]'::jsonb, 'Search', '糖尿病并发症筛查和预防', 4, 'published'),
('diet-exercise-plan', '饮食运动计划', 'specialized', '@/components/specialized/Specialized/Diabetes/DietExercisePlan.vue', '["DIABETES"]'::jsonb, 'Calendar', '个性化饮食和运动方案', 5, 'published'),

-- 冠心病专病组件
('ecg-monitor', '心电图监测', 'specialized', '@/components/specialized/Specialized/CHD/ECGMonitor.vue', '["CHD"]'::jsonb, 'Monitor', '心电图数据监测和分析', 1, 'published'),
('ecg-chart', '心电图趋势图表', 'specialized', '@/components/specialized/Specialized/CHD/ECGChart.vue', '["CHD"]'::jsonb, 'TrendCharts', '心电图变化趋势分析', 2, 'published'),
('angina-assessment', '心绞痛评估', 'specialized', '@/components/specialized/Specialized/CHD/AnginaAssessment.vue', '["CHD"]'::jsonb, 'Warning', '心绞痛症状评估和分级', 3, 'published'),
('pci-records', 'PCI手术记录', 'specialized', '@/components/specialized/Specialized/CHD/PCIRecords.vue', '["CHD"]'::jsonb, 'Document', '经皮冠状动脉介入治疗记录', 4, 'published'),

-- 脑梗死专病组件
('neurological-assessment', '神经功能评估', 'specialized', '@/components/specialized/Specialized/Stroke/NeurologicalAssessment.vue', '["STROKE"]'::jsonb, 'Cpu', 'NIHSS、mRS、Barthel等神经功能评估', 1, 'published'),

-- 慢阻肺专病组件
('lung-function-monitor', '肺功能监测', 'specialized', '@/components/specialized/Specialized/COPD/LungFunctionMonitor.vue', '["COPD"]'::jsonb, 'DataAnalysis', 'FEV1、FVC等肺功能指标监测', 1, 'published'),

-- 组合组件
('disease-overview', '疾病综合概览', 'composite', '@/components/specialized/Composite/DiseaseOverview.vue', '[]'::jsonb, 'DataAnalysis', '综合展示疾病控制情况、风险提示和行动建议', 2, 'published')
ON CONFLICT (component_code) DO NOTHING;
