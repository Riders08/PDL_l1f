<script setup lang="ts">
import { ref } from 'vue';
import { useRoute } from 'vue-router';
import { api } from '../http-api';

const route = useRoute();
const imageId = ref<number>(Number(route.params.id)); // Recupere l'id de l'image en detail

const imageSrc = ref<string | null>(null); // Recupere les data de l'image
const metadata = ref<any>(null); // Metadonnées
const similarImages = ref<{ id: number; similarity: number }[]>([]); // Liste des images similaires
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


  /*api.getImageMetadata(imageId.value) // fictif meme si on peux pas vraiment faire autrement
    .then(data => {
      metadata.value = data;
    })
    .catch(e => console.log(e.message));*/


  /*api.getSimilarImages(imageId.value, numberOfSimilarImages.value, selectedDescriptor.value) // fictif a voir
    .then(data => {
      similarImages.value = data;
    })
    .catch(e => console.log(e.message));*/

</script>

<template>
  <div class="image-detail">
    <h2>Details de l'Image {{ imageId }}</h2>
    
    <div v-if="imageSrc" class="image-container">
      <img :src="imageSrc" alt="Selected Image" />
    </div>

    <div v-if="metadata" class="metadata">
      <h3>Metadata</h3>
      <pre>{{ metadata }}</pre>
    </div>

    <div class="similar-images">
      <h3>Images Similaires</h3>
      <label>Descriptor:
        <select v-model="selectedDescriptor" >
          <option value="default">None</option>
          <option value="default">2D</option>
          <option value="default">3D</option>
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

  .metadata {
	background-color: #222;
	padding: 10px;
	border-radius: 8px;
	margin-top: 20px;
	color: #fff;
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
