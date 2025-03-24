<script setup lang="ts">
import { ref } from 'vue';
import { useRoute } from 'vue-router';
import { api } from '../http-api';

const route = useRoute();
const imageId = ref<number>(Number(route.params.id)); // Recupere l'id de l'image en detail

const imageSrc = ref<string | null>(null); // Recupere les data de l'image
const metadata = ref<any>(null); // Metadonnées
const similarImages = ref<{ id: number; similarity: number; descriptor: string}[]>([]); // Liste des images similaires
const selectedDescriptor = ref<string>('default'); // description possible
const numberOfSimilarImages = ref<number>(5); // nombre d'images similaires que l'on souhaite


  api.getImage(imageId.value)
    .then((data: Blob) => {
      const reader = new FileReader();
      reader.readAsDataURL(data);
      reader.onload = () => {
        imageSrc.value = reader.result as string;
      };
    }).catch(e => console.log(e.message));

  function showMetadonnees(){
    api.getMetadonnees(imageId.value) 
    .then(data => {
      metadata.value = data;
    })
    .catch(e => console.log(e.message));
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

  api.getSimilarImage(imageId.value, numberOfSimilarImages.value, selectedDescriptor.value) 
    .then(data => {
      similarImages.value = data;
    })
    .catch(e => console.log(e.message));

  /*let button_metadata = document.querySelector(".button-meta");
  let metadata_container = document.querySelector(".metadata");
  console.log(metadata_container);
  
  let meta_visibility = false;

  button_metadata?.addEventListener("mousedown",()=> {
    if (button_metadata == null || metadata_container == null) {
      metadata_container = document.querySelector(".metadata");
      button_metadata = document.querySelector(".button-meta");
    }
    if (meta_visibility = true){
      meta_visibility = false ;
      metadata_container.style.visibility = "hidden";
    }
    else {
      meta_visibility = true;
      metadata_container.style.visibility = "visible";
    }
  })*/
</script>

<template>
  <div class="image-detail">
    <h2>Details de l'Image {{ imageId }}</h2>
    
    <div v-if="imageSrc" class="image-container">
      <img :src="imageSrc" alt="Selected Image" />
    </div>

    <button @click="showGriser">BLACK&WHITE</button>

    <button @click="showMetadonnees" class="button-meta">Affichez</button>    

    <div v-if="metadata" class="metadata">
      <h3>Metadata</h3>
      <pre>{{ metadata }}</pre>
    </div>


    <div class="similar-images">
      <h3>Images Similaires</h3>
      <label>Descriptor:
        <select v-model="selectedDescriptor" >
          <option value="default">None</option>
          <option value="2D">2D</option>
          <option value="3D">3D</option>
        </select>
      </label>

      <label>Number of similar images:
        <input type="number" v-model="numberOfSimilarImages" min="1" max="100">
      </label>

      
      <div class="similar-images-list">
        <div v-for="img in similarImages" :key="img.id" class="similar-image">
          <router-link :to="`/image/${img.id}`">
            <p>Image ID: {{ img.id }}</p>
            <p>Similarity Score: {{ img.similarity }}</p>
          </router-link>
        </div>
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
