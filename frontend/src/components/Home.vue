<script setup lang="ts">
import { ref } from 'vue';
import router from '../router';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const imageList = ref<ImageType[]>([]);
const searchQuery = ref('');

function imageSearch(contains:string) {
  api.getImageList()
  .then((data) => {
    if (contains==="") {
      imageList.value = data;
      for (let i = 0; i < imageList.value.length; i++) {
        console.log(imageList.value[i].user_id);
        
      }
    }
    else {
      imageList.value = data.filter(image =>
        image.name.toLowerCase().includes(contains.toLowerCase())
      );
    }
  })
  .catch(e => {
    console.log(e.message);
  });
}

imageSearch("");

function give_more_details(id:number){
  router.push(`image/${id}`);
}



</script>

<template>
  <div class="home">
    <div class="list">
      <input 
        type="text" 
        class="input"
        v-model="searchQuery"
        @input="imageSearch(searchQuery)">
      <div class="image-name" v-for="image in imageList" :name="image.name" :key="image.id" @click="give_more_details(image.id)">
        {{ image.name.split(".")[0] }}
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
    flex: 0 0 15%;
    background-color: rgb(123, 135, 145);
    border: rgb(79, 91, 92) 5px solid;
  }

  .input {
    width: 90%;
    margin: 5px;
  }

  .image-name {
    padding: 5px;
    min-width: 90%;
    max-width: 90%;
    background-color: rgb(123, 135, 145);
    border: rgb(79, 91, 92) 2px solid;
  }
  
  .image-name:hover {
    color: rgb(79, 91, 92);
    scale: 1.05;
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