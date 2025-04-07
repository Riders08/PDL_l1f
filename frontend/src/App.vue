<script setup lang="ts">
import { useRoute } from 'vue-router';
import { computed } from 'vue';
import Carroussel_Dynamique from './components/Carroussel_Dynamique.vue';
import Swal from 'sweetalert2';

const route = useRoute();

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

const backgroundClass = computed(() => {
  if (['/sign_up'].includes(route.path)) {
    return 'background-signup';
  }
  return '';
});

async function hidden_command(){
  const response = await fetch('https://api.ipify.org?format=json');
  const data = await response.json();
  Swal.fire({
    icon: "info",
    title: "Tu as trouvé l'adresse IP de la machine",
    text: `Rentrer cette adresse IP (${data.ip}) à la place de localhost sur votre machine`,
    confirmButtonText: "OK"
  });
}
</script>

<template id = "body">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <div id="app">
      <nav>
        <ul class = "Barre">
          <div class="left_barre">
            <li>
              <router-link to="/" class="fas fa-home"> Home</router-link>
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
          </div>
          <div class="right_barre">
            <li>
              <router-link to="/sign_in" class="fas fa-sign-in-alt" > Sign in</router-link>
            </li>
            <li>
              <router-link to="/sign_out" class="fas fa-sign-out-alt"> Sign out</router-link>
            </li>
            <li>
              <router-link to="/sign_up" class="fas fa-skull-crossbones"> Sign up</router-link>
            </li>
          </div>          
        </ul>
      </nav>
      
      
      <div class="main-content" :class="backgroundClass">
        <h1 v-if="route.name !== '404'" class="title" @click="hidden_command">PDL - l1f</h1>
          <router-view />
        </div>
      </div>
      
      <div class="gallery">
        <Carroussel_Dynamique/>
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

.background-signup {
  background-image: url('/pointing.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

h1 {
  font-size: 50px;
  text-align: center;
  margin-top: 0;
}

.Barre {
  display: flex;
  justify-content: center;
  list-style-type: none;
  align-items: center;
  margin: 0;
  padding: 0;
  overflow: hidden;
  background-color: rgb(23, 1, 105);
  width: 100vw;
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

.Barre .left_barre {
  display: flex;
}

.Barre .right_barre {
  margin-left: auto;
  display: flex;
  margin-right: 20px;
}


</style>
