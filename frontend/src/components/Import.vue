<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import Swal from 'sweetalert2';

const target = ref<HTMLInputElement>();
const isConnected = ref<boolean>(true)
function submitFile() {
  if (!isConnected.value) {
    Swal.fire({
      icon: "warning",
      title: "Non connecté",
      text: "Vous devez être connecté pour importer une image.",
    });
    return;
  }
  if (target.value !== null && target.value !== undefined && target.value.files !== null) {
    const file = target.value.files[0];
    if (file === undefined){
      Swal.fire({
          icon: "error", 
          title: "Importation failed!",
          text: "Veuiller rentrer une image valide!",
          confirmButtonText: "OK"
      });
      return;
    }
    let formData = new FormData();
    formData.append("file", file);
    api.createImage(formData).then(() => {
      if (target.value !== undefined)
        target.value.value = '';
        Swal.fire({
          position: "top-end",
          icon: "success",
          title: "Importation success !",
          text: "L'importation a été réalisé avec succès, prenez plaisir à la retrouver sur notre site ;)",
          confirmButtonText: "OK"
        });
    }).catch(e => {
      console.log(e.message);
    });
  }
}

function helpExtension(){
  Swal.fire({
    icon: "question",
    title: "IMPORTANT",
    text: "'.jpg','.png','.jpeg','.gif' sont les seules extensions valides",
    confirmButtonText: "OK"
  });
}

function handleFileUpload(event: Event) {
  target.value = (event.target as HTMLInputElement);
}

(async () => {
  Swal.fire({
    icon: "info",
    title: "Informations importante",
    text: "Si vous souhaitez importer une image, cette dernière doit avoir une extension valide",
    confirmButtonText: "OK"
  });
})();
</script>

<template>
  <div>
    <h3>Import image</h3>
    <button class="help-button" @click="helpExtension">Help</button>
    <div>
      <input type="file" id="file" ref="file" @change="handleFileUpload" />
    </div>
    <div>
      <button @click="submitFile">Envoyer</button>
    </div>
  </div>
</template>

<style scoped>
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

  input[type="file"] {
    margin-top: 10px;
    padding: 8px;
    background-color: #1a1a1a; 
    border: 2px solid #fff;
    color: #fff;
    border-radius: 5px;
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

  button:disabled {
    background-color: #6c6c6c;
    cursor: not-allowed;
  }

  .help-button{
  position: absolute;
  top: 50px;
  right: 5px;
  padding: 10px 20px;
  background-color: #224dda;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  }
</style>
