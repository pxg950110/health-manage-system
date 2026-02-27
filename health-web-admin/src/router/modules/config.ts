{
  "path": "/config",
  "name": "Config",
  "meta": {
    "title": "配置管理",
    "icon": "setting"
  },
  "children": [
    {
      "path": "/config/table-models",
      "name": "TableModels",
      "component": "@/views/config/TableModel/index.vue",
      "meta": {
        "title": "表模型管理",
        "icon": "table"
      }
    },
    {
      "path": "/config/ai-models",
      "name": "AiModels",
      "component": "@/views/config/AiModel/index.vue",
      "meta": {
        "title": "AI模型管理",
        "icon": "robot"
      }
    }
  ]
}
