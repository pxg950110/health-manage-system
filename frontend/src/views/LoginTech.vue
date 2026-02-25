<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>健康管理登录页面 - 科技感背景</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            overflow: hidden;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .login-container {
            position: relative;
            width: 100%;
            height: 100vh;
            background: linear-gradient(135deg, #0a0e27 0%, #1a1a3e 50%, #0d1b3a 100%);
            display: flex;
            justify-content: center;
            align-items: center;
        }

        /* 动态背景网格 */
        .grid-background {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background-image:
                linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
                linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
            background-size: 50px 50px;
            animation: gridMove 20s linear infinite;
        }

        @keyframes gridMove {
            0% { transform: perspective(500px) rotateX(60deg) translateY(0); }
            100% { transform: perspective(500px) rotateX(60deg) translateY(50px); }
        }

        /* 心跳波形动画 */
        .heartbeat-container {
            position: absolute;
            bottom: 100px;
            left: 50%;
            transform: translateX(-50%);
            width: 80%;
            height: 100px;
        }

        .heartbeat-line {
            position: absolute;
            width: 100%;
            height: 2px;
            background: linear-gradient(90deg, transparent, #00ffff, transparent);
            animation: heartbeat 2s ease-in-out infinite;
        }

        .heartbeat-line::before {
            content: '';
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background: inherit;
            filter: blur(2px);
        }

        @keyframes heartbeat {
            0%, 100% { opacity: 0.3; }
            50% { opacity: 1; }
        }

        /* 心电图波形 */
        .ecg-container {
            position: absolute;
            width: 100%;
            height: 200px;
            bottom: 0;
            left: 0;
            overflow: hidden;
        }

        .ecg-line {
            position: absolute;
            width: 200%;
            height: 100%;
        }

        .ecg-path {
            stroke: #00ffff;
            stroke-width: 2;
            fill: none;
            filter: drop-shadow(0 0 10px #00ffff);
            stroke-dasharray: 2000;
            animation: ecgDraw 3s linear infinite;
        }

        @keyframes ecgDraw {
            0% { stroke-dashoffset: 2000; }
            100% { stroke-dashoffset: 0; }
        }

        /* DNA双螺旋动画 */
        .dna-container {
            position: absolute;
            right: 5%;
            top: 20%;
            width: 150px;
            height: 400px;
        }

        .dna-strand {
            position: absolute;
            width: 100%;
            height: 100%;
        }

        .dna-node {
            position: absolute;
            width: 12px;
            height: 12px;
            border-radius: 50%;
            animation: dnaRotate 4s linear infinite;
        }

        .dna-node:nth-child(odd) {
            background: #00ffff;
            box-shadow: 0 0 10px #00ffff, 0 0 20px #00ffff;
        }

        .dna-node:nth-child(even) {
            background: #ff00ff;
            box-shadow: 0 0 10px #ff00ff, 0 0 20px #ff00ff;
        }

        @keyframes dnaRotate {
            0% { transform: translateX(0) scale(1); }
            25% { transform: translateX(30px) scale(0.8); }
            50% { transform: translateX(60px) scale(1); }
            75% { transform: translateX(30px) scale(1.2); }
            100% { transform: translateX(0) scale(1); }
        }

        /* 浮动粒子 */
        .particles {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            overflow: hidden;
        }

        .particle {
            position: absolute;
            width: 4px;
            height: 4px;
            background: #00ffff;
            border-radius: 50%;
            animation: float 15s infinite;
            opacity: 0.6;
        }

        @keyframes float {
            0%, 100% {
                transform: translateY(100vh) rotate(0deg);
                opacity: 0;
            }
            10% { opacity: 0.6; }
            90% { opacity: 0.6; }
            100% {
                transform: translateY(-100vh) rotate(720deg);
                opacity: 0;
            }
        }

        /* 医疗图标 */
        .medical-icons {
            position: absolute;
            width: 100%;
            height: 100%;
            pointer-events: none;
        }

        .icon {
            position: absolute;
            opacity: 0.1;
            animation: iconFloat 10s ease-in-out infinite;
        }

        .icon svg {
            width: 60px;
            height: 60px;
            fill: #00ffff;
        }

        @keyframes iconFloat {
            0%, 100% { transform: translateY(0) rotate(0deg); }
            50% { transform: translateY(-20px) rotate(5deg); }
        }

        /* 登录框 */
        .login-box {
            position: relative;
            width: 420px;
            padding: 40px;
            background: rgba(10, 20, 50, 0.85);
            border: 1px solid rgba(0, 255, 255, 0.3);
            border-radius: 20px;
            backdrop-filter: blur(20px);
            box-shadow:
                0 0 40px rgba(0, 255, 255, 0.1),
                inset 0 0 60px rgba(0, 255, 255, 0.05);
            z-index: 10;
        }

        .login-box::before {
            content: '';
            position: absolute;
            top: -2px;
            left: -2px;
            right: -2px;
            bottom: -2px;
            background: linear-gradient(45deg, #00ffff, #ff00ff, #00ffff, #ff00ff);
            border-radius: 22px;
            z-index: -1;
            opacity: 0.5;
            animation: borderGlow 3s linear infinite;
            background-size: 400% 400%;
        }

        @keyframes borderGlow {
            0% { background-position: 0% 50%; }
            50% { background-position: 100% 50%; }
            100% { background-position: 0% 50%; }
        }

        .login-title {
            text-align: center;
            margin-bottom: 30px;
        }

        .login-title h1 {
            font-size: 28px;
            color: #00ffff;
            text-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
            margin-bottom: 10px;
        }

        .login-title p {
            color: #888;
            font-size: 14px;
        }

        .input-group {
            margin-bottom: 25px;
        }

        .input-group label {
            display: block;
            color: #00ffff;
            font-size: 14px;
            margin-bottom: 8px;
        }

        .input-group input {
            width: 100%;
            padding: 14px 20px;
            background: rgba(0, 20, 40, 0.8);
            border: 1px solid rgba(0, 255, 255, 0.3);
            border-radius: 10px;
            color: #fff;
            font-size: 16px;
            transition: all 0.3s;
        }

        .input-group input:focus {
            outline: none;
            border-color: #00ffff;
            box-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
        }

        .input-group input::placeholder {
            color: rgba(255, 255, 255, 0.3);
        }

        .login-btn {
            width: 100%;
            padding: 16px;
            background: linear-gradient(135deg, #00ffff 0%, #0080ff 100%);
            border: none;
            border-radius: 10px;
            color: #000;
            font-size: 18px;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s;
            text-transform: uppercase;
            letter-spacing: 2px;
        }

        .login-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 30px rgba(0, 255, 255, 0.4);
        }

        .login-options {
            display: flex;
            justify-content: space-between;
            margin-top: 20px;
            font-size: 14px;
        }

        .login-options a {
            color: #00ffff;
            text-decoration: none;
            transition: color 0.3s;
        }

        .login-options a:hover {
            color: #ff00ff;
        }

        .scan-code {
            text-align: center;
            margin-top: 30px;
            padding-top: 20px;
            border-top: 1px solid rgba(0, 255, 255, 0.2);
        }

        .scan-code p {
            color: #888;
            font-size: 12px;
        }

        /* 旋转的医疗十字 */
        .medical-cross {
            position: absolute;
            left: 5%;
            top: 30%;
            width: 100px;
            height: 100px;
            animation: crossRotate 10s linear infinite;
        }

        .medical-cross::before,
        .medical-cross::after {
            content: '';
            position: absolute;
            background: linear-gradient(to bottom, #00ffff, #0080ff);
            border-radius: 5px;
        }

        .medical-cross::before {
            width: 30px;
            height: 100px;
            left: 35px;
            top: 0;
        }

        .medical-cross::after {
            width: 100px;
            height: 30px;
            left: 0;
            top: 35px;
        }

        @keyframes crossRotate {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        /* 脉冲圆环 */
        .pulse-ring {
            position: absolute;
            width: 300px;
            height: 300px;
            border: 2px solid rgba(0, 255, 255, 0.3);
            border-radius: 50%;
            animation: pulse 2s ease-out infinite;
        }

        .pulse-ring:nth-child(2) {
            animation-delay: 0.5s;
        }

        .pulse-ring:nth-child(3) {
            animation-delay: 1s;
        }

        @keyframes pulse {
            0% {
                transform: scale(0.8);
                opacity: 1;
            }
            100% {
                transform: scale(1.5);
                opacity: 0;
            }
        }

        /* 左上角标题 */
        .corner-title {
            position: absolute;
            top: 40px;
            left: 50px;
            z-index: 5;
        }

        .corner-title h1 {
            font-size: 32px;
            color: #fff;
            margin-bottom: 5px;
        }

        .corner-title .subtitle {
            color: #00ffff;
            font-size: 14px;
            letter-spacing: 5px;
        }

        /* 数据流动效果 */
        .data-flow {
            position: absolute;
            width: 100%;
            height: 100%;
            pointer-events: none;
        }

        .flow-line {
            position: absolute;
            height: 2px;
            background: linear-gradient(90deg, transparent, #00ffff, transparent);
            animation: flowMove 3s linear infinite;
        }

        @keyframes flowMove {
            0% { transform: translateX(-100%); }
            100% { transform: translateX(100vw); }
        }
    </style>
</head>
<body>
    <div class="login-container">
        <!-- 背景网格 -->
        <div class="grid-background"></div>

        <!-- 粒子效果 -->
        <div class="particles" id="particles"></div>

        <!-- 心电图 -->
        <div class="ecg-container">
            <svg class="ecg-line" viewBox="0 0 1200 100" preserveAspectRatio="none">
                <path class="ecg-path" d="M0,50 L100,50 L120,50 L140,20 L160,80 L180,10 L200,90 L220,50 L300,50
                    L320,50 L340,30 L360,70 L380,40 L400,60 L420,50 L500,50
                    L520,50 L540,20 L560,80 L580,10 L600,90 L620,50 L700,50
                    L720,50 L740,30 L760,70 L780,40 L800,60 L820,50 L900,50
                    L920,50 L940,20 L960,80 L980,10 L1000,90 L1020,50 L1200,50"/>
            </svg>
        </div>

        <!-- 医疗十字 -->
        <div class="medical-cross"></div>

        <!-- DNA螺旋 -->
        <div class="dna-container" id="dnaContainer"></div>

        <!-- 脉冲圆环 -->
        <div style="position: absolute; left: 8%; top: 25%;">
            <div class="pulse-ring"></div>
            <div class="pulse-ring"></div>
            <div class="pulse-ring"></div>
        </div>

        <!-- 左上角标题 -->
        <div class="corner-title">
            <h1>智慧健康管理平台</h1>
            <div class="subtitle">SMART HEALTH MANAGEMENT SYSTEM</div>
        </div>

        <!-- 登录框 -->
        <div class="login-box">
            <div class="login-title">
                <h1>用户登录</h1>
                <p>USER LOGIN</p>
            </div>
            <form>
                <div class="input-group">
                    <label>用户名 / Username</label>
                    <input type="text" placeholder="请输入用户名">
                </div>
                <div class="input-group">
                    <label>密码 / Password</label>
                    <input type="password" placeholder="请输入密码">
                </div>
                <button type="submit" class="login-btn">登录</button>
                <div class="login-options">
                    <a href="#">忘记密码？</a>
                    <a href="#">注册账号</a>
                </div>
            </form>
            <div class="scan-code">
                <p>扫码下载移动端 APP</p>
            </div>
        </div>
    </div>

    <script>
        // 生成粒子
        function createParticles() {
            const container = document.getElementById('particles');
            for (let i = 0; i < 50; i++) {
                const particle = document.createElement('div');
                particle.className = 'particle';
                particle.style.left = Math.random() * 100 + '%';
                particle.style.animationDelay = Math.random() * 15 + 's';
                particle.style.animationDuration = (10 + Math.random() * 10) + 's';
                container.appendChild(particle);
            }
        }

        // 生成DNA节点
        function createDNA() {
            const container = document.getElementById('dnaContainer');
            for (let i = 0; i < 20; i++) {
                const node = document.createElement('div');
                node.className = 'dna-node';
                node.style.top = (i * 20) + 'px';
                node.style.animationDelay = (i * 0.1) + 's';
                container.appendChild(node);
            }
        }

        // 生成数据流线
        function createDataFlow() {
            const container = document.querySelector('.login-container');
            for (let i = 0; i < 5; i++) {
                const line = document.createElement('div');
                line.className = 'flow-line';
                line.style.top = (100 + i * 100) + 'px';
                line.style.width = (100 + Math.random() * 200) + 'px';
                line.style.animationDelay = (i * 0.5) + 's';
                container.appendChild(line);
            }
        }

        createParticles();
        createDNA();
        createDataFlow();
    </script>
</body>
</html>
