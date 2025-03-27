<script setup lang="ts">
import { useRoute } from 'vue-router';
import Carroussel_Dynamique from './components/Carroussel_Dynamique.vue';

const route = useRoute();
const isNotFound = route.name === '404';

document.addEventListener("mousedown", (e) => {
  if (e.target){
    const target = e.target as HTMLElement; 
    if (target.classList.contains("fas")) {
      target.style.color = "grey";
    }
  }
})
document.addEventListener("mouseup", (e) => {
  if (e.target){
    const target = e.target as HTMLElement; 
    if (target.classList.contains("fas")) {
      target.style.color = "white";
    }
  }
})
</script>

<template id = "body">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
  <div v-if="!isNotFound">
    <div id="app">
      <nav>
        <ul class = "Barre">
          <li>
            <router-link to="/" class="fas fa-home"> Home</router-link>
          </li>
          <li>
            <router-link to="/gallery" class="fas fa-images"> Gallery</router-link>
          </li>
          <li>
            <router-link to="/import" class="fas fa-upload"> Import</router-link>
          </li>
          <li>
            <router-link to="/save" class="fas fa-download"> Save</router-link>
          </li>
          <li >
            <router-link to="/delete" class="fas fa-trash" > Delete</router-link>
          </li>
          <li>
            <router-link to="/sign_in" class="fas fa-sign-in-alt"> Sign in</router-link>
          </li>
          <li>
            <router-link to="/sign_out" class="fas fa-sign-out-alt"> Sign out</router-link>
          </li>
          <li>
            <router-link to="/sign_up" class="fas fa-skull-crossbones"> Sign up</router-link>
          </li>
        </ul>
      </nav>
      
      
      <div class="main-content">
        <h1 class="title">PDL - l1f</h1>
        <router-view />
      </div>
      
      <div class="gallery">
        <Carroussel_Dynamique/>
      </div>
    </div>
  </div>
  <div v-else>
    <router-view />
  </div>
</template>

<style>
.gallery {
  width: 100%;
  text-align: center;
}
.main-content {
  flex-grow: 1;
}
body, #app {
  margin-top: 200px;
  background-color: #474747;
  margin: 0;
  padding: 0;
  height: 100vh;
  color: #fff;
  justify-content: center;
  min-height: 100vh;
}

h1 {
  font-size: 50px;
  text-align: center;
  margin-top: 0;
}

.Barre {
  list-style-type: none;
  margin: 0;
  padding: 0;
  overflow: hidden;
  background-color: rgb(23, 1, 105);
}
li {
  float: left;
}

li a {
  display: block;
  color: white;
  text-align: center;
  padding: 14px 16px;
  text-decoration: none;
}
.error {
  color: red;
  font-weight: bold;
  list-style-type: none;
  margin-top: 1em;
}
</style>
