<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const imageList = ref<ImageType[]>([]);

api.getImageList()
  .then((data) => {
    imageList.value = data;
  })
  .catch(e => {
    console.log(e.message);
  });
</script>

<template>
  <div class="gallery">
    <h3 class="title">Gallery</h3>
    <div class="gallery-container">
      <Image v-for="image in imageList" :id="image.id" :key="image.id" />
    </div>
  </div>
</template>

<style scoped>
  .title{
      text-align: center;
      margin-top: 0;
      justify-content: center;
      align-items: center;
    }

  .gallery-container {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
  }

  .gallery-container :deep(.image) {
    margin: 8px;
    border-radius: 8px;
  }


</style>
