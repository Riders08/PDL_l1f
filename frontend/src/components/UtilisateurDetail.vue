<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { api } from '../http-api';
import type { UtilisateurType } from '../utilisateur';
import type { ImageType } from '../image';
import router from '../router';
import Swal from 'sweetalert2';

const route = useRoute();
const utilisateur = ref<UtilisateurType | null>(null);
const imageListUtilisateur = ref<ImageType[]>([]);

// Récupérer l'utilisateur à partir de l'API
const getUtilisateurDetails = async () => {
  const username = route.params.username as string;
  try {
    const data = await api.getUtilisateurs(); // Récupérer tous les utilisateurs
    utilisateur.value = data.find(u => u.username === username) || null;
    if (utilisateur.value) {
      api.getImageList()
.then((data) => {
    imageListUtilisateur.value = data.filter(image =>
      image.user_id === utilisateur.value?.id)
    console.log(imageListUtilisateur.value);
    
    })
.catch(e => {
  console.log(e.message);
});
    }
  } catch (error) {
    console.error("Erreur de récupération des utilisateurs:", error);
  }
};





function logout() {
  api.getDeconnection()
    .then(() => {
      localStorage.removeItem('authToken');
      localStorage.removeItem('connectedUsername');
      Swal.fire({
        icon: "success",
        title: "You have been logged out successfully.",
        confirmButtonText: "OK"
      });
      router.push('/');
    })
    .catch(e => {
      Swal.fire({
        icon: "error",
        title: "Error",
        text: `There was an issue logging out :\n ${e}`
      });
      console.log(e.message());
    });
}

onMounted(() => {
  const token = localStorage.getItem("authToken");
  if (!token) {
    router.push("/sign_in");
  } else {
    getUtilisateurDetails();
  }
});
</script>

<template>
  <div class="user">
    <h3>Welcome on your account</h3>
    <button @click="logout">Deconnection</button>
    <div class="gallery_user">
      <div class="gallery-container">
        <Image v-for="image in imageListUtilisateur" :id="image.id" :key="image.id" class="galleryImage" />
      </div>
    </div>
  </div>
</template>

<style scoped>
  .user {
    display:flex;
    width: 100%;
  }
  .gallery_user {
    flex: 1;
    min-width: 0;
  }

  .gallery-container {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    justify-content: center;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
  }

  div {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    gap: 16px;
    padding: 20px;
  }

  h3 {
    font-size: 1.5em;
    margin-bottom: 10px;
  }

  .gallery-container :deep(.image) {
    margin: 8px;
    border-radius: 8px;
  }
  .galleryImage {
    margin: 5px;
    margin-top: 20px;
    border: 2px solid rgb(59, 59, 59);
  }

  img {
    margin-top: 20px;
    border-radius: 8px;
    max-width: 300px;
  }
</style>
