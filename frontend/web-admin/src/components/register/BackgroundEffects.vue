<template>
  <div class="background-effects">
    <!-- 网格背景 -->
    <div class="grid-background"></div>

    <!-- 优化的粒子效果 - 减少数量 -->
    <div class="particles">
      <div
        v-for="i in 25"
        :key="i"
        class="particle"
        :style="getParticleStyle(i)"
      />
    </div>

    <!-- 心电图波形 -->
    <div class="ecg-container">
      <svg class="ecg-line" viewBox="0 0 1200 100" preserveAspectRatio="none">
        <path class="ecg-path" d="M0,50 L100,50 L120,50 L140,20 L160,80 L180,10 L200,90 L220,50 L300,50
            L320,50 L340,30 L360,70 L380,40 L400,60 L420,50 L500,50
            L520,50 L540,20 L560,80 L580,10 L600,90 L620,50 L700,50
            L720,50 L740,30 L760,70 L780,40 L800,60 L820,50 L900,50
            L920,50 L940,20 L960,80 L980,10 L1000,90 L1020,50 L1200,50"/>
      </svg>
    </div>

    <!-- 脉冲圆环 - 减少数量 -->
    <div class="pulse-rings">
      <div
        v-for="i in 2"
        :key="i"
        class="pulse-ring"
        :style="{ animationDelay: (i * 0.8) + 's' }"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
function getParticleStyle(index: number) {
  return {
    left: `${Math.random() * 100}%`,
    animationDelay: `${Math.random() * 15}s`,
    animationDuration: `${10 + Math.random() * 10}s`
  }
}
</script>

<style scoped>
.background-effects {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.grid-background {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
  will-change: transform;
}

@keyframes gridMove {
  0% { transform: perspective(500px) rotateX(60deg) translateY(0); }
  100% { transform: perspective(500px) rotateX(60deg) translateY(50px); }
}

.particles {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  width: 3px;
  height: 3px;
  background: #00ffff;
  border-radius: 50%;
  animation: float 15s infinite;
  opacity: 0.5;
  will-change: transform, opacity;
}

@keyframes float {
  0%, 100% {
    transform: translateY(100vh) scale(0.5);
    opacity: 0;
  }
  10% { opacity: 0.5; }
  90% { opacity: 0.5; }
  100% {
    transform: translateY(-100vh) scale(1);
    opacity: 0;
  }
}

.ecg-container {
  position: absolute;
  width: 100%;
  height: 150px;
  bottom: 0;
  left: 0;
}

.ecg-line {
  width: 100%;
  height: 100%;
}

.ecg-path {
  stroke: #00ffff;
  stroke-width: 2;
  fill: none;
  filter: drop-shadow(0 0 8px #00ffff);
  stroke-dasharray: 2000;
  animation: ecgDraw 3s linear infinite;
  will-change: stroke-dashoffset;
}

@keyframes ecgDraw {
  0% { stroke-dashoffset: 2000; }
  100% { stroke-dashoffset: 0; }
}

.pulse-rings {
  position: absolute;
  left: 8%;
  top: 25%;
}

.pulse-ring {
  position: absolute;
  width: 250px;
  height: 250px;
  border: 2px solid rgba(0, 255, 255, 0.25);
  border-radius: 50%;
  animation: pulse 2.5s ease-out infinite;
  will-change: transform, opacity;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 0.8;
  }
  100% {
    transform: scale(1.4);
    opacity: 0;
  }
}
</style>
