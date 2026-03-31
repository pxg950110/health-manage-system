<template>
  <div class="config-center-layout">
    <!-- PageBar -->
    <PageBar :title="$t('configCenter.title')" icon="Settings">
      <template #actions>
        <span class="last-update">{{ lastUpdateText }}</span>
      </template>
    </PageBar>

    <!-- Body -->
    <div class="config-body">
      <!-- Sub Navigation -->
      <aside class="sub-nav">
        <SidebarMenu />
      </aside>

      <!-- Content Area -->
      <main class="config-main">
        <router-view v-slot="{ Component, route }">
          <Transition name="page" mode="out-in">
            <keep-alive>
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </Transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import PageBar from '@/components/common/PageBar.vue'
import SidebarMenu from './components/SidebarMenu.vue'

const lastUpdateText = ref('最近更新: 2026-03-31 10:00')
</script>

<style scoped lang="scss">
.config-center-layout {
  display: flex;
  flex-direction: column;
  min-height: 100%;
  height: 100%;
  background: var(--color-bg-page);
}

.config-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sub-nav {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid var(--color-border-light);
  overflow-y: auto;
}

.config-main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  min-width: 0;
}

.last-update {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

/* Page transition */
.page-enter-active,
.page-leave-active {
  transition: all 0.25s ease-out;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* Responsive */
@media (max-width: 768px) {
  .sub-nav {
    width: 60px;
  }

  .config-main {
    padding: 16px;
  }
}
</style>
