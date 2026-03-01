const fs = require('fs');
const path = require('path');

// 读取所有任务JSON文件
const tasksDir = 'E:\\appData\\health-manager-system\\tasks';
const files = fs.readdirSync(tasksDir).filter(f => f.endsWith('.json'));

console.log('================================================');
console.log('  健康管理系统 - 任务执行进度报告');
console.log('================================================\n');

let totalStats = {
  totalTasks: 0,
  pending: 0,
  inProgress: 0,
  completed: 0,
  blocked: 0,
  totalMinutes: 0,
  completedMinutes: 0
};

const roleStats = {};

files.forEach(file => {
  const filePath = path.join(tasksDir, file);
  const content = JSON.parse(fs.readFileSync(filePath, 'utf-8'));
  
  const taskId = content.taskId || 'UNKNOWN';
  const taskName = content.taskName || file;
  const role = content.role || 'Unknown';
  const totalTasks = content.totalTasks || content.tasks?.length || 0;
  
  if (!roleStats[role]) {
    roleStats[role] = {
      totalTasks: 0,
      pending: 0,
      inProgress: 0,
      completed: 0,
      blocked: 0,
      totalMinutes: 0,
      completedMinutes: 0,
      files: []
    };
  }
  
  roleStats[role].files.push(file);
  roleStats[role].totalTasks += totalTasks;
  totalStats.totalTasks += totalTasks;
  
  // 统计任务状态
  if (content.tasks) {
    content.tasks.forEach(task => {
      const status = task.status || 'pending';
      const minutes = task.estimatedMinutes || 0;
      
      roleStats[role].totalMinutes += minutes;
      totalStats.totalMinutes += minutes;
      
      switch (status) {
        case 'pending':
          roleStats[role].pending++;
          totalStats.pending++;
          break;
        case 'in-progress':
          roleStats[role].inProgress++;
          totalStats.inProgress++;
          break;
        case 'completed':
          roleStats[role].completed++;
          totalStats.completed++;
          roleStats[role].completedMinutes += minutes;
          totalStats.completedMinutes += minutes;
          break;
        case 'blocked':
          roleStats[role].blocked++;
          totalStats.blocked++;
          break;
      }
    });
  }
});

// 输出总体统计
console.log('📊 总体进度\n');
console.log(`总任务数: ${totalStats.totalTasks}`);
console.log(`总工时: ${(totalStats.totalMinutes / 60).toFixed(1)} 小时`);
console.log(`已完成: ${totalStats.completed} (${((totalStats.completed / totalStats.totalTasks) * 100).toFixed(1)}%)`);
console.log(`进行中: ${totalStats.inProgress}`);
console.log(`待开始: ${totalStats.pending}`);
console.log(`已阻塞: ${totalStats.blocked}`);
console.log(`已完成工时: ${(totalStats.completedMinutes / 60).toFixed(1)} 小时`);
console.log(`进度: ${((totalStats.completedMinutes / totalStats.totalMinutes) * 100).toFixed(1)}%`);

// 进度条
const progress = (totalStats.completedMinutes / totalStats.totalMinutes) * 100;
const barLength = 50;
const filledLength = Math.round((progress / 100) * barLength);
const bar = '█'.repeat(filledLength) + '░'.repeat(barLength - filledLength);
console.log(`\n[${bar}] ${progress.toFixed(1)}%\n`);

// 输出各角色统计
console.log('================================================\n');
console.log('📋 各角色任务统计\n');

Object.entries(roleStats).forEach(([role, stats]) => {
  const roleProgress = stats.totalMinutes > 0 
    ? ((stats.completedMinutes / stats.totalMinutes) * 100).toFixed(1)
    : 0;
  
  console.log(`\n【${role}】`);
  console.log(`  文件: ${stats.files.join(', ')}`);
  console.log(`  总任务: ${stats.totalTasks}个`);
  console.log(`  总工时: ${(stats.totalMinutes / 60).toFixed(1)}小时`);
  console.log(`  已完成: ${stats.completed}个 (${roleProgress}%)`);
  console.log(`  进行中: ${stats.inProgress}个`);
  console.log(`  待开始: ${stats.pending}个`);
  console.log(`  已阻塞: ${stats.blocked}个`);
  
  // 小进度条
  const barLen = 30;
  const filled = Math.round((parseFloat(roleProgress) / 100) * barLen);
  const roleBar = '█'.repeat(filled) + '░'.repeat(barLen - filled);
  console.log(`  进度: [${roleBar}] ${roleProgress}%`);
});

console.log('\n================================================\n');

// 输出建议
console.log('💡 建议\n');

if (totalStats.blocked > 0) {
  console.log(`⚠️  有 ${totalStats.blocked} 个任务被阻塞，需要优先处理`);
}

if (totalStats.inProgress > 0) {
  console.log(`🔄 有 ${totalStats.inProgress} 个任务进行中，请持续跟踪`);
}

if (totalStats.pending > 0) {
  console.log(`📋 有 ${totalStats.pending} 个任务待开始，建议制定详细计划`);
}

const completionRate = (totalStats.completed / totalStats.totalTasks) * 100;
if (completionRate < 30) {
  console.log(`📊 完成率 ${completionRate.toFixed(1)}%，建议加快推进进度`);
} else if (completionRate < 70) {
  console.log(`📊 完成率 ${completionRate.toFixed(1)}%，进度正常`);
} else {
  console.log(`✅ 完成率 ${completionRate.toFixed(1)}%，即将完成！`);
}

console.log('\n================================================');
console.log(`  报告生成时间: ${new Date().toLocaleString('zh-CN')}`);
console.log('================================================\n');
