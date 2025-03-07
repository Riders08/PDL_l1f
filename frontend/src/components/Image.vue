<script setup lang="ts">
import { ref } from 'vue';
import router from '../router';
import { api } from '../http-api';

const props = defineProps<{ id: number }>();

const imageSrc = ref<string | null>(null);


api.getImage(props.id)
  .then((data: Blob) => {
    const reader = new window.FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  })
  .catch(e => {
    console.log(e.message);
  });

function give_more_details(){
  router.push(`/image/${props.id}`)
}
</script>

<template>
  <div class="image" @click="give_more_details">
    <img v-if="imageSrc" :src="imageSrc" alt="Image" />
  </div>
</template>

<style scoped>
  .image {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 200px;
    height: 200px;
    overflow: hidden;
    position: relative;
    border-radius: 8px;
    background-color: #000;
    cursor: pointer;
  }

  .image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 8px;
    transition: transform 0.2s ease-in-out;
  }

  .image:hover img {
    transform: scale(1.1);
  }
</style>