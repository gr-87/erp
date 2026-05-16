<template>
  <div class="todo-item" @click="$emit('click')">
    <div class="todo-content">
      <el-icon :size="16" :class="'icon-' + color"><component :is="icon" /></el-icon>
      <span class="todo-label">{{ label }}</span>
    </div>
    <span class="todo-count" :class="'bg-' + color">{{ count }}</span>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  icon: string
  label: string
  count: string
  color: 'yellow' | 'orange' | 'blue'
}>()

defineEmits(['click'])
</script>

<style lang="scss" scoped>
.todo-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: rgba(255, 255, 255, 0.1);
  }
}

.todo-content {
  display: flex;
  align-items: center;
  gap: 12px;

  .icon-yellow { color: #eab308; }
  .icon-orange { color: #f97316; }
  .icon-blue { color: #3b82f6; }
}

.todo-label {
  font-size: 12px;
  font-weight: 700;
  color: #d1d5db;
}

.todo-count {
  font-size: 11px;
  font-weight: 900;
  padding: 2px 8px;
  border-radius: 9999px;
  color: white;

  &.bg-yellow { background: #eab308; }
  &.bg-orange { background: #f97316; }
  &.bg-blue { background: #3b82f6; }
}
</style>
