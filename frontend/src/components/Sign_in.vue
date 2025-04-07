<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import type { UtilisateurType } from '../utilisateur';
import router from '../router';
import Swal from 'sweetalert2';


//const selectedId = ref<number | null>(null);
const utilisateursList = ref<UtilisateurType[]>([]);
const username = ref<string|"">("");
const password = ref<string|"">("");



(async () => {
  await getUtilisateursList();
  console.log("Tu es arrivé sur la page de création de compte,")
})();

function connectionAccount(username: string, password: string){
  if (UsernameNotExist(username)) {
    Swal.fire({
      icon: "error",
      title: "Username does not exist",
      footer: '<p>We couldn t find your account, if you haven t create a account, click </p><a href="http://localhost:8181/sign_up">here</a>',
    });
    return;
  }
  if(UsernameFindButPasswordIncorrect(username,password)){
    Swal.fire({
      icon: "error",
      title: "Password is incorrect",
      text: "Your password is incorrect, the password given is not assign with this username"
    });
    return
  }
  api.getConnection(username,password)
    .then(() => {
      router.push(`utilisateurs/${username}/${password}`);
    }).catch(e => {
      Swal.fire({
        icon: "error",
        title: "Error Connection",
        text: e
      })
    })
}

function getUtilisateursList() {
  api.getUtilisateurs().then((data) => {
    utilisateursList.value = data
  }).catch(e => {
    console.log(e.message);
  });
}

function UsernameNotExist(username: string){
  for(let i  = 0 ;i< utilisateursList.value.length;i++){
    if(username === utilisateursList.value[i].username){
      return false;
    }
  }
  return true;
}

function UsernameFindButPasswordIncorrect(username: string, password: string){
  for(let i = 0;i < utilisateursList.value.length;i++){
    if(username === utilisateursList.value[i].username && password !== utilisateursList.value[i].password){
      return true;
    }
  }
  return false;
}


</script>

<template>
  <div class="Sign_in">
    <h3>Connection in your Account</h3>
    <div>
      <div class="connection_account">
        <h4>Enter your Username</h4>
        <input 
        type="text" 
        class="input"
        v-model="username"
        @input="">
      </div>
      <div class="password_create">
        <h4>Enter your Password</h4>
        <input 
          type="password" 
          class="input"
          v-model="password"
        @input="">
      </div>
    </div>
      <div>
        <button @click="connectionAccount(username, password)">Sign In</button>
      </div>
  </div>
</template>

<style scoped>
  .Sign_in {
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