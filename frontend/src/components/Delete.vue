<script setup lang="ts">
import { ref } from 'vue';
import Swal from 'sweetalert2';
import router from '../router';
import { api } from '../http-api';

const imagesList = ref<any[]>([]);//Listes des images du serveur
const selectedImageId = ref<number | null>(null); // Recupere l'id de l'image à suppr
const imageUrl = ref<string | null>(null); // Stocke l'URL de l'image choisi
const isConnected = ref<boolean>(true);
api.getImageList()
  .then((images) => {
    imagesList.value = images;
  })
  .catch((error) => {
    console.error('Erreur lors de la récupération des images:', error);
  }); // Recuperation des images du serveur via GetImagesList


function getImageToDelete(id: number) {
  if (!isConnected.value) {
    Swal.fire({
      icon: "warning",
      title: "Non connecté",
      text: "Vous devez être connecté pour supprimer une image.",
    });
    return;
  }
  const ImageToDelete = imagesList.value.find(img => img.id === id);
  if(ImageToDelete.name !== "404.jpg"){
    api.deleteImage(id)
      .then(() => {
        imagesList.value = imagesList.value.filter(image => image.id !== id) // Hors de la liste
      if (selectedImageId.value === id){ //check id & si correcte on free tous
        if (imageUrl.value){
          URL.revokeObjectURL(imageUrl.value);
        }
        imageUrl.value = null;
        selectedImageId.value = null;
        Swal.fire({
          position: "top-end",
          title: "Image DETRUITE !",
          text: "L'image a bien été supprimer.",
          icon: "success",
          confirmButtonText: "OK"
        });
      }
      })
      .catch((error) => {
        console.error('Erreur lors du téléchargement de l image:', error);
      });
  }else {
    Swal.fire({
      title: "OUPS...",
      text: "Vous n'avez pas les droits de supprimer cette image",
      icon: "error",
      confirmButtonText: "OK"
    });
    console.log("Vous n'avez pas les droits pour supprimer cette image.");
  }
} // Recupere l'image exacte delete cette derniere


async function selectImage() {
  if (selectedImageId.value !== null) {
    try {
      const imageBlob: Blob = await api.getImage(selectedImageId.value);
      const reader = new FileReader();
      reader.onloadend = () => {
        imageUrl.value = reader.result as string;
      };
      reader.readAsDataURL(imageBlob);
    } catch (error) {
      console.error("Erreur lors de la récupération de l'image", error);
    }
  }
}
// Selectionne l'image que l'on veut delete



function give_more_details(){
  router.push(`image/${selectedImageId.value}`);
}

</script>

<template>
  <div>
    <h3>Sélectionner l'image que vous ne supportez plus</h3>
    <div v-if="imagesList.length > 0">
      <select v-model="selectedImageId" @change="selectImage">
        <option value="" disabled selected>Choose an Image</option>
        <option v-for="image in imagesList" :key="image.id" :value="image.id">{{ image.name }}</option>
      </select>
    </div>
    <div v-else>
      <p>Aucune image ne merite de partir.</p>
    </div>

    <div v-if="imageUrl" @click="give_more_details">
      <img :src="imageUrl" alt="Image sélectionnée"/>
    </div>
    
    <div>
      <button @click="() => {if (selectedImageId) getImageToDelete(selectedImageId);}" :disabled="!imageUrl">Dehors l'Image</button>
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
