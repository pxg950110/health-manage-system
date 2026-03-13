"""
随访模板AI生成服务
"""

from typing import List, Optional
from pydantic import BaseModel
from app.llm.glm_client import GLMClient


class QuestionOption(BaseModel):
    value: str
    label: str
    score: int = 0
    next_question_id: Optional[str] = None


class FollowUpQuestion(BaseModel):
    id: str
    category: str
    question_text: str
    question_type: str  # single/multiple/text/scale/number
    options: Optional[List[QuestionOption]] = None
    required: bool = True
    score: Optional[int] = None
    unit: Optional[str] = None
    skip_logic: Optional[dict] = None


class ScoreLevel(BaseModel):
    name: str
    min_score: int
    max_score: int
    description: str
    recommendation: str


class ScoringRule(BaseModel):
    total_score: int
    levels: List[ScoreLevel]


class FollowUpAdvice(BaseModel):
    condition: str
    advice: str
    urgency: str  # low/medium/high


class FollowUpTemplateInput(BaseModel):
    disease_name: str
    disease_category: str
    patient_group: str
    follow_up_purpose: List[str]
    follow_up_frequency: str
    follow_up_method: str
    special_requirements: Optional[str] = None


class FollowUpTemplateOutput(BaseModel):
    template_name: str
    template_description: str
    disease_category: str
    estimated_duration: int
    questions: List[FollowUpQuestion]
    scoring_rule: Optional[ScoringRule] = None
    follow_up_advices: Optional[List[FollowUpAdvice]] = None


class FollowUpTemplateService:
    """随访模板生成服务"""
    
    def __init__(self):
        self.glm_client = GLMClient()
    
    async def generate_template(self, input_data: FollowUpTemplateInput) -> FollowUpTemplateOutput:
        """
        使用GLM5生成随访模板
        """
        prompt = self._build_prompt(input_data)
        response = await self.glm_client.chat(prompt)
        template = self._parse_response(response)
        return template
    
    def _build_prompt(self, input_data: FollowUpTemplateInput) -> str:
        """构建GLM5提示词"""
        
        purposes = "、".join(input_data.follow_up_purpose)
        special_req = input_data.special_requirements or "无特殊要求"
        
        return f"""你是一个专业的医疗随访模板设计专家。请根据以下信息生成一份完整的随访模板。

## 疾病信息
- 疾病名称: {input_data.disease_name}
- 疾病分类: {input_data.disease_category}
- 患者群体: {input_data.patient_group}

## 随访目的
{purposes}

## 随访设置
- 随访频率: {input_data.follow_up_frequency}
- 随访方式: {input_data.follow_up_method}

## 特殊要求
{special_req}

## 输出要求
请生成一份JSON格式的随访模板，包含以下内容：

1. 模板基本信息
   - template_name: 模板名称
   - template_description: 模板描述
   - estimated_duration: 预计随访时长(分钟)

2. 问题列表 (questions)
   每个问题包含:
   - id: 问题ID (Q1, Q2, ...)
   - category: 问题分类 (如: 症状监测、用药情况、生活方式、心理状态)
   - question_text: 问题内容
   - question_type: 问题类型 (single-单选/multiple-多选/text-文本/scale-评分/number-数字)
   - options: 选项列表 (单选/多选时需要)
     - value: 选项值
     - label: 选项文本
     - score: 分值
   - required: 是否必填
   - score: 该题分值
   - unit: 单位 (数字类型时)

3. 评分规则 (scoring_rule)
   - total_score: 总分
   - levels: 评分等级列表
     - name: 等级名称
     - min_score: 最低分
     - max_score: 最高分
     - description: 等级描述
     - recommendation: 随访建议

4. 随访建议 (follow_up_advices)
   根据不同情况给出的建议
   - condition: 触发条件
   - advice: 建议内容
   - urgency: 紧急程度 (low/medium/high)

请确保:
- 问题设计专业、全面，覆盖随访目的
- 选项设置合理，便于患者理解
- 评分规则科学，能反映患者状态
- 建议具有可操作性

直接输出JSON格式，不要添加任何解释文字。"""
    
    def _parse_response(self, response: str) -> FollowUpTemplateOutput:
        """解析GLM5响应"""
        import json
        
        # 清理响应中的markdown标记
        content = response.strip()
        if content.startswith("```json"):
            content = content[7:]
        if content.startswith("```"):
            content = content[3:]
        if content.endswith("```"):
            content = content[:-3]
        content = content.strip()
        
        # 解析JSON
        data = json.loads(content)
        
        # 构建问题列表
        questions = []
        for q in data.get("questions", []):
            options = None
            if q.get("options"):
                options = [QuestionOption(**opt) for opt in q["options"]]
            
            questions.append(FollowUpQuestion(
                id=q.get("id", ""),
                category=q.get("category", ""),
                question_text=q.get("questionText", ""),
                question_type=q.get("questionType", "single"),
                options=options,
                required=q.get("required", True),
                score=q.get("score"),
                unit=q.get("unit"),
                skip_logic=q.get("skipLogic")
            ))
        
        # 构建评分规则
        scoring_rule = None
        if data.get("scoringRule"):
            sr = data["scoringRule"]
            levels = [ScoreLevel(**level) for level in sr.get("levels", [])]
            scoring_rule = ScoringRule(
                total_score=sr.get("totalScore", 0),
                levels=levels
            )
        
        # 构建随访建议
        advices = None
        if data.get("followUpAdvices"):
            advices = [FollowUpAdvice(**a) for a in data["followUpAdvices"]]
        
        return FollowUpTemplateOutput(
            template_name=data.get("templateName", ""),
            template_description=data.get("templateDescription", ""),
            disease_category=data.get("diseaseCategory", ""),
            estimated_duration=data.get("estimatedDuration", 10),
            questions=questions,
            scoring_rule=scoring_rule,
            follow_up_advices=advices
        )
