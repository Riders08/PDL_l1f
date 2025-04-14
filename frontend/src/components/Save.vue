<script setup lang="ts">
import Swal from 'sweetalert2';
import { ref } from 'vue';
import router from '../router';
import { api } from '../http-api';

const imagesList = ref<any[]>([]);//Stocke les images du serveur
const selectedImageId = ref<number | null>(null); // Recupere l'id de l'image
const imageUrl = ref<string | null>(null); // Stocke l'URL de l'image choisi
const imageName = ref<string | null>(null); // Nom de l'image a download


api.getImageList()
  .then((images) => {
    imagesList.value = images;
  })
  .catch((error) => {
    console.error('Erreur lors de la récupération des images:', error);
  }); // Recuperation des images via GetImagesList

function getImageToSave(id: number) {
  api.getImage(id)
    .then((blob) => {
      imageUrl.value = URL.createObjectURL(blob);
    })
    .catch((error) => {
      console.error('Erreur lors du téléchargement de l image:', error);
    });
} // Recupere l'image exacte à save + créer une URL pour le telechargement


function saveFile() {
  for(let i = 0 ;i<imagesList.value.length;i++){
    if(imagesList.value[i].id === selectedImageId.value){
      imageName.value = imagesList.value[i].name;
    }
  }
  if (imageUrl.value) {
    if(imageName.value){
      const fileName = prompt("Entrez le nom du fichier à télécharger :", imageName.value.split(".")[0]);
      if (!fileName){
        Swal.fire({
          icon: "error",
          title: "Save failed !",
          text: "Veuiller rentrer un nom correcte pour sauvegarder une image",
          confirmButtonText: "OK"
        });
        return;
      }
      
      const link = document.createElement('a');
      link.href = imageUrl.value;
      link.download = fileName + ".jpg";
      link.click();
      Swal.fire({
        position: "top-end",
        icon: "success",
        title: "Téléchargement réussi !",
        text: "Votre image a bien été enregistrée.",
        confirmButtonText: "OK"
      });
    }
  } else {
    console.log('Aucune image disponible à sauvegarder.');
  }
}

// Fonction pour download l'image

function selectImage() {
  if (selectedImageId.value !== null) {
    getImageToSave(selectedImageId.value);
  }
}
// Selectionne l'image que l'on veut telecharger(check l'id)

function give_more_details(){
  router.push(`image/${selectedImageId.value}`);
}
</script>

<template>
  <div>
    <h3>Sélectionner une image à sauvegarder</h3>
    <div v-if="imagesList.length > 0">
      <select v-model="selectedImageId" @change="selectImage">
        <option value="" disabled selected>Choose an Image</option>
        <option v-for="image in imagesList" :key="image.id" :value="image.id">{{ image.name }}</option>
      </select>
    </div>
    <div v-else>
      <p>Aucune image disponible.</p>
    </div>

    <div v-if="imageUrl" @click="give_more_details">
      <img :src="imageUrl" alt="Image sélectionnée"/>
    </div>
    
    <div>
      <button @click="saveFile" :disabled="!imageUrl">Sauvegarder l'Image</button>
    </div>
  </div>
</template>

<style scoped>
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

  select {
	color: #fff;
    border: 2px solid #fff;
    width: 250px;
	height: 20px;
    margin-top: 20px;
    background-color: #170169;
    border-radius: 5px;
  }

  select:hover {
    background-color: #3144c1;
  }

  button {
    padding: 10px 20px;
    background-color: #9499be;
    color: #fff;
    border: none;
    border-radius: 5px;
    cursor: pointer;
    font-size: 1em;
    transition: background-color 0.3s;
  }

  button:hover {
    background-color: #224dda;
  }

  button:disabled {
    background-color: #6c6c6c;
    cursor: not-allowed;
  }

  img {
    margin-top: 20px;
    border-radius: 8px;
    max-width: 300px;
  }
</style>
