<script setup lang="ts">
import Carroussel_Dynamique from './components/Carroussel_Dynamique.vue';
</script>

<template id = "body">
  <div id="app">
    <nav>
      <ul class = "Barre">
        <li>
          <router-link to="/">Home</router-link>
        </li>
        <li>
          <router-link to="/gallery">Gallery</router-link>
        </li>
        <li>
          <router-link to="/import">Import</router-link>
        </li>
        <li>
          <router-link to="/save">Save</router-link>
        </li>
        <li>
          <router-link to="/delete">Delete</router-link>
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
</template>

<style>
.gallery {
  bottom: 0;
  width: 100%;
  background-color: #333;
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
  background-color: #170169;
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
