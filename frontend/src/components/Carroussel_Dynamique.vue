<script setup lang="ts">
import { ref, computed } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const imageList = ref<ImageType[]>([]);
const selectedImage = ref<number>(0);

const prevImage = () => {
  if (selectedImage.value > 0) {
    selectedImage.value --;
  }
};

const nextImage = () => {
  if (selectedImage.value !== imageList.value.length - 1) {
    selectedImage.value ++;
  }
};

api.getImageList()
  .then((data) => {
    imageList.value = data.sort((img1, img2) => img1.id - img2.id);
  })
  .catch((e) => {
    console.log(e.message);
  });

  const translate = computed(() => ({
  transform: `translateX(-${((selectedImage.value % imageList.value.length)) * 90}px)`,
  transition: 'transform 0.5s ease-in-out',
}));

</script>

<template>
  <div class="gallery">
    <div class="gallery-container">
      <div class="list_img" :style="translate">
        <Image v-for="(image, index) in imageList"
          :key="image.id"
          :id="image.id"
          class="galleryImage"
          :class="{ 'selected-image': index === selectedImage}"/>
      </div>
    </div>
  </div>
    <div class="carroussel-button">
      <button class="naviguation_left" @click="prevImage" :disabled="selectedImage === 0">⬅</button>
      <button class="naviguation_right" @click="nextImage" :disabled="selectedImage === imageList.length -1 ">⮕</button>
    </div>
</template>

<style scoped>

  .gallery-container {
    display: flex;
    flex-wrap: wrap;
    width: auto;
    gap: 16px;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
    padding: 10px;
    overflow: hidden;
  }

  .list_img {
    display: flex;
    transition: transform 0.5s ease-in-out;
    will-change: transform;
  }

  .selected-image {
    opacity: 1;
    transform: scale(1.2);
    border: 2px dashed #dc0000;
  }

  .galleryImage {
    margin: 5px;
    height: 80px;
    width: 80px;
    margin-top: 20px;
    border: 2px solid rgb(59, 59, 59);
  }

  .galleryImage:hover {
    transform: scale(1.2);
    border: 2px dashed #000000;
  }

  .carroussel-button {
    align-self: center;
    border-radius: 25px;
    margin: auto;
    width: max-content;
    
    padding: 0px;
    background: rgb(59, 59, 59);
  }

  .naviguation_left, .naviguation_right {
    height: 50px;
    width: 50px;
    text-align: center;
    justify-content: center;
    border-radius: 50%;
    align-items: center;
    background: #cccccc;
    color: rgb(175, 173, 173);
    cursor: pointer;
    padding: 8px 12px;
    font-size: 24px;
    transition:0.3s ease;
    border: none;
    outline: none;
    margin: 10px;
  }

  .naviguation_left:disabled, .naviguation_right:disabled {
    background-color: #6a6a6a;
    opacity: 0.5;
    cursor: not-allowed;
  }

  .naviguation_left:hover, .naviguation_right:hover {
    background-color: white;
  }
</style>
