<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';

const props = defineProps<{ id: number }>();

const imageSrc = ref<string | null>(null); 

api.getImage(props.id)
  .then((data: Blob) => {
    const reader = new window.FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  })
  .catch(e => {
    console.log(e.message);
  });
</script>

<template>
  <div class="image">
    <img v-if="imageSrc" :src="imageSrc" alt="Image" />
  </div>
</template>

<style scoped>
  .image {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 200px;
    height: 200px;
    overflow: hidden;
    position: relative;
    border-radius: 8px;
    background-color: #000;
  }

  .image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 8px;
  }
</style>