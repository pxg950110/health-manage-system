#!/bin/bash
# API快速测试脚本

GATEWAY_URL="http://localhost:9100"
AUTH_URL="http://localhost:8081"

echo "================================"
echo "API快速测试"
echo "================================"
echo ""

# 测试1: 直接调用认证服务登录
echo "1. 测试直接调用认证服务登录..."
RESPONSE=$(curl -s -X POST "$AUTH_URL/auth/login" -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}')
echo "响应: $RESPONSE" | head -c 200
if echo "$RESPONSE" | grep -q "accessToken"; then
    echo " ✅ 通过"
else
    echo " ❌ 失败"
fi
echo ""

# 测试2: 通过网关调用登录
echo "2. 测试通过网关调用登录..."
RESPONSE=$(curl -s -X POST "$GATEWAY_URL/api/auth/login" -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}')
echo "响应: $RESPONSE" | head -c 200
if echo "$RESPONSE" | grep -q "accessToken"; then
    echo " ✅ 通过"
else
    echo " ❌ 失败"
fi
echo ""

# 测试3: 登出
echo "3. 测试登出..."
TOKEN=$(curl -s -X POST "$AUTH_URL/auth/login" -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}' | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
RESPONSE=$(curl -s -X POST "$AUTH_URL/auth/logout" -H "Authorization: Bearer $TOKEN")
echo "响应: $RESPONSE" | head -c 100
if echo "$RESPONSE" | grep -q "200\|成功"; then
    echo " ✅ 通过"
else
    echo " ❌ 失败"
fi
echo ""

# 测试4: 用户不存在
echo "4. 测试用户不存在..."
RESPONSE=$(curl -s -X POST "$AUTH_URL/auth/login" -H "Content-Type: application/json" -d '{"username":"nonexistent","password":"test123"}')
echo "响应: $RESPONSE" | head -c 150
if echo "$RESPONSE" | grep -q "error\|错误\|失败"; then
    echo " ✅ 通过"
else
    echo " ❌ 失败"
fi
echo ""

# 测试5: 密码错误
echo "5. 测试密码错误..."
RESPONSE=$(curl -s -X POST "$AUTH_URL/auth/login" -H "Content-Type: application/json" -d '{"username":"admin","password":"wrongpass"}')
echo "响应: $RESPONSE" | head -c 150
if echo "$RESPONSE" | grep -q "error\|错误\|失败"; then
    echo " ✅ 通过"
else
    echo " ❌ 失败"
fi
echo ""

echo "================================"
echo "测试完成"
echo "================================"
