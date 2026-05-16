<template>
  <div class="stat-card">
    <div class="stat-header">
      <div class="stat-icon" :class="color">
        <el-icon :size="20"><component :is="icon" /></el-icon>
      </div>
      <span class="stat-trend" :class="trend.startsWith('+') ? 'up' : 'down'">
        {{ trend }}
      </span>
    </div>
    <div class="stat-body">
      <p class="stat-title">{{ title }}</p>
      <h3 class="stat-value">{{ value }}</h3>
      <p v-if="subValue" class="stat-sub">{{ subValue }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  value: string
  icon: string
  trend: string
  color: 'blue' | 'indigo' | 'green' | 'purple'
  subValue?: string
}>()
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.stat-card {
  background: $bg-white;
  padding: 24px;
  border-radius: $radius-xl;
  border: 1px solid #f3f4f6;
  box-shadow: $shadow-sm;
  transition: box-shadow 0.3s ease;

  &:hover {
    box-shadow: $shadow-lg;
  }
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: $radius-lg;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);

  &.blue { background: $primary-color; }
  &.indigo { background: #6366f1; }
  &.green { background: #10b981; }
  &.purple { background: #8b5cf6; }
}

.stat-trend {
  font-size: 12px;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: $radius-full;

  &.up {
    background: #dcfce7;
    color: #15803d;
  }

  &.down {
    background: #fee2e2;
    color: #b91c1c;
  }
}

.stat-title {
  font-size: 11px;
  font-weight: 700;
  color: $text-muted;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 900;
  color: $text-primary;
}

.stat-sub {
  font-size: 11px;
  color: $text-muted;
  margin-top: 4px;
}
</style>
