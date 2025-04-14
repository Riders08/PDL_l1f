<script setup lang="ts">
import { ref } from 'vue';
import Swal from 'sweetalert2';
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
    console.error("Erreur lors de la récupération des images :", e.message);
  });


async function showImage() {
  if (selectedId.value !== null) {
    try {
      const imageBlob: Blob = await api.getImage(selectedId.value);
      const reader = new FileReader();
      const readImage = new Promise<string>((resolve, reject) => {
        reader.onloadend = () => {
          resolve(reader.result as string);
        };
        reader.onerror = reject;
      });
      reader.readAsDataURL(imageBlob);
      imageSrc.value = await readImage;

    } catch (error) {
      console.error("Erreur lors de la récupération de l'image", error);
    }
  }
}

(async () => {
  Swal.fire({
    title: "Page 404 !",
    text: "Attention,tu es perdu.",
    icon: "warning",
    footer: '<p>Tu peux revenir à l acceuil juste </p><a href="http://localhost:8181/">ici</a>'
  });
  console.log("Données de l'API récupérées : ", await api.getImageList());
  for(let i =0 ;i<imageList.value.length;i++){
    console.log(imageList.value[i].name);
  	if(imageList.value[i].name === "404.jpg"){
  		imageSelect.value = imageList.value[i];
      selectedId.value = imageList.value[i].id;
      console.log("slurp");
      console.log("Image sélectionnée:", selectedId.value);
      console.log("Image sélectionnée:", imageSelect.value);
      console.log("Source de l'image:", imageSrc.value);
      await showImage();
  	}
  }
})();


</script>

<template>
  <div class="404">
    <h1>Page not found</h1>
    <p class="message"> The page you are looking for doesn't exist.</p>
  </div>
    <div>
      <div v-if="imageSrc">
        <img :src="imageSrc" alt="Image" class="img404"/>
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

  .img404{
    text-align: center;
    justify-items: center;
    align-content: center;
    justify-content: center;
    width: 1000px;
    height: 500px;
    display: flex;
    margin:auto;
  }

  .message{
    text-align: center;
  }

  .message:hover{
    color: #d40404;
    font-size:larger;
    font-size: 40px;
    font-weight: bold;
  }
  



</style>