

<template>
  <section class="card">
    <h2 class="card-title">
      <component :is="icon" class="card-icon" size="18" />
      {{ title }}
    </h2>
    <slot></slot>
    <div class="card-footer">
      <slot name="footer"></slot>
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true
  },
  icon: {
    type: Object,
    required: true
  }
});
</script>

<style scoped>
.card {
  background-color: #2a2a2a;
  border-radius: 0.5rem;
  padding: 1.5rem;
  border: 1px solid #404040;
}

.card-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  color: #e6e6e6;
}

.card-icon {
  margin-right: 0.75rem;
  color: #21b8ff;
}

.card-footer {
  margin-top: 1.5rem;
}

:deep(.button) {
  display: inline-block;
  width: 100%;
  background-color: #21b8ff;
  color: #fff;
  border: none;
  padding: 0.75rem 1.25rem;
  border-radius: 0.375rem;
  cursor: pointer;
  transition: background-color 0.2s;
  text-decoration: none;
  font-size: 0.875rem;
  text-align: center;
}

:deep(.button:hover) {
  background-color: #1a9ed8;
}
</style>