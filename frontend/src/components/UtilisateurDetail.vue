<script setup lang="ts">
import { ref } from 'vue';
import { useRoute } from 'vue-router';
import router from '../router';
//import Swal from 'sweetalert2';
import type { UtilisateurType } from '../utilisateur';
import type { ImageType } from '../image';
import Image from './Image.vue';
//import router from '../router';
import { api } from '../http-api';

const route = useRoute();
const utilisateursList = ref<UtilisateurType[]>([]);
const username = ref<string>(String(route.params.username))
const imageListUtilisateur = ref<ImageType[]>([]);

function getUtilisateursList() {
  api.getUtilisateurs().then((data) => {
    utilisateursList.value = data
  }).catch(e => {
    console.log(e.message);
  });
}

function getImageListUtilisateur(){
  for(let i = 0; i < utilisateursList.value.length ;i++){
    if (username.value === utilisateursList.value[i].username){
      imageListUtilisateur.value = utilisateursList.value[i].images;
      console.log("test");
    }
  }
}

function give_more_details(id:number){
  router.push(`image/${id}`);
}

(async () => {
  for(let i = 0;i < utilisateursList.value.length;i++){
    console.log(utilisateursList.value[i].username);
  }
  console.log("coucou");
  await getUtilisateursList();
  console.log("Recuperation users terminé");
  await getImageListUtilisateur();
  console.log("Recuperation users image terminé");

  for(let i = 0;i< imageListUtilisateur.value.length;i++){
    console.log("Ici");
    console.log(imageListUtilisateur.value[i].name);
  }
})();


</script>

<template>
  <div class="user">
    <h3>Welcome on your account</h3>
    <div class="gallery_user">
      <div class="gallery-container">
        <Image v-for="image in imageListUtilisateur" :id="image.id" :key="image.id" class="galleryImage" @click="give_more_details(image.id)"/>
      </div>
    </div>
  </div>
</template>

<style scoped>
  .user {
    display:flex;
    width: 100%;
  }
  .gallery_user {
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

  div {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    gap: 16px;
    padding: 20px;
  }

  h3 {
    font-size: 1.5em;
    margin-bottom: 10px;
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

  img {
    margin-top: 20px;
    border-radius: 8px;
    max-width: 300px;
  }
</style>
