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
        confirmButtonText: "OK",
        footer: '<p>Vous pouvez vous connectez juste </p><a href="http://localhost:8181/sign_in">ici</a>'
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
  <div class="all">
    <div class="Sign-up">
      <h3>Create an account</h3>
      <div class="box">
        <div class="username-create">
          <input 
          type="text" 
          class="input"
          placeholder="username"
          v-model="username"
          @input="">
          <button class="help" @click="helpUsername"><i class="fas fa-question-circle"></i></button>
        </div>
        <div class="password-create">
          <input 
          type="password" 
          placeholder="password"
          class="input"
          v-model="password"
          @input="">
          <button class="help" @click="helpPassword"><i class="fas fa-question-circle"></i></button>
        </div>
        <div class="password-verified">
          <input 
          type="password" 
          placeholder="confirm password"
          class="input"
          v-model="password_repeat"
          @input="">
        </div>
      </div>
      <div>
        <button @click="createNewAccount" class="sign">Sign Up</button>
      </div>
    </div>
  </div>
</template>

<style scoped>

  h3 {
    font-size: 1.5em;
    margin-bottom: 15px;
  }

  .all {
    display: flex;
    justify-content: center;
    height: 100vh;
  }

  .help {
    background: none;
    border: none;
    scale: 1.5;
  }

  .Sign-up {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;      
    background-color: rgba(176, 175, 175, 0.8);
    width:auto;
    height: fit-content;
    margin-top: 13%;
    border-radius: 25px;
    padding: 20px;
  }

  select:hover {
    background-color: #3144c1;
  }

  .password-verified {
    width: 1px;
  }

  .sign {
    appearance: none;
    font-size: large;
    color: white;
    background-color: #170169;
    border: #170169 solid;
    margin-top: 10px;
  }

  input {
   margin: 10px;
   /* margin-right: 0px; */
   padding: 5px;
  }
</style>