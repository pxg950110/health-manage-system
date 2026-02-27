"""
GLM AI服务
"""
from zhipuai import ZhipuAI
import asyncio
from typing import Dict, Any, List, Optional
from datetime import datetime
import json
import logging

from app.config import settings

logger = logging.getLogger(__name__)


class GLMService:
    """GLM AI服务类"""

    def __init__(self):
        """初始化GLM客户端"""
        if not settings.ZHIPUAI_API_KEY:
            logger.warning("ZHIPUAI_API_KEY not set, using mock mode")
            self.client = None
        else:
            self.client = ZhipuAI(api_key=settings.ZHIPUAI_API_KEY)

    async def analyze_risk(self, user_id: int, data: Dict[str, Any]) -> Dict[str, Any]:
        """
        健康风险评估

        Args:
            user_id: 用户ID
            data: 评估数据

        Returns:
            分析结果
        """
        prompt = self._build_risk_assessment_prompt(data)

        if self.client:
            try:
                response = await asyncio.to_thread(
                    self._call_glm,
                    prompt,
                    "健康风险评估报告"
                )
                return self._parse_risk_response(response)
            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_mock_risk_assessment(data)
        else:
            logger.warning("使用模拟风险评估结果")
            return self._get_mock_risk_assessment(data)

    async def suggest_diagnosis(self, user_id: int, symptoms: List[str],
                                health_data: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """
        诊断建议

        Args:
            user_id: 用户ID
            symptoms: 症状列表
            health_data: 健康数据

        Returns:
            诊断建议
        """
        prompt = self._build_diagnosis_prompt(symptoms, health_data)

        if self.client:
            try:
                response = await asyncio.to_thread(
                    self._call_glm,
                    prompt,
                    "诊断建议报告"
                )
                return self._parse_diagnosis_response(response)
            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_mock_diagnosis(symptoms)
        else:
            logger.warning("使用模拟诊断建议")
            return self._get_mock_diagnosis(symptoms)

    async def analyze_questionnaire(self, user_id: int, template_title: str,
                                    disease_type: str, answers: Dict[str, Any],
                                    questions: List[Dict[str, Any]]) -> Dict[str, Any]:
        """
        问卷分析

        Args:
            user_id: 用户ID
            template_title: 问卷模板标题
            disease_type: 疾病类型
            answers: 问卷答案
            questions: 问卷问题

        Returns:
            问卷分析结果
        """
        prompt = self._build_questionnaire_prompt(
            template_title, disease_type, questions, answers
        )

        if self.client:
            try:
                response = await asyncio.to_thread(
                    self._call_glm,
                    prompt,
                    "问卷分析报告"
                )
                return self._parse_questionnaire_response(response)
            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_mock_questionnaire_analysis(disease_type, answers)
        else:
            logger.warning("使用模拟问卷分析")
            return self._get_mock_questionnaire_analysis(disease_type, answers)

    async def generate(self, prompt: str, system_prompt: Optional[str] = None,
                       temperature: float = 0.7, max_tokens: int = 2000) -> str:
        """
        通用文本生成方法

        Args:
            prompt: 用户提示词
            system_prompt: 系统提示词（可选）
            temperature: 温度参数
            max_tokens: 最大token数

        Returns:
            生成的文本
        """
        if self.client:
            try:
                messages = []
                if system_prompt:
                    messages.append({"role": "system", "content": system_prompt})
                messages.append({"role": "user", "content": prompt})

                def call_api():
                    response = self.client.chat.completions.create(
                        model=settings.DEFAULT_MODEL,
                        messages=messages,
                        max_tokens=max_tokens,
                        temperature=temperature
                    )
                    return response.choices[0].message.content

                result = await asyncio.to_thread(call_api)
                return result
            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_mock_generate_response(prompt)
        else:
            logger.warning("使用模拟生成结果")
            return self._get_mock_generate_response(prompt)

    async def generate_health_advice(self, user_id: int, condition: str,
                                     context: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """
        生成健康建议

        Args:
            user_id: 用户ID
            condition: 健康状况或疾病
            context: 上下文信息

        Returns:
            健康建议
        """
        prompt = self._build_health_advice_prompt(condition, context)

        if self.client:
            try:
                response = await asyncio.to_thread(
                    self._call_glm,
                    prompt,
                    "健康建议"
                )
                return self._parse_health_advice_response(response)
            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_mock_health_advice(condition)
        else:
            logger.warning("使用模拟健康建议")
            return self._get_mock_health_advice(condition)

    # ==================== Prompt构建方法 ====================

    def _build_risk_assessment_prompt(self, data: Dict[str, Any]) -> str:
        """构建风险评估提示词"""
        return f"""请作为专业的健康风险评估专家，根据以下健康数据进行风险评估分析：

健康数据：
{json.dumps(data, ensure_ascii=False, indent=2)}

请提供以下分析：
1. 整体风险评估（低/中/高风险）
2. 主要风险因素识别
3. 具体的健康建议
4. 建议的医学检查项目
5. 生活方式改善建议

请以JSON格式返回结果：
{{
    "riskLevel": "低/中/高",
    "riskFactors": ["因素1", "因素2", ...],
    "analysis": "详细分析...",
    "recommendations": ["建议1", "建议2", ...],
    "recommendedTests": ["检查1", "检查2", ...],
    "lifestyleChanges": ["改变1", "改变2", ...]
}}
"""

    def _build_diagnosis_prompt(self, symptoms: List[str],
                                health_data: Optional[Dict[str, Any]]) -> str:
        """构建诊断建议提示词"""
        health_info = json.dumps(health_data, ensure_ascii=False) if health_data else "无额外数据"
        return f"""请作为专业的医学诊断顾问，根据以下症状提供诊断建议：

症状：{', '.join(symptoms)}

健康数据：
{health_info}

请提供：
1. 可能的疾病或状况（按可能性排序）
2. 需要进行的检查
3. 紧急程度评估
4. 建议就医的科室
5. 自我护理建议

请以JSON格式返回结果：
{{
    "possibleConditions": [
        {{"condition": "疾病名称", "probability": "高/中/低", "description": "描述"}}
    ],
    "recommendedTests": ["检查1", "检查2", ...],
    "urgency": "紧急/尽快/常规",
    "department": "建议科室",
    "selfCare": ["建议1", "建议2", ...],
    "disclaimer": "免责声明..."
}}

注意：请包含免责声明，说明这仅供参考，不能替代专业医疗诊断。
"""

    def _build_questionnaire_prompt(self, template_title: str, disease_type: str,
                                    questions: List[Dict[str, Any]],
                                    answers: Dict[str, Any]) -> str:
        """构建问卷分析提示词"""
        return f"""请作为专业的健康分析师，分析以下问卷回答结果：

问卷标题：{template_title}
疾病类型：{disease_type}

问卷问题：
{json.dumps(questions, ensure_ascii=False, indent=2)}

用户回答：
{json.dumps(answers, ensure_ascii=False, indent=2)}

请提供：
1. 问卷答案的整体评估
2. 主要发现
3. 风险等级评估
4. 具体建议
5. 是否建议就医

请以JSON格式返回结果：
{{
    "overallAssessment": "整体评估...",
    "keyFindings": ["发现1", "发现2", ...],
    "riskLevel": "低/中/高",
    "recommendations": ["建议1", "建议2", ...],
    "shouldSeeDoctor": true/false,
    "suggestedDepartment": "建议科室",
    "nextSteps": ["步骤1", "步骤2", ...]
}}
"""

    def _build_health_advice_prompt(self, condition: str,
                                    context: Optional[Dict[str, Any]]) -> str:
        """构建健康建议提示词"""
        context_info = json.dumps(context, ensure_ascii=False) if context else "无额外信息"
        return f"""请作为专业的健康管理顾问，针对以下状况提供健康建议：

状况/疾病：{condition}

上下文信息：
{context_info}

请提供：
1. 日常护理建议
2. 饮食建议
3. 运动建议
4. 生活方式调整建议
5. 需要避免的事项

请以JSON格式返回结果：
{{
    "dailyCare": ["建议1", "建议2", ...],
    "dietRecommendations": ["建议1", "建议2", ...],
    "exerciseRecommendations": ["建议1", "建议2", ...],
    "lifestyleChanges": ["改变1", "改变2", ...],
    "thingsToAvoid": ["避免1", "避免2", ...],
    "additionalNotes": "其他建议..."
}}
"""

    # ==================== GLM API调用 ====================

    def _call_glm(self, prompt: str, response_format: str) -> str:
        """调用GLM API"""
        response = self.client.chat.completions.create(
            model=settings.DEFAULT_MODEL,
            messages=[
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            max_tokens=settings.MAX_TOKENS,
            temperature=settings.TEMPERATURE
        )
        return response.choices[0].message.content

    # ==================== 响应解析方法 ====================

    def _parse_risk_response(self, response: str) -> Dict[str, Any]:
        """解析风险评估响应"""
        try:
            start_idx = response.find('{')
            end_idx = response.rfind('}') + 1
            if start_idx >= 0 and end_idx > start_idx:
                json_str = response[start_idx:end_idx]
                result = json.loads(json_str)
                return {
                    "result": result,
                    "confidenceScore": 0.85,
                    "modelUsed": settings.DEFAULT_MODEL,
                    "recommendations": result.get("recommendations", [])
                }
        except Exception as e:
            logger.error(f"解析风险评估响应失败: {e}")

        return {
            "result": {"analysis": response},
            "confidenceScore": 0.7,
            "modelUsed": settings.DEFAULT_MODEL,
            "recommendations": []
        }

    def _parse_diagnosis_response(self, response: str) -> Dict[str, Any]:
        """解析诊断建议响应"""
        try:
            start_idx = response.find('{')
            end_idx = response.rfind('}') + 1
            if start_idx >= 0 and end_idx > start_idx:
                json_str = response[start_idx:end_idx]
                result = json.loads(json_str)
                return {
                    "result": result,
                    "confidenceScore": 0.75,
                    "modelUsed": settings.DEFAULT_MODEL,
                    "recommendations": result.get("selfCare", [])
                }
        except Exception as e:
            logger.error(f"解析诊断建议响应失败: {e}")

        return {
            "result": {"analysis": response},
            "confidenceScore": 0.65,
            "modelUsed": settings.DEFAULT_MODEL,
            "recommendations": []
        }

    def _parse_questionnaire_response(self, response: str) -> Dict[str, Any]:
        """解析问卷分析响应"""
        try:
            start_idx = response.find('{')
            end_idx = response.rfind('}') + 1
            if start_idx >= 0 and end_idx > start_idx:
                json_str = response[start_idx:end_idx]
                result = json.loads(json_str)
                return {
                    "result": result,
                    "confidenceScore": 0.80,
                    "modelUsed": settings.DEFAULT_MODEL,
                    "recommendations": result.get("recommendations", [])
                }
        except Exception as e:
            logger.error(f"解析问卷分析响应失败: {e}")

        return {
            "result": {"analysis": response},
            "confidenceScore": 0.70,
            "modelUsed": settings.DEFAULT_MODEL,
            "recommendations": []
        }

    def _parse_health_advice_response(self, response: str) -> Dict[str, Any]:
        """解析健康建议响应"""
        try:
            start_idx = response.find('{')
            end_idx = response.rfind('}') + 1
            if start_idx >= 0 and end_idx > start_idx:
                json_str = response[start_idx:end_idx]
                result = json.loads(json_str)
                return {
                    "result": result,
                    "confidenceScore": 0.85,
                    "modelUsed": settings.DEFAULT_MODEL,
                    "recommendations": result.get("dailyCare", [])
                }
        except Exception as e:
            logger.error(f"解析健康建议响应失败: {e}")

        return {
            "result": {"advice": response},
            "confidenceScore": 0.75,
            "modelUsed": settings.DEFAULT_MODEL,
            "recommendations": []
        }

    # ==================== 模拟数据方法 ====================

    def _get_mock_risk_assessment(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """获取模拟风险评估结果"""
        age = data.get("age", 40)
        return {
            "result": {
                "riskLevel": "中",
                "riskFactors": [
                    f"年龄因素: {age}岁",
                    "需要更多健康数据进行评估"
                ],
                "analysis": "基于有限的数据，建议进行更全面的健康检查。",
                "recommendations": [
                    "定期进行健康体检",
                    "保持健康的生活方式",
                    "如有不适及时就医"
                ],
                "recommendedTests": [
                    "血压测量",
                    "血糖检测",
                    "血脂检查"
                ],
                "lifestyleChanges": [
                    "均衡饮食",
                    "适量运动",
                    "充足睡眠"
                ]
            },
            "confidenceScore": 0.6,
            "modelUsed": "mock-model",
            "recommendations": ["定期进行健康体检", "保持健康的生活方式"]
        }

    def _get_mock_diagnosis(self, symptoms: List[str]) -> Dict[str, Any]:
        """获取模拟诊断建议"""
        return {
            "result": {
                "possibleConditions": [
                    {
                        "condition": "需要专业诊断",
                        "probability": "高",
                        "description": "基于症状描述，建议咨询专业医生"
                    }
                ],
                "recommendedTests": ["血常规", "尿常规", "体温测量"],
                "urgency": "根据症状严重程度决定",
                "department": "全科/内科",
                "selfCare": [
                    "多休息",
                    "多喝水",
                    "密切观察症状变化"
                ],
                "disclaimer": "此分析仅供参考，不能替代专业医疗诊断。如有严重症状，请立即就医。"
            },
            "confidenceScore": 0.5,
            "modelUsed": "mock-model",
            "recommendations": ["建议咨询专业医生", "密切观察症状变化"]
        }

    def _get_mock_questionnaire_analysis(self, disease_type: str,
                                        answers: Dict[str, Any]) -> Dict[str, Any]:
        """获取模拟问卷分析结果"""
        return {
            "result": {
                "overallAssessment": f"关于{disease_type}的问卷已提交，感谢您的参与。",
                "keyFindings": [
                    "问卷数据已记录",
                    "建议定期进行相关健康检查"
                ],
                "riskLevel": "待评估",
                "recommendations": [
                    "保持健康的生活方式",
                    "定期进行健康检查",
                    "如有不适及时就医"
                ],
                "shouldSeeDoctor": False,
                "suggestedDepartment": "",
                "nextSteps": [
                    "持续关注健康状况",
                    "按计划进行健康检查"
                ]
            },
            "confidenceScore": 0.6,
            "modelUsed": "mock-model",
            "recommendations": ["保持健康的生活方式", "定期进行健康检查"]
        }

    def _get_mock_health_advice(self, condition: str) -> Dict[str, Any]:
        """获取模拟健康建议"""
        return {
            "result": {
                "dailyCare": [
                    "保持良好的作息习惯",
                    "注意个人卫生"
                ],
                "dietRecommendations": [
                    "均衡饮食",
                    "多吃蔬菜水果",
                    "适量饮水"
                ],
                "exerciseRecommendations": [
                    "适量运动",
                    "选择适合的运动方式"
                ],
                "lifestyleChanges": [
                    "戒烟限酒",
                    "保持良好心态"
                ],
                "thingsToAvoid": [
                    "过度劳累",
                    "不良饮食习惯"
                ],
                "additionalNotes": f"关于{condition}的更多建议，请咨询专业医生。"
            },
            "confidenceScore": 0.7,
            "modelUsed": "mock-model",
            "recommendations": ["保持良好的作息习惯", "均衡饮食", "适量运动"]
        }

    def _get_mock_generate_response(self, prompt: str) -> str:
        """获取模拟生成响应"""
        # 简单的关键词匹配来生成响应
        import re

        # 尝试从提示词中提取查询意图
        conditions = []
        entities = []

        # 检测年龄
        age_match = re.search(r'(\d+)岁', prompt)
        if age_match:
            age = age_match.group(1)
            if "以上" in prompt:
                conditions.append({"field": "age", "operator": ">=", "value": age, "display_text": f"{age}岁以上"})
            elif "以下" in prompt:
                conditions.append({"field": "age", "operator": "<=", "value": age, "display_text": f"{age}岁以下"})
            else:
                conditions.append({"field": "age", "operator": "~", "value": age, "display_text": f"{age}岁左右"})

        # 检测天数（手术时间等）
        days_match = re.search(r'(\d+)\s*天', prompt)
        if days_match:
            days = days_match.group(1)
            if "内" in prompt or "以内" in prompt:
                conditions.append({"field": "surgeryDays", "operator": "<=", "value": days, "display_text": f"{days}天内手术"})
            elif "前" in prompt:
                conditions.append({"field": "surgeryDays", "operator": ">=", "value": days, "display_text": f"{days}天前手术"})

        # 检测手术相关
        if "手术" in prompt:
            if "surgeryDays" not in [c.get("field") for c in conditions]:
                conditions.append({"field": "hasSurgery", "operator": "=", "value": "true", "display_text": "有手术记录"})

        # 检测性别
        if "男" in prompt and "女" not in prompt:
            conditions.append({"field": "gender", "operator": "=", "value": "male", "display_text": "男性"})
        elif "女" in prompt:
            conditions.append({"field": "gender", "operator": "=", "value": "female", "display_text": "女性"})

        # 扩展疾病列表
        diseases = [
            "高血压", "糖尿病", "冠心病", "脑卒中", "中风", "慢性肾病", "慢阻肺", "哮喘",
            "鼻窦炎", "肺炎", "支气管炎", "胃炎", "肝炎", "肾炎", "心脏病",
            "骨折", "白内障", "青光眼", "关节炎", "颈椎病", "腰椎间盘突出"
        ]
        for disease in diseases:
            if disease in prompt:
                conditions.append({"field": "medicalHistory", "operator": "contains", "value": disease, "display_text": f"患有{disease}"})
                entities.append({"type": "disease", "value": disease})
                break

        # 检测风险等级
        if "高危" in prompt or "高风险" in prompt:
            conditions.append({"field": "riskLevel", "operator": "=", "value": "critical", "display_text": "高风险"})
        elif "中危" in prompt or "中风险" in prompt:
            conditions.append({"field": "riskLevel", "operator": "=", "value": "high", "display_text": "中高风险"})

        # 检测状态
        if "住院" in prompt or "在院" in prompt:
            conditions.append({"field": "status", "operator": "=", "value": "hospitalized", "display_text": "住院中"})

        # 如果没有识别到任何条件，尝试作为疾病关键词处理
        if not conditions:
            # 提取可能的关键词作为疾病搜索
            keywords = re.findall(r'([\u4e00-\u9fa5]{2,4})患者', prompt)
            if keywords:
                keyword = keywords[0]
                conditions.append({"field": "medicalHistory", "operator": "contains", "value": keyword, "display_text": f"患有{keyword}"})
                entities.append({"type": "disease", "value": keyword})

        import json
        result = {
            "intent": "search",
            "conditions": conditions,
            "entities": entities,
            "confidence": 0.8
        }
        return json.dumps(result, ensure_ascii=False)


# 全局实例
glm_service = GLMService()
