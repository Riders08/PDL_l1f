<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';

const target = ref<HTMLInputElement>();

function submitFile() {
  if (target.value !== null && target.value !== undefined && target.value.files !== null) {
    const file = target.value.files[0];
    if (file === undefined)
      return;
    let formData = new FormData();
    formData.append("file", file);
    api.createImage(formData).then(() => {
      if (target.value !== undefined)
        target.value.value = '';
    }).catch(e => {
      console.log(e.message);
    });
  }
}

function handleFileUpload(event: Event) {
  target.value = (event.target as HTMLInputElement);
}
</script>

<template>
  <div>
    <h3>Upload image</h3>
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
</style>
