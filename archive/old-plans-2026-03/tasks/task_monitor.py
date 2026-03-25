#!/usr/bin/env python3
"""
任务管理系统 - 定时检测脚本
每小时检测任务状态，更新进度，发送提醒
"""

import json
import os
import sys
from datetime import datetime, timedelta
from pathlib import Path
import logging

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler('task_monitor.log'),
        logging.StreamHandler()
    ]
)
logger = logging.getLogger(__name__)

class TaskMonitor:
    def __init__(self, tasks_dir='./tasks'):
        self.tasks_dir = Path(tasks_dir)
        self.tasks_dir.mkdir(exist_ok=True)
        self.status_file = self.tasks_dir / 'monitor_status.json'
        self.load_status()
    
    def load_status(self):
        """加载监控状态"""
        if self.status_file.exists():
            with open(self.status_file, 'r', encoding='utf-8') as f:
                self.status = json.load(f)
        else:
            self.status = {
                'lastCheckTime': None,
                'checkCount': 0,
                'alerts': []
            }
    
    def save_status(self):
        """保存监控状态"""
        with open(self.status_file, 'w', encoding='utf-8') as f:
            json.dump(self.status, f, indent=2, ensure_ascii=False)
    
    def load_tasks(self, task_file):
        """加载任务文件"""
        task_path = self.tasks_dir / task_file
        if task_path.exists():
            with open(task_path, 'r', encoding='utf-8') as f:
                return json.load(f)
        return None
    
    def save_tasks(self, task_file, tasks_data):
        """保存任务文件"""
        task_path = self.tasks_dir / task_file
        with open(task_path, 'w', encoding='utf-8') as f:
            json.dump(tasks_data, f, indent=2, ensure_ascii=False)
    
    def check_task_status(self, task):
        """检查单个任务状态"""
        task_id = task['id']
        task_name = task['name']
        due_date = datetime.fromisoformat(task['dueDate'])
        now = datetime.now()
        
        alerts = []
        
        # 检查是否逾期
        if task['status'] != 'completed' and now > due_date:
            overdue_days = (now - due_date).days
            alerts.append({
                'type': 'overdue',
                'taskId': task_id,
                'taskName': task_name,
                'message': f'任务逾期 {overdue_days} 天',
                'severity': 'high',
                'timestamp': now.isoformat()
            })
        
        # 检查即将到期 (24小时内)
        if task['status'] == 'pending' and 0 < (due_date - now).total_seconds() < 86400:
            hours_left = (due_date - now).total_seconds() / 3600
            alerts.append({
                'type': 'due_soon',
                'taskId': task_id,
                'taskName': task_name,
                'message': f'任务将在 {hours_left:.1f} 小时后到期',
                'severity': 'medium',
                'timestamp': now.isoformat()
            })
        
        # 检查进度滞后
        if task['status'] == 'in_progress':
            start_date = datetime.fromisoformat(task['startDate'])
            total_days = (due_date - start_date).days
            elapsed_days = (now - start_date).days
            expected_progress = min(100, (elapsed_days / total_days) * 100) if total_days > 0 else 0
            
            if task['progress'] < expected_progress - 10:  # 进度滞后超过10%
                alerts.append({
                    'type': 'progress_lag',
                    'taskId': task_id,
                    'taskName': task_name,
                    'message': f'进度滞后: 实际 {task["progress"]}% vs 预期 {expected_progress:.1f}%',
                    'severity': 'medium',
                    'timestamp': now.isoformat()
                })
        
        # 检查是否有阻塞
        if task.get('blockers'):
            for blocker in task['blockers']:
                alerts.append({
                    'type': 'blocked',
                    'taskId': task_id,
                    'taskName': task_name,
                    'message': f'任务被阻塞: {blocker}',
                    'severity': 'high',
                    'timestamp': now.isoformat()
                })
        
        return alerts
    
    def check_all_tasks(self):
        """检查所有任务"""
        logger.info("开始检查任务状态...")
        
        all_alerts = []
        task_files = list(self.tasks_dir.glob('tasks-*.json'))
        
        for task_file in task_files:
            logger.info(f"检查文件: {task_file.name}")
            tasks_data = self.load_tasks(task_file.name)
            
            if not tasks_data:
                continue
            
            for task in tasks_data.get('tasks', []):
                alerts = self.check_task_status(task)
                all_alerts.extend(alerts)
            
            # 更新统计信息
            self.update_statistics(tasks_data)
            self.save_tasks(task_file.name, tasks_data)
        
        # 保存告警
        if all_alerts:
            self.status['alerts'].extend(all_alerts)
            self.send_alerts(all_alerts)
        
        # 更新检查时间
        self.status['lastCheckTime'] = datetime.now().isoformat()
        self.status['checkCount'] += 1
        self.save_status()
        
        logger.info(f"检查完成，发现 {len(all_alerts)} 个告警")
        return all_alerts
    
    def update_statistics(self, tasks_data):
        """更新统计信息"""
        tasks = tasks_data.get('tasks', [])
        
        stats = {
            'total': len(tasks),
            'pending': sum(1 for t in tasks if t['status'] == 'pending'),
            'inProgress': sum(1 for t in tasks if t['status'] == 'in_progress'),
            'completed': sum(1 for t in tasks if t['status'] == 'completed'),
            'blocked': sum(1 for t in tasks if t.get('blockers')),
            'totalEstimatedHours': sum(t.get('estimatedHours', 0) for t in tasks),
            'totalActualHours': sum(t.get('actualHours', 0) for t in tasks),
            'overallProgress': sum(t.get('progress', 0) for t in tasks) / len(tasks) if tasks else 0
        }
        
        tasks_data['statistics'] = stats
    
    def send_alerts(self, alerts):
        """发送告警通知"""
        # 这里可以集成各种通知渠道
        # - 企业微信
        # - 钉钉
        # - 邮件
        # - 短信
        
        for alert in alerts:
            if alert['severity'] == 'high':
                logger.warning(f"高优先级告警: {alert['message']}")
                # self.send_wechat_alert(alert)
                # self.send_email_alert(alert)
            elif alert['severity'] == 'medium':
                logger.info(f"中优先级告警: {alert['message']}")
    
    def generate_report(self):
        """生成任务报告"""
        logger.info("生成任务报告...")
        
        report = {
            'generatedAt': datetime.now().isoformat(),
            'summary': {
                'totalTasks': 0,
                'completedTasks': 0,
                'inProgressTasks': 0,
                'pendingTasks': 0,
                'overdueTasks': 0,
                'blockedTasks': 0
            },
            'phases': {},
            'alerts': self.status.get('alerts', [])[-10:]  # 最近10条告警
        }
        
        task_files = list(self.tasks_dir.glob('tasks-*.json'))
        
        for task_file in task_files:
            tasks_data = self.load_tasks(task_file.name)
            if not tasks_data:
                continue
            
            tasks = tasks_data.get('tasks', [])
            stats = tasks_data.get('statistics', {})
            
            # 更新总体统计
            report['summary']['totalTasks'] += stats.get('total', 0)
            report['summary']['completedTasks'] += stats.get('completed', 0)
            report['summary']['inProgressTasks'] += stats.get('inProgress', 0)
            report['summary']['pendingTasks'] += stats.get('pending', 0)
            
            # 按阶段分组
            phase = tasks_data.get('phase', 'unknown')
            if phase not in report['phases']:
                report['phases'][phase] = {
                    'tasks': [],
                    'statistics': {}
                }
            
            report['phases'][phase]['tasks'] = [
                {
                    'id': t['id'],
                    'name': t['name'],
                    'status': t['status'],
                    'progress': t.get('progress', 0),
                    'assignee': t.get('assignee'),
                    'dueDate': t['dueDate']
                }
                for t in tasks
            ]
            report['phases'][phase]['statistics'] = stats
        
        # 保存报告
        report_file = self.tasks_dir / f'report_{datetime.now().strftime("%Y%m%d_%H%M%S")}.json'
        with open(report_file, 'w', encoding='utf-8') as f:
            json.dump(report, f, indent=2, ensure_ascii=False)
        
        logger.info(f"报告已生成: {report_file}")
        return report

def main():
    """主函数"""
    monitor = TaskMonitor()
    
    # 检查任务
    alerts = monitor.check_all_tasks()
    
    # 生成报告
    report = monitor.generate_report()
    
    # 打印摘要
    print("\n" + "="*60)
    print("任务监控摘要")
    print("="*60)
    print(f"检查时间: {monitor.status['lastCheckTime']}")
    print(f"检查次数: {monitor.status['checkCount']}")
    print(f"\n任务统计:")
    print(f"  总任务数: {report['summary']['totalTasks']}")
    print(f"  已完成: {report['summary']['completedTasks']}")
    print(f"  进行中: {report['summary']['inProgressTasks']}")
    print(f"  待处理: {report['summary']['pendingTasks']}")
    print(f"\n告警数量: {len(alerts)}")
    if alerts:
        print("\n最近告警:")
        for alert in alerts[:5]:
            print(f"  [{alert['severity'].upper()}] {alert['taskName']}: {alert['message']}")
    print("="*60)

if __name__ == '__main__':
    main()
