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
  for(let i = 0 ;i< utilisateursList.value.length;i++){
    console.log("Utilisateurs => ");
    console.log(utilisateursList.value[i].username);
  }
  console.log("Tu es arrivé sur la page de création de compte,")
})();

function connectionAccount(username: string, password: string){
  console.log(username + password);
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
    return;
  }
  api.getConnection(username, password)
  .then((user) => {
    console.log(username);
    console.log("Login réussi :", user);
    localStorage.setItem("authToken",user.token);
    router.push(`utilisateurs/${username}`);
  })
  .catch(e => {
    Swal.fire({
      icon: "error",
      title: "Error Connection",
      text: e.message
    });
  });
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
  <div class="all">
    <div class="Sign-in">
      <h3>Connection to your account</h3>
      <div>
        <div class="connection_account">
          <input 
          type="text" 
          class="input"
          v-model="username"
          placeholder="username"
          @input="">
        </div>
        <div class="password_create">
          <input 
          type="password" 
          class="input"
          v-model="password"
          placeholder="password"
          @input="">
        </div>
      </div>
      <div>
        <button @click="connectionAccount(username, password)" class="sign">Sign In</button>
      </div>
    </div>
  </div>
</template>

<style scoped>

.all {
    display: flex;
    justify-content: center;
    height: 100vh;
  }

  .Sign-in {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;      
    background-color: rgba(176, 175, 175, 0.8);
    width:auto;
    height: fit-content;
    border-radius: 25px;
    padding: 20px;
  }

  h3 {
    font-size: 1.5em;
    margin-bottom: 15px;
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