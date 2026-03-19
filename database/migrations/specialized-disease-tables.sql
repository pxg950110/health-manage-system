-- ============================================================================
-- 专病管理系统 - 核心数据表创建脚本
-- 创建日期: 2026-03-19
-- 数据库: PostgreSQL
-- 容器: health_postgres
-- ============================================================================

-- 设置数据库连接
SET client_encoding = 'UTF8';
SET timezone = 'Asia/Shanghai';

-- ============================================================================
-- 表1: 专病组件配置表 (specialized_disease_configs)
-- ============================================================================
CREATE TABLE IF NOT EXISTS specialized_disease_configs (
    id SERIAL PRIMARY KEY,
    disease_code VARCHAR(50) UNIQUE NOT NULL,
    disease_name VARCHAR(200) NOT NULL,
    category VARCHAR(100),
    clinical_guideline VARCHAR(500),
    components JSONB DEFAULT '{}',
    follow_up_frequency VARCHAR(50),
    assessment_scales JSONB DEFAULT '[]',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 添加索引
CREATE INDEX idx_disease_code ON specialized_disease_configs(disease_code);
CREATE INDEX idx_disease_category ON specialized_disease_configs(category);
CREATE INDEX idx_disease_components ON specialized_disease_configs USING GIN(components);

-- 添加注释
COMMENT ON TABLE specialized_disease_configs IS '专病组件配置表：存储各专病的组件化配置信息';
COMMENT ON COLUMN specialized_disease_configs.disease_code IS '疾病代码（唯一标识）';
COMMENT ON COLUMN specialized_disease_configs.disease_name IS '疾病名称';
COMMENT ON COLUMN specialized_disease_configs.category IS '疾病分类';
COMMENT ON COLUMN specialized_disease_configs.clinical_guideline IS '临床指南引用';
COMMENT ON COLUMN specialized_disease_configs.components IS '组件配置（JSONB格式）';
COMMENT ON COLUMN specialized_disease_configs.follow_up_frequency IS '随访频率';
COMMENT ON COLUMN specialized_disease_configs.assessment_scales IS '评估量表列表（JSONB格式）';

-- ============================================================================
-- 表2: 临床指南库 (clinical_guidelines)
-- ============================================================================
CREATE TABLE IF NOT EXISTS clinical_guidelines (
    id SERIAL PRIMARY KEY,
    guideline_name VARCHAR(300) NOT NULL,
    disease_category VARCHAR(100),
    version VARCHAR(50),
    publish_date DATE,
    source VARCHAR(200),
    content JSONB DEFAULT '{}',
    assessment_tools JSONB DEFAULT '[]',
    medication_protocols JSONB DEFAULT '[]',
    follow_up_protocols JSONB DEFAULT '[]',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 添加索引
CREATE INDEX idx_guideline_name ON clinical_guidelines(guideline_name);
CREATE INDEX idx_disease_category_guideline ON clinical_guidelines(disease_category);
CREATE INDEX idx_guideline_version ON clinical_guidelines(version);
CREATE INDEX idx_guideline_content ON clinical_guidelines USING GIN(content);

-- 添加注释
COMMENT ON TABLE clinical_guidelines IS '临床指南库：存储各疾病的临床指南信息';
COMMENT ON COLUMN clinical_guidelines.guideline_name IS '指南名称';
COMMENT ON COLUMN clinical_guidelines.disease_category IS '疾病分类';
COMMENT ON COLUMN clinical_guidelines.version IS '版本号';
COMMENT ON COLUMN clinical_guidelines.publish_date IS '发布日期';
COMMENT ON COLUMN clinical_guidelines.source IS '来源机构/期刊';
COMMENT ON COLUMN clinical_guidelines.content IS '指南内容（JSONB格式）';
COMMENT ON COLUMN clinical_guidelines.assessment_tools IS '评估工具列表（JSONB格式）';
COMMENT ON COLUMN clinical_guidelines.medication_protocols IS '用药方案（JSONB格式）';
COMMENT ON COLUMN clinical_guidelines.follow_up_protocols IS '随访方案（JSONB格式）';

-- ============================================================================
-- 表3: 专病评估量表 (disease_assessment_scales)
-- ============================================================================
CREATE TABLE IF NOT EXISTS disease_assessment_scales (
    id SERIAL PRIMARY KEY,
    scale_code VARCHAR(50) UNIQUE NOT NULL,
    scale_name VARCHAR(200) NOT NULL,
    applicable_diseases TEXT[] DEFAULT '{}',
    questions JSONB DEFAULT '[]',
    scoring_rules JSONB DEFAULT '{}',
    interpretation JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 添加索引
CREATE INDEX idx_scale_code ON disease_assessment_scales(scale_code);
CREATE INDEX idx_scale_name ON disease_assessment_scales(scale_name);
CREATE INDEX idx_applicable_diseases ON disease_assessment_scales USING GIN(applicable_diseases);
CREATE INDEX idx_scale_questions ON disease_assessment_scales USING GIN(questions);

-- 添加注释
COMMENT ON TABLE disease_assessment_scales IS '专病评估量表表：存储各疾病的评估量表信息';
COMMENT ON COLUMN disease_assessment_scales.scale_code IS '量表代码（唯一标识）';
COMMENT ON COLUMN disease_assessment_scales.scale_name IS '量表名称';
COMMENT ON COLUMN disease_assessment_scales.applicable_diseases IS '适用疾病列表（TEXT数组）';
COMMENT ON COLUMN disease_assessment_scales.questions IS '量表问题列表（JSONB格式）';
COMMENT ON COLUMN disease_assessment_scales.scoring_rules IS '评分规则（JSONB格式）';
COMMENT ON COLUMN disease_assessment_scales.interpretation IS '结果解释规则（JSONB格式）';

-- ============================================================================
-- 表4: 组件注册表 (component_registry)
-- ============================================================================
CREATE TABLE IF NOT EXISTS component_registry (
    id SERIAL PRIMARY KEY,
    component_code VARCHAR(50) UNIQUE NOT NULL,
    component_name VARCHAR(200) NOT NULL,
    component_type VARCHAR(50),
    applicable_diseases TEXT[] DEFAULT '{}',
    props_schema JSONB DEFAULT '{}',
    clinical_guideline_ref VARCHAR(500),
    version VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 添加索引
CREATE INDEX idx_component_code ON component_registry(component_code);
CREATE INDEX idx_component_type ON component_registry(component_type);
CREATE INDEX idx_component_diseases ON component_registry USING GIN(applicable_diseases);
CREATE INDEX idx_component_props_schema ON component_registry USING GIN(props_schema);

-- 添加注释
COMMENT ON TABLE component_registry IS '组件注册表：存储所有可用的专病组件信息';
COMMENT ON COLUMN component_registry.component_code IS '组件代码（唯一标识）';
COMMENT ON COLUMN component_registry.component_name IS '组件名称';
COMMENT ON COLUMN component_registry.component_type IS '组件类型（如：评估、监测、干预等）';
COMMENT ON COLUMN component_registry.applicable_diseases IS '适用疾病列表（TEXT数组）';
COMMENT ON COLUMN component_registry.props_schema IS '组件属性定义（JSONB格式）';
COMMENT ON COLUMN component_registry.clinical_guideline_ref IS '关联的临床指南引用';
COMMENT ON COLUMN component_registry.version IS '组件版本号';

-- ============================================================================
-- 触发器：自动更新 updated_at 字段
-- ============================================================================

-- 1. specialized_disease_configs 触发器
CREATE OR REPLACE FUNCTION update_specialized_disease_configs_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_specialized_disease_configs_updated_at
    BEFORE UPDATE ON specialized_disease_configs
    FOR EACH ROW
    EXECUTE FUNCTION update_specialized_disease_configs_updated_at();

-- 2. clinical_guidelines 触发器
CREATE OR REPLACE FUNCTION update_clinical_guidelines_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_clinical_guidelines_updated_at
    BEFORE UPDATE ON clinical_guidelines
    FOR EACH ROW
    EXECUTE FUNCTION update_clinical_guidelines_updated_at();

-- 3. disease_assessment_scales 触发器
CREATE OR REPLACE FUNCTION update_disease_assessment_scales_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_disease_assessment_scales_updated_at
    BEFORE UPDATE ON disease_assessment_scales
    FOR EACH ROW
    EXECUTE FUNCTION update_disease_assessment_scales_updated_at();

-- 4. component_registry 触发器
CREATE OR REPLACE FUNCTION update_component_registry_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_component_registry_updated_at
    BEFORE UPDATE ON component_registry
    FOR EACH ROW
    EXECUTE FUNCTION update_component_registry_updated_at();

-- ============================================================================
-- 初始化数据示例
-- ============================================================================

-- 示例1: 高血压组件配置
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline, 
    follow_up_frequency, assessment_scales
) VALUES (
    'HTN',
    '原发性高血压',
    '心血管疾病',
    '中国高血压防治指南2018',
    '每月',
    '["BP_ASSESSMENT", "HYPOTHENSION_RISK"]'
) ON CONFLICT (disease_code) DO NOTHING;

-- 示例2: 糖尿病组件配置
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline, 
    follow_up_frequency, assessment_scales
) VALUES (
    'DM',
    '2型糖尿病',
    '内分泌疾病',
    '中国2型糖尿病防治指南2020',
    '每两周',
    '["HbA1C_MONITORING", "GLUCOSE_TRACKING"]'
) ON CONFLICT (disease_code) DO NOTHING;

-- 示例3: 血压评估量表
INSERT INTO disease_assessment_scales (
    scale_code, scale_name, applicable_diseases
) VALUES (
    'BP_ASSESSMENT',
    '血压评估量表',
    ARRAY['HTN', 'DIABETES']
) ON CONFLICT (scale_code) DO NOTHING;

-- 示例4: 组件注册
INSERT INTO component_registry (
    component_code, component_name, component_type, applicable_diseases, version
) VALUES (
    'BLOOD_PRESSURE_MONITOR',
    '血压监测组件',
    'monitoring',
    ARRAY['HTN', 'DM'],
    '1.0.0'
) ON CONFLICT (component_code) DO NOTHING;

-- ============================================================================
-- 验证查询
-- ============================================================================
SELECT '专病组件配置表创建成功' AS status FROM specialized_disease_configs LIMIT 1;
SELECT '临床指南库创建成功' AS status FROM clinical_guidelines LIMIT 1;
SELECT '专病评估量表表创建成功' AS status FROM disease_assessment_scales LIMIT 1;
SELECT '组件注册表创建成功' AS status FROM component_registry LIMIT 1;
