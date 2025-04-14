<script setup lang="ts">
import { useRoute } from 'vue-router';
import { ref } from 'vue';
import { api } from './http-api';
import type { ImageType } from './image';
import Carroussel_Dynamique from './components/Carroussel_Dynamique.vue';
import Swal from 'sweetalert2';
import router from './router';
import type { UtilisateurType } from './utilisateur';

const isConnected = ref<boolean>(false);

const route = useRoute();
const imageList = ref<ImageType[]>([]);
const utilisateurList = ref<UtilisateurType[]>([]);
const dynamicBackground = ref<string|null>(null);

(async () => {
  try {
    const [images, status, users] = await Promise.all([
      api.getImageList(),
      api.getStatus(),
      api.getUtilisateurs()
    ]);

    imageList.value = images.sort((img1, img2) => img1.id - img2.id);
    isConnected.value = status.connected;
    utilisateurList.value = users;

    const pointingImg = imageList.value.find(img => img.name === "pointing.jpg");
    if (pointingImg) {
      const blob = await api.getImage(pointingImg.id);
      const reader = new FileReader();
      reader.readAsDataURL(blob);
      reader.onload = () => {
        dynamicBackground.value = reader.result as string;
      };
    }

  } catch (e) {
    console.error("Erreur dans le chargement initial :", e);
  }
})();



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

function update() {
  const username = "admin";
  // Check if already on user_detail page and handle accordingly
  if (route.path.includes('/user_detail')) {
    // Replace current path instead of appending
    router.replace(`/user_detail/${username}`);
  } else {
    // Normal navigation if coming from elsewhere
    router.push(`/user_detail/${username}`);
  }
}



async function hidden_command(){
  const data = "Ce projet a été réalisée par les étudiants Kyrian Balavoine et Lucas Rivoal";
  Swal.fire({
    icon: "info",
    title: "Projet PDL",
    text: `${data}`,
    footer: "Eh oui, ce projet a été fait par deux étudiants et pas trois",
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
            <div v-if="!isConnected">
              <li>  
                <router-link to="/sign_in" class="fas fa-sign-in-alt"> Sign in</router-link>
              </li>
              <li>
                <router-link to="/sign_up" class="fas fa-skull-crossbones"> Sign up</router-link>
              </li>
            </div>
            <div v-if="isConnected">
              <li>
                <router-link to="/sign_out" class="fas fa-sign-out-alt"> Sign out</router-link>
              </li>
              <li>
                <router-link @click="update" to="/user_detail/" class="fas fa-user-secret to-user"> Logo</router-link>
              </li>
            </div>
          </div>
        </ul>
      </nav>
      
      <div class="main-content-wrapper">
        <div class="main-content"
        :style="{
          backgroundImage: route.path === '/sign_up' && dynamicBackground
          ? `url(${dynamicBackground})`
          : '',
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          backgroundRepeat: 'no-repeat'
        }">
        <h1 v-if="route.name !== '404'" class="title" @click="hidden_command">PDL - l1f</h1>
        <router-view />
      </div>
    </div>
    </div>
      <div class="gallery-wrapper">
        <Carroussel_Dynamique/>
      </div>
</template>

<style>
.gallery-wrapper {
  width: 100%;
}

.main-content-wrapper {
  padding-bottom: 150px; /* Make space for carousel */
}

.main-content {
  flex-grow: 1;
  padding-bottom: 120px;
}
body, #app {
  margin-top: 200px;
  background-color: #474747;
  margin: 0;
  padding: 0;
  position: relative;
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
