// 预警API测试脚本
// 用于Postman Tests标签页

// =============================================================================
// 通用工具函数
// =============================================================================

const _ = require('lodash');

// 环境变量
const baseUrl = pm.environment.get('baseUrl');
const token = pm.environment.get('token');

// =============================================================================
// 登录接口测试
// =============================================================================

if (pm.info.requestName === '用户登录') {
    pm.test('登录状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('响应时间小于500ms', () => {
        pm.expect(pm.response.responseTime).to.be.below(500);
    });

    pm.test('返回token', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.have.property('token');

        // 保存token到环境变量
        if (jsonData.data.token) {
            pm.environment.set('token', jsonData.data.token);
        }
    });

    pm.test('返回用户信息', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData.data).to.have.property('userId');
        pm.expect(jsonData.data).to.have.property('username');
    });
}

// =============================================================================
// 预警列表接口测试
// =============================================================================

if (pm.info.requestName === '获取预警列表') {
    pm.test('列表状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回数组格式数据', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.be.an('array');
    });

    pm.test('分页参数正确', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('page');
        pm.expect(jsonData).to.have.property('size');
        pm.expect(jsonData).to.have.property('total');
    });

    pm.test('每页数据量不超过size', () => {
        const jsonData = pm.response.json();
        const size = pm.request.url.query.get('size') || 20;
        pm.expect(jsonData.data.length).to.be.at.most(parseInt(size));
    });

    pm.test('预警包含必要字段', () => {
        const jsonData = pm.response.json();
        if (jsonData.data.length > 0) {
            const alert = jsonData.data[0];
            pm.expect(alert).to.have.property('alertId');
            pm.expect(alert).to.have.property('level');
            pm.expect(alert).to.have.property('status');
            pm.expect(alert).to.have.property('patientName');
        }
    });
}

// =============================================================================
// 预警详情接口测试
// =============================================================================

if (pm.info.requestName === '获取预警详情') {
    pm.test('详情状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回预警详情对象', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.be.an('object');
    });

    pm.test('详情包含患者信息', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData.data).to.have.property('patient');
        pm.expect(jsonData.data.patient).to.have.property('name');
        pm.expect(jsonData.data.patient).to.have.property('age');
    });

    pm.test('详情包含健康数据', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData.data).to.have.property('healthData');
    });

    pm.test('详情包含处理历史', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData.data).to.have.property('handleHistory');
    });
}

// =============================================================================
// 处理预警接口测试
// =============================================================================

if (pm.info.requestName === '处理预警') {
    pm.test('处理状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回处理成功', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('success', true);
    });

    pm.test('返回更新后的预警状态', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData.data).to.have.property('status', 'RESOLVED');
    });
}

// =============================================================================
// 忽略预警接口测试
// =============================================================================

if (pm.info.requestName === '忽略预警') {
    pm.test('忽略状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回忽略成功', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('success', true);
    });
}

// =============================================================================
// 患者列表接口测试
// =============================================================================

if (pm.info.requestName === '获取患者列表') {
    pm.test('患者列表状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回患者数组', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.be.an('array');
    });

    pm.test('患者包含基本信息', () => {
        const jsonData = pm.response.json();
        if (jsonData.data.length > 0) {
            const patient = jsonData.data[0];
            pm.expect(patient).to.have.property('patientId');
            pm.expect(patient).to.have.property('name');
            pm.expect(patient).to.have.property('age');
        }
    });
}

// =============================================================================
// 患者详情接口测试
// =============================================================================

if (pm.info.requestName === '获取患者详情') {
    pm.test('患者详情状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回完整患者信息', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.have.property('patientId');
        pm.expect(jsonData.data).to.have.property('basicInfo');
        pm.expect(jsonData.data).to.have.property('healthSummary');
    });
}

// =============================================================================
// 患者健康数据接口测试
// =============================================================================

if (pm.info.requestName === '获取患者健康数据') {
    pm.test('健康数据状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回健康数据数组', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.be.an('array');
    });

    pm.test('健康数据包含测量指标', () => {
        const jsonData = pm.response.json();
        if (jsonData.data.length > 0) {
            const data = jsonData.data[0];
            pm.expect(data).to.have.property('systolicBp');
            pm.expect(data).to.have.property('diastolicBp');
            pm.expect(data).to.have.property('glucose');
            pm.expect(data).to.have.property('heartRate');
        }
    });

    pm.test('健康数据按时间排序', () => {
        const jsonData = pm.response.json();
        if (jsonData.data.length > 1) {
            pm.expect(jsonData.data[0].measureTime).to.be.at.least(jsonData.data[1].measureTime);
        }
    });
}

// =============================================================================
// 统计数据接口测试
// =============================================================================

if (pm.info.requestName === '获取统计数据') {
    pm.test('统计数据状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回统计对象', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.be.an('object');
    });

    pm.test('统计包含必要指标', () => {
        const jsonData = pm.response.json();
        const stats = jsonData.data;
        pm.expect(stats).to.have.property('totalPatients');
        pm.expect(stats).to.have.property('activeAlerts');
        pm.expect(stats).to.have.property('resolvedToday');
    });
}

// =============================================================================
// 风险分析接口测试
// =============================================================================

if (pm.info.requestName === '获取风险分析') {
    pm.test('风险分析状态码为200', () => {
        pm.response.to.have.status(200);
    });

    pm.test('返回风险分析数据', () => {
        const jsonData = pm.response.json();
        pm.expect(jsonData).to.have.property('data');
        pm.expect(jsonData.data).to.have.property('highRiskCount');
        pm.expect(jsonData.data).to.have.property('mediumRiskCount');
        pm.expect(jsonData.data).to.have.property('lowRiskCount');
    });
}

// =============================================================================
// 性能测试专用
// =============================================================================

// 记录响应时间到环境变量（用于性能测试分析）
pm.environment.set('responseTime', pm.response.responseTime.toString());

// P95响应时间检查（当运行多次后）
const responseTimes = pm.environment.get('responseTimes') || [];
responseTimes.push(pm.response.responseTime);
pm.environment.set('responseTimes', responseTimes);

if (responseTimes.length >= 20) {
    const sorted = responseTimes.sort((a, b) => a - b);
    const p95Index = Math.floor(sorted.length * 0.95);
    const p95 = sorted[p95Index];

    pm.test(`P95响应时间应小于500ms (当前: ${p95}ms)`, () => {
        pm.expect(p95).to.be.below(500);
    });
}

console.log('响应时间:', pm.response.responseTime + 'ms');
