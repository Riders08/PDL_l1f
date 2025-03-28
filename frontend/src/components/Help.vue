<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';

const selectedId = ref<number | null>(null);
const imageList = ref<ImageType[]>([]);
const imageSrc = ref<string | null>(null);
const imageSelect = ref<ImageType | null>(null);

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

for(let i =0 ;i<imageList.value.length;i++){
	if(imageList.value[i].name === "404.jpg"){
		imageSelect.value = imageList.value[i];
    selectedId.value = imageList.value[i].id;
	}
}
console.log("slurp");
console.log("Image sélectionnée:", selectedId.value);
console.log("Image sélectionnée:", imageSelect.value);
console.log("Source de l'image:", imageSrc.value);

showImage();
</script>

<template>
  <div class="404">
    <h1>Page not found</h1>
    <p>The page you are looking for doesn't exist.</p>
  </div>
    <div>
      <button>404 erreur</button>
      <div v-if="imageSrc">
        <img :src="imageSrc" alt="Image" />
      </div>
    </div>
</template>

<style scoped>
  .home {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 20px;
    text-align: center;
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
</style>