"""
智能检索助手 - 更真实的对话服务
"""
import logging
from typing import Dict, Any, List, Optional
from datetime import datetime

logger = logging.getLogger(__name__)


class IntelligentSearchAssistant:
    """智能检索助手 - 模拟真实医生/护士的对话风格"""

    def __init__(self):
        # 常见搜索场景的预设回复模板
        self.greeting_templates = [
            "您好！我是您的智能检索助手。我可以帮您快速找到需要的患者信息。请告诉我您想查询什么条件？",
            "您好！有什么我可以帮您的吗？您可以告诉我患者的年龄、性别、疾病等任何条件。",
            "您好！我可以帮您根据各种条件筛选患者，比如年龄范围、性别、疾病类型、风险等级等。"
        ]

        # 确认提取条件的回复
        self.confirmation_templates = [
            "好的，我来帮您查找{conditions_desc}的患者。",
            "明白，正在为您筛选{conditions_desc}的患者信息...",
            "好的，正在查找符合条件（{conditions_desc}）的患者。",
            "收到！让我为您查找{conditions_desc}的患者。"
        ]

        # 无条件的回复
        self.no_condition_templates = [
            "请问您想查询哪类患者呢？您可以告诉我：\n" +
            "• 年龄范围（如：60岁以上、20-40岁）\n" +
            "• 性别（男/女）\n" +
            "• 疾病类型（如：高血压、糖尿病）\n" +
            "• 患者状态（在院/出院）\n" +
            "• 风险等级（高/中/低）",

            "好的，请告诉我您的查询条件。例如：\n" +
            "「60岁以上高血压患者」\n" +
            "「女性糖尿病患者」\n" +
            "「住院的高风险患者」",

            "我准备好了！请描述您要查找的患者特征，我会帮您精确匹配。"
        ]

        # 搜索结果为空的回复
        self.no_result_templates = [
            "抱歉，没有找到符合条件{conditions_desc}的患者。\n\n建议：\n• 检查一下条件是否太严格\n• 尝试减少一些筛选条件\n• 扩大年龄范围或其他数值范围",

            "没有找到符合条件的患者。您要试试调整一下搜索条件吗？",
            "暂无匹配结果。您可以换个条件试试看。"
        ]

        # 有搜索结果的回复
        self.has_result_templates = [
            "为您找到了{count}位符合条件的患者{conditions_desc_prefix}。",
            "找到{count}位患者！{conditions_desc_prefix}的详细信息如下。",
            "共{count}位患者{conditions_desc_prefix}已为您列出。"
        ]

        # 错误情况的处理
        self.error_templates = [
            "抱歉，我遇到了一些问题。请稍后再试，或直接使用我们的高级筛选功能。",
            "系统处理繁忙，建议您稍后重试。"
        ]

    def get_greeting(self) -> str:
        """获取开场白"""
        import random
        return random.choice(self.greeting_templates)

    def get_no_condition_response(self) -> str:
        """获取无条件时的引导回复"""
        import random
        return random.choice(self.no_condition_templates)

    def get_confirmation_response(self, conditions: List[Dict]) -> str:
        """获取确认提取条件的回复"""
        import random

        conditions_desc = self._format_conditions(conditions)
        template = random.choice(self.confirmation_templates)
        return template.format(conditions_desc=conditions_desc)

    def get_no_result_response(self, conditions: List[Dict]) -> str:
        """获取无结果的回复"""
        import random
        conditions_desc = self._format_conditions(conditions)
        return random.choice(self.no_result_templates).format(conditions_desc=conditions_desc)

    def get_has_result_response(self, count: int, conditions: List[Dict]) -> str:
        """获取有结果的回复"""
        import random
        conditions_desc_prefix = self._format_conditions(conditions) if conditions else ""
        template = random.choice(self.has_result_templates)

        response = template.format(count=count, conditions_desc_prefix=conditions_desc_prefix)

        # 添加后续建议
        if count > 0:
            response += "\n\n💡 您可以：\n• 点击患者卡片查看详情\n• 添加更多筛选条件进一步缩小范围\n• 导出结果列表"

        return response

    def get_error_response(self, error_msg: str = None) -> str:
        """获取错误回复"""
        import random
        response = random.choice(self.error_templates)
        if error_msg:
            response += f"\n\n错误详情：{error_msg}"
        return response

    def format_search_summary(self, patient_count: int,
                               conditions: List[Dict],
                               execution_time_ms: int) -> Dict[str, Any]:
        """格式化搜索结果摘要"""
        return {
            "message": self.get_has_result_response(patient_count, conditions),
            "summary": {
                "patientCount": patient_count,
                "conditions": conditions,
                "executionTime": f"{execution_time_ms/1000:.2f}秒"
            },
            "suggestions": self._get_contextual_suggestions(conditions, patient_count)
        }

    def _format_conditions(self, conditions: List[Dict]) -> str:
        """格式化条件描述"""
        if not conditions:
            return ""

        parts = []
        for condition in conditions:
            field = condition.get("field", "")
            operator = condition.get("operator", "")
            value = condition.get("value", "")
            display_text = condition.get("displayText", "")

            # 使用displayText如果可用，否则构建描述
            if display_text:
                parts.append(display_text)
            else:
                # 构建友好的字段描述
                field_name = self._translate_field_name(field)
                parts.append(f"{field_name}{value}")

        if len(parts) <= 2:
            return "、".join(parts)
        else:
            return "、".join(parts[:3]) + "等"

    def _translate_field_name(self, field: str) -> str:
        """翻译字段名称"""
        field_map = {
            "name": "姓名",
            "age": "年龄",
            "gender": "性别",
            "status": "状态",
            "riskLevel": "风险等级",
            "bloodType": "血型",
            "diseaseKeyword": "疾病",
            "city": "城市"
        }
        return field_map.get(field, field)

    def _get_contextual_suggestions(self, conditions: List[Dict],
                                    result_count: int) -> List[str]:
        """根据搜索条件和结果获取上下文建议"""
        suggestions = []

        # 基于条件的建议
        for condition in conditions:
            field = condition.get("field", "")

            if field == "age" and result_count > 10:
                suggestions.append("年龄范围太广？可以缩小范围获得更精确的结果")

            if field == "riskLevel" and condition.get("value") in ["high", "critical"]:
                suggestions.append("🚨 高风险患者需要重点关注，建议查看随访记录")

        # 基于结果数量的建议
        if result_count == 0:
            suggestions.append("试试放宽一些搜索条件")
            suggestions.append("查看全部患者列表")
        elif result_count > 50:
            suggestions.append("结果较多，建议添加更多筛选条件")
            suggestions.append("可以按就诊时间或风险等级排序")
        elif result_count <= 5:
            suggestions.append("结果较少，可以移除部分条件")
            suggestions.append("查看相似条件的患者")

        # 通用建议
        if not suggestions:
            suggestions = [
                "查看患者详情",
                "导出患者列表",
                "查看相似患者"
            ]

        return suggestions[:3]


# 全局实例
intelligent_assistant = IntelligentSearchAssistant()
