# 就诊记录（Visit）API测试脚本
# 使用curl命令测试各个API端点

BASE_URL="http://localhost:8081"

echo "=================================="
echo "就诊记录API测试"
echo "=================================="

# 1. 生成就诊号
echo -e "\n1. 生成就诊号"
curl -X GET "$BASE_URL/management/visits/generate-no" \
  -H "Content-Type: application/json" | jq

# 2. 创建就诊记录（假设患者ID为1）
echo -e "\n2. 创建就诊记录"
curl -X POST "$BASE_URL/management/visits" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    "departmentId": 1,
    "departmentName": "内科",
    "doctorId": 1,
    "doctorName": "张医生",
    "nurseId": 1,
    "nurseName": "李护士",
    "status": "active",
    "riskLevel": "low",
    "chiefComplaint": "头痛，恶心三天",
    "diagnosis": "偏头痛",
    "notes": "患者无明显诱因出现头痛"
  }' | jq

# 3. 创建第二个就诊记录（住院）
echo -e "\n3. 创建第二个就诊记录（住院）"
curl -X POST "$BASE_URL/management/visits" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "inpatient",
    "visitDate": "2026-03-15",
    "departmentId": 2,
    "departmentName": "外科",
    "doctorId": 2,
    "doctorName": "王医生",
    "nurseId": 2,
    "nurseName": "赵护士",
    "status": "hospitalized",
    "riskLevel": "medium",
    "chiefComplaint": "腹痛、发热两天",
    "diagnosis": "急性阑尾炎",
    "notes": "拟行阑尾切除术"
  }' | jq

# 4. 获取患者就诊列表
echo -e "\n4. 获取患者就诊列表"
curl -X GET "$BASE_URL/management/visits/patient/1" \
  -H "Content-Type: application/json" | jq

# 5. 获取当前就诊
echo -e "\n5. 获取当前就诊"
curl -X GET "$BASE_URL/management/visits/patient/1/current" \
  -H "Content-Type: application/json" | jq

# 6. 更新就诊状态
echo -e "\n6. 更新就诊状态（出院）"
curl -X PATCH "$BASE_URL/management/visits/2/status?status=discharged" \
  -H "Content-Type: application/json" | jq

# 7. 更新就诊记录
echo -e "\n7. 更新就诊记录"
curl -X PUT "$BASE_URL/management/visits/1" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    "diagnosis": "偏头痛（偏头痛性眩晕）",
    "notes": "患者症状加重，建议进一步检查"
  }' | jq

# 8. 根据ID获取就诊记录
echo -e "\n8. 根据ID获取就诊记录"
curl -X GET "$BASE_URL/management/visits/1" \
  -H "Content-Type: application/json" | jq

# 9. 删除就诊记录
echo -e "\n9. 删除就诊记录"
curl -X DELETE "$BASE_URL/management/visits/2" \
  -H "Content-Type: application/json" | jq

echo -e "\n=================================="
echo "测试完成"
echo "=================================="
