<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRoute } from 'vue-router';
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

// Add this ref to track menu state
const isMenuOpen = ref(false);

// Add this method to be called from ImageDetail
function setMenuOpen(open:boolean) {
  isMenuOpen.value = open;
}

// Expose the method so it can be accessed by other components
defineExpose({
  setMenuOpen
});

api.getImageList()
  .then((data) => {
    imageList.value = data.sort((img1, img2) => img1.id - img2.id);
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
  .catch((e) => {
    console.log(e.message);
  });


</script>

<template>
  <div class="carroussel" :class="{ 'menu-open': isMenuOpen }">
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
    position: fixed;
    bottom: 40px; /* Distance from bottom of page (Y pixels from bottom) */
    left: 0;
    right: 0;
    z-index: 5;
    margin: 0 auto; /* Center horizontally */
    padding-top: 20px; /* Space above carousel (X pixels below content) */
  }

  .carroussel-container {
    display: flex;
    flex-wrap: wrap;
    width: auto;
    margin: 0 auto; /* Center horizontally */
    gap: 16px;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
    padding: 10px;
    overflow: hidden;
    box-shadow: 0 -5px 15px rgba(0, 0, 0, 0.3); /* Add shadow on top to separate from page */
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

  /* When menu is open, move carousel down */
  .carroussel.menu-open {
    bottom: -100px; /* Move it out of view */
  }
  
  /* Optional: show slightly when hovered */
  .carroussel.menu-open:hover {
    bottom: -80px;
  }

</style>
