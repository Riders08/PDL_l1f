<script setup lang="ts">
import { ref } from 'vue';
import { useRoute } from 'vue-router';
import { api } from '../http-api';
import type { ImageType } from '../image';

const route = useRoute();
const imageList = ref<ImageType[]>([]); //Liste des images
const imageId = ref<number>(Number(route.params.id)); // Recupere l'id de l'image en detail
const imageName = ref<string | null>(null); // Stocke le nom de l'image en detail
const imageSrc = ref<string | null>(null); // Recupere les data de l'image en détail

const metadata = ref<any>(null); // Metadonnées

const similarImages = ref<{ id: number; similarity: number; descriptor: string}[]>([]); // Liste des images similaires
const numberParams = ref<number>(0); // paramètres number que l'on souhaite
const descriptorParams = ref<string>('default'); // params descriptor que l'on souhaite

const selectedDescriptor = ref<string>('default'); // type d'images que l'on veut

api.getImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
  };
}).catch(e => console.log(e.message));
  
api.getImageList()
  .then((data) => {
    imageList.value = data.sort((img1, img2) => img1.id - img2.id);
  })
  .catch((e) => {
    console.log(e.message);
  });

api.getSimilarImage(imageId.value, numberParams.value, selectedDescriptor.value) 
  .then(data => {
    similarImages.value = data;
  })
  .catch(e => console.log(e.message));

const isMetadata = ref<boolean>(false); // etat de l'affichage métada
function showMetadonnees(){
  if (isMetadata.value === false){
    isMetadata.value = true;
    api.getMetadonnees(imageId.value) 
    .then(data => {
      metadata.value = data;
    })
    .catch(e => console.log(e.message));
  } else {
    isMetadata.value = !isMetadata.value;
  }
}
function getButtonText_metadata() {
  if (isMetadata.value) {
    return "Masquer les Métadonnées";
  } else {
    return "Afficher les Métadonnées";
  }
}

function showImageOrigin(){
  api.getImage(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showGriser(){
  api.getGriserImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showExtension(){
  api.getExtensionImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showThreshold(){
  api.getImage_Threshold(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showHSV(){
  api.getImage_Teinte(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showModif_Lum(){
  api.getModificationLuminosity(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showFilter(){
  api.getMeanFilterImage(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function applyDescriptor(){
  switch(selectedDescriptor.value){
    case "default":
      showImageOrigin();
      break;
    case "griser":
      showGriser();
      break;
    case "extension":
      showExtension();
      break;
    case "threshold":
      showThreshold();
      break;
    case "hsv":
      showHSV();
      break;
    case "filter":
      showFilter();
      break;
    case "modif_lum":
      showModif_Lum();
      break;
    default:
      console.log("Effet non implémentée...");
  }
}

function ApplicationWithNumber(params :string){
  switch (params){
    case "modif_lum":
      return true;
    case "threshold":
      return true;
    case "hsv":
      return true;
    case "filter":
      return true;
    case "similar":
      return true;
    default:
      return false;
  }
}

function ApplicationWithDescriptor(params: string,descriptor :string){
  if (ApplicationWithNumber(params) && params === "similar"){
    switch (descriptor){
      case "None":
        console.log("Veuillez selectionner une description précise");
        return true;
      case "2D":
        return true;
      case "3D":
        return true;
      default:
        return false;
    }
  }
}

(async () => {
  console.log(imageId.value);
  await api.getImageList();
  console.log(imageList.value.length);
  for(let i = 0 ;i < imageList.value.length;i++){
    if(imageList.value[i].id === imageId.value){
      imageName.value = imageList.value[i].name;
    }
  }
  const response = imageName.value;
  const trueName = response?.split(".");
  if(trueName){
    imageName.value = trueName[0];
  }
})();
</script>

<template>
  <div class="image-detail">
    <h2>Details de l'Image {{ imageName }}</h2>
    
    <div v-if="imageSrc" class="image-container">
      <img :src="imageSrc" alt="Selected Image" />
    </div>

    <select class="option_img" v-model="selectedDescriptor">
      <option value="default">Default</option>
      <option value="griser">Griser</option>
      <option value="extension">Extension</option>
      <option value="modif_lum">Modification luminosité</option>
      <option value="hsv">HSV</option>
      <option value="filter">Filtrage</option>
      <option value="threshold">Threshold</option>
      <option value="similar">Similary Image</option>
    </select>

    <div v-if="ApplicationWithNumber(selectedDescriptor)">
      <label>Number of similar images:
        <input type="number" v-model="numberParams" min="-255" max="360">
      </label>
    </div>

    <div class="similar-images" v-if="ApplicationWithDescriptor(selectedDescriptor,descriptorParams)">
      <label>Descriptor:
        <select v-model="descriptorParams" >
          <option value="default">None</option>
          <option value="2D">2D</option>
          <option value="3D">3D</option>
        </select>
      </label>
    </div>
    <button @click="applyDescriptor">Afficher</button>

    <button @click="showMetadonnees" class="button-meta">
      {{ getButtonText_metadata() }}
    </button>
    <div v-if="isMetadata" class="metadata">
      <h3>Metadata</h3>
      <pre>{{ metadata }}</pre>
    </div>

    <div class="similar-images-list">
      <div v-for="img in similarImages" :key="img.id" class="similar-image">
        <router-link :to="`/image/${img.id}`">
          <p>Image ID: {{ img.id }}</p>
          <p>Similarity Score: {{ img.similarity }}</p>
        </router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
  .image-detail {
	text-align: center;
	padding: 20px;
  }

  .image-container img {
	width: 400px;
	height: auto;
	border-radius: 8px;
  }

  button {
    padding: 10px 20px;
    background-color: #9499be;
    color: #fff;
    border: none;
    border-radius: 5px;
    padding: 10px 20px;
    border-radius: 5px;
    cursor: pointer;
    font-size: 1em;
    transition: background-color 0.3s;
  }

  button:hover {
    background-color: #224dda;
  }

  .metadata {
    background-color: #222;
    padding: 10px;
    border-radius: 8px;
    margin-top: 20px;
    color: #fff;
    /*visibility: hidden;*/
  }

  .similar-images {
	margin-top: 20px;
  }

  .similar-images-list {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
	justify-content: center;
  }

  .similar-image {
	background-color: #444;
	padding: 10px;
	border-radius: 8px;
	text-align: center;
  }

  .similar-image a {
	color: #fff;
	text-decoration: none;
  }

  select {
	  background-color: #170169;
    color: #fff;
    border: 2px solid #fff;
    width: 100px;
    margin-left: 10px;
    margin-right: 30px;
  }

  select:hover {
    background-color: #3144c1;
  }


</style>
