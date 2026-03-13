"""
智能检索解析API - 基于JSON配置的动态字段映射
"""
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
from app.services.glm_service import glm_service
from app.services.intelligent_assistant import intelligent_assistant
import json
import os
import logging
import time

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/smart-search", tags=["Smart Search"])

# 加载搜索字段配置
SEARCH_FIELDS_CONFIG_PATH = os.path.join(
    os.path.dirname(__file__), "..", "config", "search_fields.json"
)

def load_search_config() -> Dict[str, Any]:
    """加载搜索字段配置"""
    try:
        with open(SEARCH_FIELDS_CONFIG_PATH, 'r', encoding='utf-8') as f:
            config = json.load(f)
        logger.info(f"成功加载搜索字段配置: {config.get('version')}")
        return config
    except Exception as e:
        logger.error(f"加载搜索字段配置失败: {str(e)}")
        return {}


# 全局配置变量
_search_config = load_search_config()


def get_search_config() -> Dict[str, Any]:
    """获取搜索配置"""
    global _search_config
    if not _search_config:
        _search_config = load_search_config()
    return _search_config


def reload_search_config():
    """重新加载搜索配置（用于配置更新后）"""
    global _search_config
    _search_config = load_search_config()


class SearchCondition(BaseModel):
    """搜索条件"""
    field: str
    operator: str
    value: str
    display_text: Optional[str] = None


class ChatMessage(BaseModel):
    """对话消息"""
    role: str  # user, assistant, system
    content: str


class ParsedQuery(BaseModel):
    """解析后的查询"""
    original_query: str
    intent: str
    conditions: List[SearchCondition]
    entities: List[Dict[str, Any]]
    confidence: float
    accumulated_conditions: List[SearchCondition] = []  # 累积的条件


class ParseRequest(BaseModel):
    """解析请求"""
    query: str
    conversation_history: Optional[List[ChatMessage]] = None  # 对话历史
    existing_conditions: Optional[List[SearchCondition]] = None  # 已有的条件


def get_all_fields_mapping() -> Dict[str, Dict]:
    """获取所有字段的映射信息"""
    config = get_search_config()
    fields_mapping = {}

    for table_key, table_config in config.get("tables", {}).items():
        for field in table_config.get("fields", []):
            fields_mapping[field["field"]] = {
                "display_name": field.get("display_name", field["field"]),
                "field_type": field.get("field_type", "string"),
                "operators": field.get("operators", ["="]),
                "values": field.get("values", {}),
                "examples": field.get("examples", []),
                "table": table_key,
                "table_alias": table_config.get("table_alias", table_key)
            }

    return fields_mapping


def build_system_prompt() -> str:
    """根据配置动态构建系统提示词"""
    config = get_search_config()
    fields_mapping = get_all_fields_mapping()

    # 构建字段映射说明
    field_mappings_lines = []
    field_mappings_lines.append("数据库字段映射规则：\n")

    # 按表分组显示
    for table_key, table_config in config.get("tables", {}).items():
        table_alias = table_config.get("table_alias", table_key)
        field_mappings_lines.append(f"\n【{table_alias}】")

        for field in table_config.get("fields", []):
            field_name = field["field"]
            display_name = field.get("display_name", field_name)
            field_type = field.get("field_type", "string")
            operators = field.get("operators", ["="])
            examples = field.get("examples", [])

            # 构建操作符说明
            op_desc = ", ".join(operators)

            # 构建值说明
            value_desc = ""
            if field.get("values"):
                value_items = [f"{k}={v}" for k, v in field["values"].items()]
                value_desc = f" ({', '.join(value_items)})"
            elif field_type == "enum":
                value_desc = " (枚举值)"

            # 构建示例说明
            example_desc = ""
            if examples:
                example_desc = f" | 示例: {', '.join(examples[:3])}"

            field_mappings_lines.append(
                f"- {field_name} -> {display_name} ({op_desc}){value_desc}{example_desc}"
            )

    # 添加同义词映射
    synonym_mappings = config.get("synonym_mappings", {})
    if synonym_mappings:
        field_mappings_lines.append("\n\n同义词映射（用于理解用户输入）：")
        for term, synonyms in synonym_mappings.items():
            field_mappings_lines.append(f"- {term} = {', '.join(synonyms)}")

    # 添加复杂模式
    complex_patterns = config.get("complex_patterns", [])
    if complex_patterns:
        field_mappings_lines.append("\n\n复杂查询模式支持：")
        for pattern in complex_patterns:
            field_mappings_lines.append(f"- {pattern['pattern']}: {pattern['description']}")
            field_mappings_lines.append(f"  模板: {pattern['template']}")
            field_mappings_lines.append(f"  示例: {', '.join(pattern['examples'][:2])}")

    field_mappings_text = "\n".join(field_mappings_lines)

    system_prompt = f"""你是一个医疗系统的智能检索助手。你的任务是解析用户的自然语言查询，转换为数据库字段搜索条件。

{field_mappings_text}

重要规则：
1. 支持连续对话，理解用户的追加条件
2. 如果用户说"还要"、"并且"、"也"、"另外"等词，表示添加新条件
3. 如果用户说"不要"、"除了"、"排除"、"不是"等词，表示要排除某些条件（暂不处理排除，只提醒用户）
4. 每次返回当前完整的条件列表，包含之前已有的条件和新提取的条件
5. 对于日期相关的查询（如"3天内"、"最近一周"），使用相对日期理解
6. 对于疾病名称，使用同义词映射来匹配标准名称
7. 年龄范围查询使用"between"操作符，值格式为"最小值-最大值"

返回JSON格式（必须严格按照此格式返回）：
{{
    "intent": "search",
    "conditions": [
        {{"field": "gender", "operator": "=", "value": "female", "displayText": "女性"}},
        {{"field": "age", "operator": ">=", "value": "60", "displayText": "60岁以上"}}
    ],
    "entities": [{{"type": "实体类型", "value": "实体值"}}],
    "confidence": 0.9
}}

重要：每个条件必须包含displayText字段，用于显示给用户的友好文本。
"""

    return system_prompt


def get_display_text(field: str, operator: str, value: str) -> str:
    """根据字段、操作符和值生成显示文本"""
    config = get_search_config()
    fields_mapping = get_all_fields_mapping()

    # 获取字段配置
    field_config = fields_mapping.get(field, {})
    display_name = field_config.get("display_name", field)

    # 枚举类型，查找对应的显示值
    if "values" in field_config:
        value_display = field_config["values"].get(value, value)
        return value_display

    # 年龄特殊处理
    if field == "age":
        if operator == ">=":
            return f"{value}岁以上"
        elif operator == "<=":
            return f"{value}岁以下"
        elif operator == "between":
            return f"{value}岁"
        else:
            return f"{value}岁"

    # 日期相关处理
    if "date" in field.lower():
        if operator == ">=":
            return f"{display_name} >= {value}"
        elif operator == "<=":
            return f"{display_name} <= {value}"
        elif operator == "between":
            return f"{display_name}范围: {value}"

    # 包含/模糊匹配
    if operator in ["contains", "like"]:
        return f"{display_name}包含{value}"

    # 精确匹配
    if operator == "=":
        return f"{display_name}: {value}"

    # 默认
    return f"{display_name} {operator} {value}"


def format_existing_conditions(conditions: List[SearchCondition]) -> str:
    """将已有条件格式化为文本"""
    if not conditions:
        return "暂无搜索条件"

    parts = []
    for cond in conditions:
        display = cond.display_text or get_display_text(cond.field, cond.operator, cond.value)
        parts.append(f"- {display}")

    return "\n".join(parts)


def format_available_fields() -> str:
    """格式化可用字段列表（用于前端展示）"""
    config = get_search_config()
    result = []

    for table_key, table_config in config.get("tables", {}).items():
        table_info = {
            "table": table_key,
            "table_alias": table_config.get("table_alias", table_key),
            "fields": []
        }

        for field in table_config.get("fields", []):
            field_info = {
                "field": field["field"],
                "display_name": field.get("display_name", field["field"]),
                "field_type": field.get("field_type", "string"),
                "operators": field.get("operators", ["="]),
                "examples": field.get("examples", [])
            }

            if field.get("values"):
                field_info["values"] = field["values"]

            table_info["fields"].append(field_info)

        result.append(table_info)

    return result


@router.get("/config")
async def get_search_config_api():
    """获取搜索字段配置（用于前端展示支持的检索字段）"""
    config = get_search_config()

    return {
        "version": config.get("version", "unknown"),
        "description": config.get("description", ""),
        "last_updated": config.get("last_updated", ""),
        "tables": format_available_fields()
    }


@router.post("/parse", response_model=ParsedQuery)
async def parse_search_query(request: ParseRequest):
    """
    解析自然语言查询，转换为数据库字段搜索条件
    支持连续对话，会累积之前提取的搜索条件
    """
    query = request.query
    if not query or not query.strip():
        raise HTTPException(status_code=400, detail="查询内容不能为空")

    try:
        # 构建对话上下文
        conversation_context = ""
        if request.conversation_history:
            # 将对话历史转换为上下文
            history_text = []
            for msg in request.conversation_history[-5:]:  # 只取最近5条消息
                if msg.role == "user":
                    history_text.append(f"用户: {msg.content}")
                elif msg.role == "assistant":
                    # 只保留助手回复中的关键信息
                    content = msg.content
                    if "我已理解您的需求" in content or "请确认" in content:
                        # 提取条件部分
                        lines = content.split('\n')
                        condition_lines = []
                        for line in lines:
                            if line.strip().startswith('✓') or line.strip().startswith('-'):
                                condition_lines.append(line.strip())
                        if condition_lines:
                            content = '\n'.join(condition_lines)
                    history_text.append(f"助手: {content}")

            if history_text:
                conversation_context = "\n".join(history_text) + "\n\n"

        # 构建已有条件描述
        existing_conditions_text = ""
        if request.existing_conditions:
            existing_conditions_text = f"\n当前已确定的搜索条件：\n{format_existing_conditions(request.existing_conditions)}\n"

        # 获取动态生成的系统提示词
        system_prompt = build_system_prompt()

        user_prompt = f"""{conversation_context}{existing_conditions_text}用户的新查询：{query}

请根据对话历史和已有条件，解析用户新的查询。如果用户在追加条件，请返回所有条件（已有+新条件）。
只返回JSON，不要有其他文字说明。"""

        response = await glm_service.generate(
            prompt=user_prompt,
            system_prompt=system_prompt,
            temperature=0.3,
            max_tokens=2000
        )

        # 解析AI返回的JSON
        import re

        # 提取JSON部分
        json_match = re.search(r'\{[\s\S]*\}', response)
        if not json_match:
            raise HTTPException(status_code=500, detail="AI解析失败，无法返回有效JSON")

        result_data = json.loads(json_match.group())

        # 构建返回对象，自动补全displayText
        conditions = []
        for cond in result_data.get("conditions", []):
            # 如果AI没有提供displayText或为空，自动生成
            display_text = cond.get("displayText")
            if not display_text or display_text == "null" or display_text is None:
                display_text = get_display_text(cond["field"], cond["operator"], cond["value"])

            conditions.append(SearchCondition(
                field=cond["field"],
                operator=cond["operator"],
                value=cond["value"],
                display_text=display_text
            ))

        parsed = ParsedQuery(
            original_query=query,
            intent=result_data.get("intent", "search"),
            conditions=conditions,
            entities=result_data.get("entities", []),
            confidence=result_data.get("confidence", 0.8),
            accumulated_conditions=conditions
        )

        logger.info(f"解析查询: {query} -> 条件数: {len(parsed.conditions)}")

        return parsed

    except json.JSONDecodeError as e:
        logger.error(f"JSON解析失败: {str(e)}, AI响应: {response}")
        raise HTTPException(status_code=500, detail="AI返回的JSON格式错误")
    except Exception as e:
        logger.error(f"解析查询失败: {str(e)}")
        raise HTTPException(status_code=500, detail=f"解析查询失败: {str(e)}")


@router.post("/search")
async def smart_search(request: ParseRequest):
    """
    一站式智能搜索：解析查询并返回搜索结果
    """
    query = request.query
    # 先解析查询
    parsed = await parse_search_query(request)

    # 调用后端服务执行搜索
    import httpx

    async with httpx.AsyncClient() as client:
        try:
            # 构建搜索请求
            search_params = {}
            for cond in parsed.conditions:
                if cond.operator == "=":
                    search_params[cond.field] = cond.value
                elif cond.operator == "contains":
                    search_params[f"{cond.field}__contains"] = cond.value
                elif cond.operator == "like":
                    search_params[f"{cond.field}__like"] = f"%{cond.value}%"
                elif cond.operator == ">=":
                    search_params[f"{cond.field}__gte"] = cond.value
                elif cond.operator == "<=":
                    search_params[f"{cond.field}__lte"] = cond.value

            # 调用后端患者搜索接口
            response = await client.get(
                "http://localhost:9106/management/patients/search",
                params=search_params,
                timeout=30.0
            )
            response.raise_for_status()

            result = response.json()

            return {
                "query": query,
                "parsed": parsed.dict(),
                "results": result.get("content", []),
                "total": result.get("totalElements", 0)
            }

        except httpx.RequestError as e:
            logger.error(f"调用后端搜索失败: {str(e)}")
            raise HTTPException(status_code=503, detail="后端服务不可用")


@router.post("/chat")
async def conversational_search(request: ParseRequest):
    """
    对话式智能搜索 - 返回更自然的对话式响应
    适合前端直接展示给用户
    """
    query = request.query.strip()

    # 空查询返回欢迎消息
    if not query:
        return {
            "message": intelligent_assistant.get_greeting(),
            "query": "",
            "conditions": [],
            "results": [],
            "total": 0,
            "suggestions": [
                "60岁以上高血压患者",
                "女性糖尿病患者",
                "住院的高风险患者",
                "A型血患者"
            ],
            "is_greeting": True
        }

    start_time = time.time()

    try:
        # 解析查询
        parsed = await parse_search_query(request)
        conditions = parsed.conditions

        # 没有提取到条件时的友好提示
        if not conditions:
            return {
                "message": intelligent_assistant.get_no_condition_response(),
                "query": query,
                "conditions": [],
                "results": [],
                "total": 0,
                "suggestions": _get_common_search_examples(),
                "confidence": parsed.confidence
            }

        # 执行搜索
        import httpx
        search_params = _build_search_params(conditions)

        async with httpx.AsyncClient() as client:
            try:
                # 调用后端患者搜索接口
                backend_url = os.getenv("BACKEND_URL", "http://localhost:9106")
                response = await client.get(
                    f"{backend_url}/management/patients/search",
                    params=search_params,
                    timeout=30.0
                )
                response.raise_for_status()
                result = response.json()
                patients = result.get("content", [])
                total = result.get("totalElements", 0)

                execution_time_ms = int((time.time() - start_time) * 1000)

                # 根据结果生成对话式响应
                if total == 0:
                    return {
                        "message": intelligent_assistant.get_no_result_response(
                            [c.dict() for c in conditions]
                        ),
                        "query": query,
                        "conditions": [c.dict() for c in conditions],
                        "results": [],
                        "total": 0,
                        "suggestions": [
                            "放宽一些搜索条件",
                            "查看全部患者",
                            "尝试其他关键词"
                        ],
                        "confidence": parsed.confidence,
                        "executionTime": execution_time_ms
                    }
                else:
                    return {
                        "message": intelligent_assistant.get_has_result_response(
                            total,
                            [c.dict() for c in conditions]
                        ),
                        "query": query,
                        "conditions": [c.dict() for c in conditions],
                        "results": patients[:10],  # 只返回前10条用于预览
                        "total": total,
                        "suggestions": intelligent_assistant._get_contextual_suggestions(
                            [c.dict() for c in conditions],
                            total
                        ),
                        "confidence": parsed.confidence,
                        "executionTime": execution_time_ms,
                        "summary": {
                            "patientCount": total,
                            "conditions": [c.dict() for c in conditions],
                            "executionTime": f"{execution_time_ms/1000:.2f}秒"
                        }
                    }

            except httpx.RequestError as e:
                logger.error(f"调用后端搜索失败: {str(e)}")
                # 即使后端调用失败，也返回已提取的条件
                return {
                    "message": f"{intelligent_assistant.get_confirmation_response([c.dict() for c in conditions])}\n\n"
                             f"⚠️ 后端服务暂时不可用，您可以使用以下条件进行手动搜索：\n"
                             f"{_format_conditions_for_display([c.dict() for c in conditions])}",
                    "query": query,
                    "conditions": [c.dict() for c in conditions],
                    "results": [],
                    "total": 0,
                    "suggestions": ["稍后重试", "联系管理员"],
                    "confidence": parsed.confidence,
                    "has_error": True
                }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"对话式搜索失败: {str(e)}")
        return {
            "message": intelligent_assistant.get_error_response(str(e)),
            "query": query,
            "conditions": [],
            "results": [],
            "total": 0,
            "suggestions": ["重试", "使用高级筛选"],
            "has_error": True
        }


def _build_search_params(conditions: List[SearchCondition]) -> Dict[str, Any]:
    """将搜索条件转换为后端API参数"""
    params = {}
    for cond in conditions:
        field = cond.field
        operator = cond.operator
        value = cond.value

        if operator == "=" or operator == "==":
            params[field] = value
        elif operator == "contains" or operator == "like":
            params[f"{field}__contains"] = value
        elif operator == ">=" or operator == ">":
            params[f"{field}__gte"] = value
        elif operator == "<=" or operator == "<":
            params[f"{field}__lte"] = value
        elif operator == "between":
            # 处理范围查询，如 "23-35"
            if "-" in str(value):
                parts = str(value).split("-")
                if len(parts) == 2:
                    params[f"{field}__gte"] = parts[0]
                    params[f"{field}__lte"] = parts[1]
            else:
                params[field] = value
        else:
            params[field] = value

    return params


def _format_conditions_for_display(conditions: List[Dict]) -> str:
    """格式化条件用于显示"""
    lines = []
    for cond in conditions:
        display = cond.get("displayText") or get_display_text(
            cond["field"], cond["operator"], cond["value"]
        )
        lines.append(f"• {display}")
    return "\n".join(lines)


def _get_common_search_examples() -> List[str]:
    """获取常用搜索示例"""
    return [
        "60岁以上高血压患者",
        "女性糖尿病患者",
        "住院的高风险患者",
        "A型血患者",
        "本市患者"
    ]
