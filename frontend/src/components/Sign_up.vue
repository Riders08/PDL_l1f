<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import type { UtilisateurType } from '../utilisateur';
import Swal from 'sweetalert2';


//const selectedId = ref<number | null>(null);
const utilisateursList = ref<UtilisateurType[]>([]);
const username = ref<string|"">("");
const password = ref<string|"">("");
const password_repeat = ref<string|"">("");



(async () => {
  await getUtilisateursList();
  console.log("Tu es arrivé sur la page de création de compte,")
  Swal.fire({
    icon: "info", 
    title: "Welcome to your new home!",
    text: "It's necessary to think a good password !",
    confirmButtonText: "OK"
  });
})();


function getUtilisateursList() {
  api.getUtilisateurs().then((data) => {
    utilisateursList.value = data
  }).catch(e => {
    console.log(e.message);
  });
}

function UsernameIsAlreadyUsed(username: string){
  for(let i  = 0 ;i< utilisateursList.value.length;i++){
    if(username === utilisateursList.value[i].username){
      return true;
    }
  }
  return false;
}

function helpUsername() {
  Swal.fire({
      icon: "info", 
      title: "Information",
      text: "Attention, your username cannot be a empty word, it's necessary to have one characters",
      confirmButtonText: "OK"
  });
}

function helpPassword() {
  Swal.fire({
      icon: "info", 
      title: "Information",
      text: "Attention, your password must have at least 5 characters",
      confirmButtonText: "OK"
  });
}


function createNewAccount() {
  if (password.value !== password_repeat.value) {
    Swal.fire({
      icon: "error",
      title: "Oops...",
      text: "Passwords do not match!",
    });
    return;
  }
  if (password.value?.length < 5) {
    Swal.fire({
      icon: "error",
      title: "Oops...",
      text: "Passwords do not match! Check Help",
    });
    return;
  }
  if (username.value.length === 0) {
    Swal.fire({
      icon: "error",
      title: "Invalid Username",
      text: "Please check your username, Check Help",
    });
    return;
  }
  if (UsernameIsAlreadyUsed(username.value)) {
    Swal.fire({
      icon: "error",
      title: "Username already used",
      text: "Please choice an other username",
    });
    return;
  }
  if (password.value.length === 0) {
    Swal.fire({
      icon: "error",
      title: "Invalid Password",
      text: "Please check your password, Check Help",
    });
    return;
  }
  api.createUtilisateur({ username: username.value || "", password: password.value || "" })
    .then(() => {
      Swal.fire({
        icon: "success",
        title: "Account created!", 
        text: "Welcome aboard", 
        confirmButtonText: "OK"
      });
    })
    .catch(e => {
      Swal.fire({
        title:"Error", 
        text: "Couldn't create account: " + e.message, 
        icon:"error"});
    });
}



</script>

<template>
  <div class="Sign_up">
    <h3>Create an account</h3>
    <div>
      <div class="username_create">
        <h4>Create Username</h4>
        <input 
        type="text" 
        class="input"
        v-model="username"
        @input="">
        <button class="help-username" @click="helpUsername">Help</button>
      </div>
      <div class="password_create">
        <h4>Create Password</h4>
        <input 
          type="password" 
          class="input"
          v-model="password"
        @input="">
        <button class="help-password" @click="helpPassword">Help</button>
      </div>
      <div class="password_verified">
        <h4>Repeat a second time your Password</h4>
        <input 
          type="password" 
          class="input"
          v-model="password_repeat"
        @input="">
      </div>
    </div>
      <div>
        <button @click="createNewAccount">Sign Up</button>
      </div>
  </div>
</template>

<style scoped>
  .Sign_up {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 20px;
    text-align: center;
  }

  h3 {
    font-size: 1.5em;
    margin-bottom: 15px;
  }

  select {
    background-color: #170169;
    color: #fff;
    border: 2px solid #fff;
    width: 250px;
    margin-top: 20px;
  }

  select:hover {
    background-color: #3144c1;
  }

  .image-preview {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 20px;
    max-width: 100%;
    height: 300px;
    overflow: hidden; 
  }


  .image-preview img {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
    border-radius: 8px;
  }
</style>