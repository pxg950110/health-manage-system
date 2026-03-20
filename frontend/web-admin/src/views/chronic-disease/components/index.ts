/**
 * 慢性病管理组件统一导出
 * Chronic Disease Management Components
 */

// 脑卒中 - Stroke
export { default as ThrombolysisRecord } from './stroke/ThrombolysisRecord.vue'
export { default as SecondaryPrevention } from './stroke/SecondaryPrevention.vue'
export { default as ComplicationMonitor } from './stroke/ComplicationMonitor.vue'
export { default as NIHSSScore } from './stroke/NIHSSScore.vue'
export { default as RehabilitationAssessment } from './stroke/RehabilitationAssessment.vue'

// 慢阻肺 - COPD
export { default as ExacerbationAssessment } from './copd/ExacerbationAssessment.vue'
export { default as RespiratoryRehab } from './copd/RespiratoryRehab.vue'
export { default as CATScore } from './copd/CATScore.vue'
export { default as MedicationPlan } from './copd/MedicationPlan.vue'
export { default as PulmonaryFunctionMonitor } from './copd/PulmonaryFunctionMonitor.vue'

// 高脂血症 - Hyperlipidemia
export { default as CardiovascularRisk } from './hyperlipidemia/CardiovascularRisk.vue'
export { default as LipidLoweringPlan } from './hyperlipidemia/LipidLoweringPlan.vue'
export { default as LipidMonitor } from './hyperlipidemia/LipidMonitor.vue'

// 痛风 - Gout
export { default as AcuteAttack } from './gout/AcuteAttack.vue'
export { default as UricLoweringTherapy } from './gout/UricLoweringTherapy.vue'
export { default as UricAcidMonitor } from './gout/UricAcidMonitor.vue'

// 哮喘 - Asthma
export { default as AsthmaActionPlan } from './asthma/AsthmaActionPlan.vue'
export { default as AsthmaControlTest } from './asthma/AsthmaControlTest.vue'
export { default as AsthmaMedicationPlan } from './asthma/AsthmaMedicationPlan.vue'

// 慢性支气管炎 - Chronic Bronchitis
export { default as LungFunctionMonitor } from './chronic-bronchitis/LungFunctionMonitor.vue'
export { default as SymptomMonitoring } from './chronic-bronchitis/SymptomMonitoring.vue'

// 肺源性心脏病 - Cor Pulmonale
export { default as BNPMonitor } from './cor-pulmonale/BNPMonitor.vue'
export { default as Echocardiography } from './cor-pulmonale/Echocardiography.vue'
export { default as PulmonaryArteryPressure } from './cor-pulmonale/PulmonaryArteryPressure.vue'

// 肺栓塞 - Pulmonary Embolism
export { default as DDimerMonitor } from './pulmonary-embolism/DDimerMonitor.vue'
export { default as CTPARecord } from './pulmonary-embolism/CTPARecord.vue'

// 慢性乙型肝炎 - Hepatitis B
export { default as AntiviralTreatmentPlan } from './hepatitis-b/AntiviralTreatmentPlan.vue'
export { default as HepatitisBViralLoad } from './hepatitis-b/HepatitisBViralLoad.vue'
export { default as LiverFunctionTest } from './hepatitis-b/LiverFunctionTest.vue'

// 骨质疏松症 - Osteoporosis
export { default as AntiOsteoporosisTreatment } from './osteoporosis/AntiOsteoporosisTreatment.vue'
export { default as BoneDensityMonitor } from './osteoporosis/BoneDensityMonitor.vue'
export { default as FractureRiskAssessment } from './osteoporosis/FractureRiskAssessment.vue'

// 类风湿关节炎 - Rheumatoid Arthritis
export { default as JointExamination } from './rheumatoid-arthritis/JointExamination.vue'
export { default as DmardTreatment } from './rheumatoid-arthritis/DmardTreatment.vue'
export { default as FunctionalAssessment } from './rheumatoid-arthritis/FunctionalAssessment.vue'

// 甲状腺疾病 - Thyroid Disease
export { default as ThyroidNoduleManagement } from './thyroid/ThyroidNoduleManagement.vue'
export { default as ThyroidFunctionMonitor } from './thyroid/ThyroidFunctionMonitor.vue'
export { default as ThyroidMedication } from './thyroid/ThyroidMedication.vue'

// 慢性肾脏病 - Chronic Kidney Disease
export { default as DialysisPlanManager } from './kidney/DialysisPlanManager.vue'
export { default as EgfrTrendChart } from './kidney/EgfrTrendChart.vue'
export { default as RenalFunctionMonitor } from './kidney/RenalFunctionMonitor.vue'

// 组件总数: 41
// 涵盖病种: 13种慢性病
