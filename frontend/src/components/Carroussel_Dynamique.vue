<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const imageList = ref<ImageType[]>([]);
const selectedImage = ref<number>(0);
const displayedImages = ref<ImageType[]>([]);

let windowWidth = window.innerWidth;
const imagesInPage = 15;
const imageMovingSpeed = 0.8; // the time it takes for an image to move to the next one (in seconds)
let imageDynamicMovingSpeed = imageMovingSpeed;
let imageSize = Math.floor((windowWidth - 30) / (imagesInPage)) - 4;
const margin = Math.floor(imageSize/20);
// const margin = 0;
imageSize = imageSize - margin * 2;


const carroussel = document.querySelector('.carroussel-container');
carroussel?.addEventListener("click", (e) => {
  console.log(e.target);
})

api.getImageList()
  .then((data) => {
    imageList.value = data.sort((img1, img2) => img1.id - img2.id);
    setInterval(()=>{
      setInterval(() => {
        if (displayedImages.value.length < imagesInPage - 1) {
          for (let i = 0; i < imagesInPage; i++) {
            if (selectedImage.value === imageList.value.length - 1) {
              selectedImage.value = 0;
            } else {
              selectedImage.value++;
            }
            if (imageList.value[selectedImage.value]) {
              const currentImage = imageList.value[selectedImage.value];
              displayedImages.value.push(currentImage);
            }
          }
        } else {
          windowWidth = window.innerWidth;
          if (selectedImage.value === imageList.value.length - 1) {
            selectedImage.value = 0;
          } else {
            selectedImage.value++;
          }
          if (imageList.value[selectedImage.value]) {
            const currentImage = imageList.value[selectedImage.value];
            displayedImages.value.push(currentImage);
            if (displayedImages.value.length > imagesInPage) {
              displayedImages.value.shift();
            }
          }
        }
        let car = document.querySelector(".carroussel");
        if (car != null && car instanceof HTMLElement) {
          if (document.location.pathname == "/") {
            car.style.visibility = "hidden";
          } else {
            car.style.visibility = "visible";
          }
          
        }
      }, imageDynamicMovingSpeed * 1000);
    })
  })
  .catch((e) => {
    console.log(e.message);
  });


</script>

<template>
  <div class="carroussel">
    <div class="carroussel-container">
      <div class="list_img">
        <Image v-for="image in displayedImages "
          :key="image.id"
          :id="image.id"
          class="carrousselImage"
          :style="{ height: `${imageSize}px`, width: `${imageSize}px`, margin: `${margin}px` }"
          />
      </div>
    </div>
  </div>
</template>

<style scoped>

  .carroussel {
    position:sticky;
    bottom: 30px;
  }

  .carroussel-container {
    display: flex;
    flex-wrap: wrap;
    width: auto;
    gap: 16px;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
    padding: 10px;
    overflow: hidden;
  }

  .list_img {
    display: flex;
  }

  .selected-image {
    opacity: 1;
    transform: scale(1.2);
    border: 2px dashed #dc0000;
  }

  .carrousselImage {
    border: 2px solid rgb(59, 59, 59);
  }

  .carrousselImage:hover {
    transform: scale(1.2);
    border: 2px dashed #000000;
  }


</style>
