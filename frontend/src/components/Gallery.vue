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
      <Image v-for="image in imageList" :id="image.id" :key="image.id" class="galleryImage"/>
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
    justify-content: center;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
  }

  .gallery-container :deep(.image) {
    margin: 8px;
    border-radius: 8px;
  }
  .galleryImage {
    margin: 5px;
    margin-top: 20px;
    border: 2px solid rgb(59, 59, 59);
  }


</style>
