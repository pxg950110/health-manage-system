#!/usr/bin/env node

const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

// 配置
const PROJECT_DIR = 'E:\\appData\\health-manager-system';
const LOG_FILE = path.join(PROJECT_DIR, 'logs', 'git-auto-push.log');
const FEISHU_WEBHOOK = process.env.FEISHU_WEBHOOK || ''; // 可选：飞书webhook

// 确保日志目录存在
const logDir = path.dirname(LOG_FILE);
if (!fs.existsSync(logDir)) {
    fs.mkdirSync(logDir, { recursive: true });
}

// 日志函数
function log(message) {
    const timestamp = new Date().toLocaleString('zh-CN');
    const logMessage = `[${timestamp}] ${message}\n`;
    
    console.log(logMessage.trim());
    fs.appendFileSync(LOG_FILE, logMessage);
}

// 执行Git命令
function execGit(command) {
    try {
        const result = execSync(command, {
            cwd: PROJECT_DIR,
            encoding: 'utf-8',
            stdio: ['pipe', 'pipe', 'pipe']
        });
        return { success: true, output: result.trim() };
    } catch (error) {
        return { success: false, output: error.message };
    }
}

// 发送飞书通知
async function sendFeishuNotification(message) {
    if (!FEISHU_WEBHOOK) {
        log('⚠️  飞书Webhook未配置，跳过通知');
        return;
    }
    
    try {
        const https = require('https');
        const data = JSON.stringify({
            msg_type: 'text',
            content: {
                text: message
            }
        });
        
        const url = new URL(FEISHU_WEBHOOK);
        const options = {
            hostname: url.hostname,
            port: 443,
            path: url.pathname,
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Content-Length': data.length
            }
        };
        
        return new Promise((resolve, reject) => {
            const req = https.request(options, (res) => {
                let body = '';
                res.on('data', (chunk) => body += chunk);
                res.on('end', () => resolve(body));
            });
            
            req.on('error', reject);
            req.write(data);
            req.end();
        });
    } catch (error) {
        log(`❌ 飞书通知发送失败: ${error.message}`);
    }
}

// 主函数
async function main() {
    log('================================================');
    log('  开始自动检查和推送代码');
    log('================================================');
    
    // 检查是否有未提交的更改
    log('📋 检查工作目录状态...');
    const statusResult = execGit('git status --porcelain');
    
    if (!statusResult.success) {
        log(`❌ 检查状态失败: ${statusResult.output}`);
        await sendFeishuNotification(`❌ Git自动推送失败\n项目: health-manager-system\n错误: ${statusResult.output}`);
        return;
    }
    
    const hasChanges = statusResult.output.length > 0;
    
    if (!hasChanges) {
        log('✅ 没有未提交的更改');
        
        // 检查是否需要推送
        const aheadResult = execGit('git rev-list --count @{upstream}..HEAD');
        if (aheadResult.success && parseInt(aheadResult.output) > 0) {
            log(`📤 有 ${aheadResult.output} 个提交需要推送`);
            
            const pushResult = execGit('git push');
            if (pushResult.success) {
                log('✅ 推送成功');
                await sendFeishuNotification(`✅ Git自动推送成功\n项目: health-manager-system\n提交数: ${aheadResult.output}`);
            } else {
                log(`❌ 推送失败: ${pushResult.output}`);
                await sendFeishuNotification(`❌ Git推送失败\n项目: health-manager-system\n错误: ${pushResult.output}`);
            }
        } else {
            log('✅ 本地与远程同步，无需推送');
        }
        
        log('================================================\n');
        return;
    }
    
    // 有未提交的更改
    const changedFiles = statusResult.output.split('\n').filter(line => line.trim());
    log(`📝 发现 ${changedFiles.length} 个文件变更`);
    
    // 添加所有更改
    log('➕ 添加所有更改到暂存区...');
    const addResult = execGit('git add -A');
    if (!addResult.success) {
        log(`❌ 添加更改失败: ${addResult.output}`);
        await sendFeishuNotification(`❌ Git添加更改失败\n项目: health-manager-system\n错误: ${addResult.output}`);
        return;
    }
    log('✅ 添加成功');
    
    // 生成提交信息
    const timestamp = new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
    const commitMessage = `chore: 自动提交 - ${timestamp}`;
    
    // 提交更改
    log('💾 提交更改...');
    const commitResult = execGit(`git commit -m "${commitMessage}"`);
    if (!commitResult.success) {
        log(`❌ 提交失败: ${commitResult.output}`);
        await sendFeishuNotification(`❌ Git提交失败\n项目: health-manager-system\n错误: ${commitResult.output}`);
        return;
    }
    log('✅ 提交成功');
    
    // 推送到远程
    log('📤 推送到远程仓库...');
    const pushResult = execGit('git push');
    if (!pushResult.success) {
        log(`❌ 推送失败: ${pushResult.output}`);
        await sendFeishuNotification(`❌ Git推送失败\n项目: health-manager-system\n错误: ${pushResult.output}`);
        return;
    }
    log('✅ 推送成功');
    
    // 发送成功通知
    const summary = `✅ Git自动推送成功\n项目: health-manager-system\n提交: ${commitMessage}\n变更文件: ${changedFiles.length}个`;
    await sendFeishuNotification(summary);
    
    log('================================================\n');
    log('✅ 自动检查和推送完成！');
    log('================================================\n');
}

// 运行主函数
main().catch(error => {
    log(`❌ 未预期的错误: ${error.message}`);
    log(error.stack);
});
