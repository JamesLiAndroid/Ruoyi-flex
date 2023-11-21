<template>
  <div>
    <i-frame :src="url"></i-frame>
  </div>
</template>

<script setup>
import IFrame from "@/components/iFrame/index.vue";

const url = ref(import.meta.env.VITE_APP_POWERJOB_ADMIN);

</script>
