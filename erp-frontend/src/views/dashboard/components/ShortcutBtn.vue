<template>
  <button class="shortcut-btn" @click="$router.push(path)">
    <div class="shortcut-icon" :class="color">
      <el-icon :size="18"><component :is="icon" /></el-icon>
    </div>
    <span class="shortcut-label">{{ label }}</span>
  </button>
</template>

<script setup lang="ts">
defineProps<{
  icon: string
  label: string
  path: string
  color: 'blue' | 'indigo' | 'green' | 'purple'
}>()
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.shortcut-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: $bg-white;
  border: 1px solid #f3f4f6;
  border-radius: $radius-lg;
  cursor: pointer;
  transition: $transition-base;

  &:hover {
    border-color: $primary-color;
    box-shadow: $shadow-md;

    .shortcut-icon {
      transform: scale(1.1);
    }
  }

  &:active {
    transform: scale(0.95);
  }
}

.shortcut-icon {
  width: 40px;
  height: 40px;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 8px;
  transition: transform 0.2s;

  &.blue { background: #3b82f6; }
  &.indigo { background: #6366f1; }
  &.green { background: #10b981; }
  &.purple { background: #8b5cf6; }
}

.shortcut-label {
  font-size: 12px;
  font-weight: 700;
  color: $text-secondary;
}
</style>
