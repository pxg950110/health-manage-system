"""
提示词优化服务
"""
import json
import asyncio
from typing import Dict, Any, List, Optional
from datetime import datetime
from collections import defaultdict
import logging

from app.config import settings

logger = logging.getLogger(__name__)


class PromptTemplate:
    """提示词模板"""

    def __init__(self, template_id: str, name: str, category: str,
                 template: str, variables: List[str] = None,
                 version: str = "1.0"):
        self.template_id = template_id
        self.name = name
        self.category = category
        self.template = template
        self.variables = variables or []
        self.version = version
        self.created_at = datetime.now()
        self.usage_count = 0
        self.total_rating = 0.0
        self.rating_count = 0

    def render(self, **kwargs) -> str:
        """渲染提示词模板"""
        try:
            return self.template.format(**kwargs)
        except KeyError as e:
            logger.error(f"Missing variable for template {self.template_id}: {e}")
            raise

    def record_feedback(self, rating: float):
        """记录反馈"""
        self.usage_count += 1
        self.total_rating += rating
        self.rating_count += 1

    @property
    def average_rating(self) -> float:
        """获取平均评分"""
        if self.rating_count == 0:
            return 0.0
        return self.total_rating / self.rating_count


class PromptOptimizer:
    """提示词优化器"""

    def __init__(self):
        """初始化优化器"""
        self.templates: Dict[str, PromptTemplate] = {}
        self.feedback_history: List[Dict[str, Any]] = []
        self.optimization_log: List[Dict[str, Any]] = []

        # 初始化默认模板
        self._init_default_templates()

    def _init_default_templates(self):
        """初始化默认提示词模板"""
        # 风险评估模板
        risk_template = PromptTemplate(
            template_id="risk_assessment_v1",
            name="健康风险评估",
            category="analysis",
            version="1.0",
            template="""请作为专业的健康风险评估专家，根据以下健康数据进行风险评估分析：

健康数据：
{data}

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
}}""",
            variables=["data"]
        )

        # 诊断建议模板
        diagnosis_template = PromptTemplate(
            template_id="diagnosis_v1",
            name="诊断建议",
            category="diagnosis",
            version="1.0",
            template="""请作为专业的医学诊断顾问，根据以下症状提供诊断建议：

症状：{symptoms}

健康数据：
{health_data}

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

注意：请包含免责声明，说明这仅供参考，不能替代专业医疗诊断。""",
            variables=["symptoms", "health_data"]
        )

        # 问卷分析模板
        questionnaire_template = PromptTemplate(
            template_id="questionnaire_v1",
            name="问卷分析",
            category="analysis",
            version="1.0",
            template="""请作为专业的健康分析师，分析以下问卷回答结果：

问卷标题：{template_title}
疾病类型：{disease_type}

问卷问题：
{questions}

用户回答：
{answers}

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
}}""",
            variables=["template_title", "disease_type", "questions", "answers"]
        )

        # 健康建议模板
        health_advice_template = PromptTemplate(
            template_id="health_advice_v1",
            name="健康建议",
            category="advice",
            version="1.0",
            template="""请作为专业的健康管理顾问，针对以下状况提供健康建议：

状况/疾病：{condition}

上下文信息：
{context}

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
}}""",
            variables=["condition", "context"]
        )

        # 对话咨询模板
        chat_template = PromptTemplate(
            template_id="chat_consultation_v1",
            name="对话咨询",
            category="chat",
            version="1.0",
            template="""你是一位专业的健康咨询助手，具备以下特点：
1. 友好、专业、富有同理心
2. 提供准确的健康信息和建议
3. 不会给出确诊，始终建议用户咨询专业医生
4. 关注用户的安全，遇到紧急情况立即建议就医
5. 使用简洁易懂的语言回答

用户问题：{message}

对话历史：
{history}

重要提示：
- 所有建议仅供参考，不能替代专业医疗诊断
- 如遇紧急情况，请立即就医或拨打急救电话""",
            variables=["message", "history"]
        )

        # 注册所有模板
        for template in [risk_template, diagnosis_template,
                        questionnaire_template, health_advice_template, chat_template]:
            self.templates[template.template_id] = template

        logger.info(f"Initialized {len(self.templates)} prompt templates")

    def get_template(self, template_id: str) -> Optional[PromptTemplate]:
        """获取模板"""
        return self.templates.get(template_id)

    def list_templates(self, category: Optional[str] = None) -> List[PromptTemplate]:
        """列出模板"""
        templates = list(self.templates.values())
        if category:
            templates = [t for t in templates if t.category == category]
        return templates

    def render_template(self, template_id: str, **kwargs) -> str:
        """渲染模板"""
        template = self.get_template(template_id)
        if not template:
            raise ValueError(f"Template not found: {template_id}")

        return template.render(**kwargs)

    def record_usage(self, template_id: str, rating: Optional[float] = None,
                     feedback: Optional[str] = None,
                     metadata: Optional[Dict[str, Any]] = None):
        """记录模板使用和反馈"""
        template = self.get_template(template_id)
        if not template:
            logger.warning(f"Template not found for usage recording: {template_id}")
            return

        if rating is not None:
            template.record_feedback(rating)

        # 记录反馈历史
        feedback_record = {
            "templateId": template_id,
            "rating": rating,
            "feedback": feedback,
            "metadata": metadata or {},
            "timestamp": datetime.now().isoformat()
        }
        self.feedback_history.append(feedback_record)

        logger.info(f"Recorded usage for template {template_id}, rating: {rating}")

    def analyze_feedback(self) -> Dict[str, Any]:
        """分析反馈数据"""
        if not self.feedback_history:
            return {
                "totalFeedback": 0,
                "averageRating": 0.0,
                "templatePerformance": []
            }

        # 按模板分组统计
        template_stats = defaultdict(lambda: {
            "count": 0,
            "totalRating": 0.0,
            "feedbacks": []
        })

        for feedback in self.feedback_history:
            tid = feedback["templateId"]
            template_stats[tid]["count"] += 1
            if feedback["rating"]:
                template_stats[tid]["totalRating"] += feedback["rating"]
            if feedback["feedback"]:
                template_stats[tid]["feedbacks"].append(feedback["feedback"])

        # 生成统计报告
        performance = []
        for tid, stats in template_stats.items():
            template = self.get_template(tid)
            if not template:
                continue

            avg_rating = stats["totalRating"] / stats["count"] if stats["count"] > 0 else 0.0

            performance.append({
                "templateId": tid,
                "templateName": template.name,
                "usageCount": stats["count"],
                "averageRating": round(avg_rating, 2),
                "version": template.version,
                "recentFeedbacks": stats["feedbacks"][-5:]  # 最近5条反馈
            })

        # 按平均评分排序
        performance.sort(key=lambda x: x["averageRating"], reverse=True)

        total_avg = sum(p["averageRating"] for p in performance) / len(performance) if performance else 0.0

        return {
            "totalFeedback": len(self.feedback_history),
            "averageRating": round(total_avg, 2),
            "templatePerformance": performance
        }

    def generate_optimization_suggestions(self) -> List[Dict[str, Any]]:
        """生成优化建议"""
        suggestions = []
        feedback_analysis = self.analyze_feedback()

        for perf in feedback_analysis["templatePerformance"]:
            tid = perf["templateId"]
            template = self.get_template(tid)

            # 低评分模板需要优化
            if perf["averageRating"] < 3.0 and perf["usageCount"] >= 5:
                suggestions.append({
                    "templateId": tid,
                    "templateName": template.name,
                    "priority": "high",
                    "reason": f"平均评分较低 ({perf['averageRating']}/5.0)",
                    "suggestion": "建议重新设计提示词结构，增加上下文信息",
                    "currentVersion": template.version
                })

            # 分析负面反馈
            negative_feedbacks = [
                f for f in perf.get("recentFeedbacks", [])
                if f and "不好" in f or "不准" in f or "模糊" in f
            ]

            if len(negative_feedbacks) >= 3:
                suggestions.append({
                    "templateId": tid,
                    "templateName": template.name,
                    "priority": "medium",
                    "reason": "收到较多负面反馈",
                    "suggestion": "建议根据用户反馈调整输出格式或内容深度",
                    "currentVersion": template.version
                })

        return suggestions

    def optimize_prompt(self, template_id: str,
                         improvement_target: str) -> Dict[str, Any]:
        """
        优化提示词

        Args:
            template_id: 模板ID
            improvement_target: 改进目标（如"提高准确性"、"增加细节"等）

        Returns:
            优化结果
        """
        template = self.get_template(template_id)
        if not template:
            raise ValueError(f"Template not found: {template_id}")

        # 生成新版本号
        old_version = template.version
        major, minor = map(int, old_version.split('.'))
        new_version = f"{major}.{minor + 1}"

        # 获取该模板的历史反馈
        template_feedbacks = [
            f for f in self.feedback_history
            if f["templateId"] == template_id and f.get("feedback")
        ]

        # 优化策略
        optimization_strategies = {
            "准确性": "增加更具体的指令和示例，要求AI基于医学知识库回答",
            "详细度": "在提示词中明确要求提供更详细的分析和建议",
            "简洁性": "要求AI使用简洁明了的语言，避免冗长",
            "结构化": "强调JSON格式要求，添加格式验证说明",
            "专业性": "增加专业医学角度的要求和免责声明"
        }

        strategy = optimization_strategies.get(
            improvement_target,
            "根据反馈优化提示词结构和内容"
        )

        # 创建优化记录
        optimization_record = {
            "templateId": template_id,
            "oldVersion": old_version,
            "newVersion": new_version,
            "improvementTarget": improvement_target,
            "strategy": strategy,
            "feedbackCount": len(template_feedbacks),
            "timestamp": datetime.now().isoformat(),
            "status": "pending_review"
        }

        self.optimization_log.append(optimization_record)

        logger.info(f"Generated optimization plan for {template_id}: {old_version} -> {new_version}")

        return {
            "templateId": template_id,
            "oldVersion": old_version,
            "newVersion": new_version,
            "improvementTarget": improvement_target,
            "strategy": strategy,
            "reviewRequired": True,
            "optimizedTemplate": template.template,  # 实际优化需要人工审核
            "suggestedChanges": self._generate_suggested_changes(
                template, improvement_target, template_feedbacks
            )
        }

    def _generate_suggested_changes(self, template: PromptTemplate,
                                   target: str, feedbacks: List[Dict]) -> List[str]:
        """生成具体的修改建议"""
        changes = []

        # 基于目标的建议
        if "准确性" in target:
            changes.append("增加医学知识库参考说明")
            changes.append("添加对不确定信息的处理指导")

        if "详细度" in target:
            changes.append("明确要求每个部分提供具体细节")
            changes.append("添加输出字数或内容深度要求")

        if "结构化" in target:
            changes.append("强化JSON格式验证说明")
            changes.append("添加输出示例")

        # 基于反馈的建议
        for feedback in feedbacks[-5:]:  # 最近5条反馈
            fb_text = feedback.get("feedback", "")
            if "不清楚" in fb_text or "模糊" in fb_text:
                changes.append("增加输出清晰度要求")
            if "太长" in fb_text:
                changes.append("添加简洁性要求")
            if "不够详细" in fb_text:
                changes.append("增加详细度要求")

        return list(set(changes))  # 去重

    def get_optimization_log(self, limit: int = 20) -> List[Dict[str, Any]]:
        """获取优化日志"""
        return self.optimization_log[-limit:]

    def create_template_version(self, base_template_id: str,
                                  new_template: str,
                                  changes: List[str]) -> PromptTemplate:
        """创建新版本模板"""
        base_template = self.get_template(base_template_id)
        if not base_template:
            raise ValueError(f"Base template not found: {base_template_id}")

        # 生成新版本号
        old_version = base_template.version
        major, minor = map(int, old_version.split('.'))
        new_version = f"{major}.{minor + 1}"

        # 创建新模板
        new_template_obj = PromptTemplate(
            template_id=f"{base_template.template_id}_v{new_version.replace('.', '_')}",
            name=base_template.name,
            category=base_template.category,
            template=new_template,
            variables=base_template.variables,
            version=new_version
        )

        # 注册新模板
        self.templates[new_template_obj.template_id] = new_template_obj

        # 记录变更日志
        self.optimization_log.append({
            "templateId": base_template_id,
            "newTemplateId": new_template_obj.template_id,
            "oldVersion": old_version,
            "newVersion": new_version,
            "changes": changes,
            "timestamp": datetime.now().isoformat(),
            "status": "created"
        })

        logger.info(f"Created new template version: {new_template_obj.template_id}")

        return new_template_obj


# 全局实例
prompt_optimizer = PromptOptimizer()
