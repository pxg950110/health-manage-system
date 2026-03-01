/**
 * Health Manager System - Postman 测试脚本
 * 用于自动化测试API接口
 */

// 基础URL配置
const baseUrl = pm.environment.get("baseUrl") || "http://localhost:8080";

// 通用测试函数
const tests = {
  // 验证响应状态码为200
  assertStatusCode200: function() {
    pm.test("Status code is 200", function() {
      pm.response.to.have.status(200);
    });
  },

  // 验证响应状态码为201
  assertStatusCode201: function() {
    pm.test("Status code is 201", function() {
      pm.response.to.have.status(201);
    });
  },

  // 验证响应状态码为204
  assertStatusCode204: function() {
    pm.test("Status code is 204", function() {
      pm.response.to.have.status(204);
    });
  },

  // 验证响应时间小于500ms
  assertResponseTime: function(maxTime = 500) {
    pm.test(`Response time is less than ${maxTime}ms`, function() {
      pm.expect(pm.response.responseTime).to.be.below(maxTime);
    });
  },

  // 验证响应格式为JSON
  assertJSONFormat: function() {
    pm.test("Response is JSON", function() {
      pm.expect(pm.response.headers.get("Content-Type")).to.include("application/json");
    });
  },

  // 验证响应中有data字段
  assertHasData: function() {
    pm.test("Response has data field", function() {
      const jsonData = pm.response.json();
      pm.expect(jsonData).to.have.property("data");
    });
  },

  // 验证响应中有code字段且值为200
  assertSuccessCode: function() {
    pm.test("Response code is 200", function() {
      const jsonData = pm.response.json();
      pm.expect(jsonData).to.have.property("code");
      pm.expect(jsonData.code).to.eql(200);
    });
  },

  // 验证分页响应结构
  assertPaginationStructure: function() {
    pm.test("Pagination structure is valid", function() {
      const jsonData = pm.response.json();
      pm.expect(jsonData.data).to.have.property("records");
      pm.expect(jsonData.data).to.have.property("total");
      pm.expect(jsonData.data).to.have.property("size");
      pm.expect(jsonData.data).to.have.property("current");
    });
  },

  // 保存token到环境变量
  saveToken: function() {
    pm.test("Save token to environment", function() {
      const jsonData = pm.response.json();
      pm.expect(jsonData.data).to.have.property("token");
      pm.environment.set("token", jsonData.data.token);
    });
  },

  // 验证认证头存在
  assertAuthHeader: function() {
    pm.test("Authorization header exists", function() {
      pm.expect(pm.request.headers).to.include({
        key: "Authorization",
        value: "Bearer " + pm.environment.get("token")
      });
    });
  }
};

// 预警服务特定测试
const alertTests = {
  // 验证预警列表响应结构
  assertAlertListStructure: function() {
    pm.test("Alert list structure is valid", function() {
      const jsonData = pm.response.json();
      if (jsonData.data && jsonData.data.records) {
        pm.expect(jsonData.data.records).to.be.an("array");
        if (jsonData.data.records.length > 0) {
          const alert = jsonData.data.records[0];
          pm.expect(alert).to.have.property("id");
          pm.expect(alert).to.have.property("patientId");
          pm.expect(alert).to.have.property("alertType");
          pm.expect(alert).to.have.property("severity");
          pm.expect(alert).to.have.property("status");
        }
      }
    });
  },

  // 验证预警详情响应结构
  assertAlertDetailStructure: function() {
    pm.test("Alert detail structure is valid", function() {
      const jsonData = pm.response.json();
      const alert = jsonData.data;
      pm.expect(alert).to.have.property("id");
      pm.expect(alert).to.have.property("patientId");
      pm.expect(alert).to.have.property("alertType");
      pm.expect(alert).to.have.property("severity");
      pm.expect(alert).to.have.property("title");
      pm.expect(alert).to.have.property("description");
    });
  },

  // 验证预警统计响应结构
  assertStatisticsStructure: function() {
    pm.test("Statistics structure is valid", function() {
      const jsonData = pm.response.json();
      const stats = jsonData.data;
      pm.expect(stats).to.have.property("total");
      pm.expect(stats).to.have.property("byStatus");
      pm.expect(stats).to.have.property("bySeverity");
      pm.expect(stats).to.have.property("byType");
    });
  }
};

// 激励系统特定测试
const gamificationTests = {
  // 验证用户积分响应结构
  assertUserPointsStructure: function() {
    pm.test("User points structure is valid", function() {
      const jsonData = pm.response.json();
      const points = jsonData.data;
      pm.expect(points).to.have.property("userId");
      pm.expect(points).to.have.property("totalPoints");
      pm.expect(points).to.have.property("availablePoints");
      pm.expect(points).to.have.property("level");
    });
  },

  // 验证勋章列表响应结构
  assertBadgesStructure: function() {
    pm.test("Badges structure is valid", function() {
      const jsonData = pm.response.json();
      const badges = jsonData.data;
      pm.expect(badges).to.be.an("array");
      if (badges.length > 0) {
        pm.expect(badges[0]).to.have.property("id");
        pm.expect(badges[0]).to.have.property("name");
        pm.expect(badges[0]).to.have.property("description");
        pm.expect(badges[0]).to.have.property("earned");
      }
    });
  }
};

// 根据请求URL执行相应测试
const url = pm.request.url.toString();

if (url.includes("/auth/login")) {
  tests.assertStatusCode200();
  tests.assertJSONFormat();
  tests.assertSuccessCode();
  tests.saveToken();
} else if (url.includes("/alerts") && !url.includes("/rules") && !url.includes("/handlings")) {
  tests.assertStatusCode200();
  tests.assertJSONFormat();
  if (pm.request.method === "GET") {
    alertTests.assertAlertListStructure();
  }
} else if (url.includes("/gamification")) {
  tests.assertStatusCode200();
  tests.assertJSONFormat();
  if (url.includes("/points")) {
    gamificationTests.assertUserPointsStructure();
  } else if (url.includes("/badges")) {
    gamificationTests.assertBadgesStructure();
  }
} else {
  tests.assertStatusCode200();
  tests.assertResponseTime();
  tests.assertJSONFormat();
}

// 通用测试：所有请求都执行
tests.assertResponseTime(1000);
