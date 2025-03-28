<script setup lang="ts">
import { ref } from 'vue';
import router from '../router';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const selectedId = ref<number | null>(null);
const imageList = ref<ImageType[]>([]);
const imageSrc = ref<string | null>(null);
api.getImageList()
  .then((data) => {
    imageList.value = data;
  })
  .catch(e => {
    console.log(e.message);
  });

async function showImage() {
  if (selectedId.value !== null) {
    try {
      const imageBlob: Blob = await api.getImage(selectedId.value);
      const reader = new FileReader();
      reader.onloadend = () => {
        imageSrc.value = reader.result as string;
      };
      reader.readAsDataURL(imageBlob);
    } catch (error) {
      console.error("Erreur lors de la récupération de l'image", error);
    }
  }
}

function give_more_details(){
  router.push(`image/${selectedId.value}`);
}
</script>

<template>
  <div class="home">
    <div class="list">
      <h3>Choose an image</h3>
      <div>
        <select v-model="selectedId" @change="showImage">
          <option value="" disabled selected>Choose an Image, if you didn't understand before</option>
          <option v-for="image in imageList" :value="image.id" :key="image.id">{{ image.name }}</option>
        </select>
      </div>
      <div v-if="imageSrc" class="image-preview" @click="give_more_details">
        <img :src="imageSrc" alt="Selected Image" />
      </div>
    </div>
    <div class="gallery">
      <div class="gallery-container">
        <Image v-for="image in imageList" :id="image.id" :key="image.id" class="galleryImage"/>
      </div>
    </div>
  </div>
</template>

<style scoped>

  .home {
    display:flex;
    flex-direction: row;
    width: 100%;
  }

  .list {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
    flex: 0 0 15%;
  }

  h3 {
    font-size: 1.5em;
    margin-bottom: 15px;
  }

  select {
    background-color: #170169;
    color: #fff;
    border: 2px solid #fff;
    width: 250px;
    margin-top: 20px;
  }

  select:hover {
    background-color: #3144c1;
  }

  .image-preview {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 20px;
    max-width: 100%;
    height: 300px;
    overflow: hidden; 
  }


  .image-preview img {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
    border-radius: 8px;
  }

  .gallery {
    flex: 1;
    min-width: 0;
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