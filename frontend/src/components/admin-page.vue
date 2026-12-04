<template>
  <section class="admin-page fade-up">
    <header class="page-head">
      <div>
        <p class="kicker">{{ kicker }}</p>
        <h1 class="page-title">{{ title }}</h1>
        <p v-if="sub" class="page-sub">{{ sub }}</p>
      </div>
      <div class="page-actions">
        <slot name="actions" />
      </div>
    </header>
    <slot />
  </section>
</template>

<script lang="ts" setup>
withDefaults(defineProps<{
  kicker?: string;
  title: string;
  sub?: string;
}>(), {
  kicker: 'ADMIN CONSOLE',
  sub: ''
});
</script>

<style scoped>
.admin-page { max-width: 1200px; margin: 0 auto; padding: 26px 24px 50px; }

.page-actions { display: flex; align-items: center; gap: 10px; }

@media (max-width: 720px) {
  .page-head { flex-direction: column; align-items: flex-start; gap: 14px; }
}
</style>
