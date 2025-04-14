<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { api } from '../http-api';
import router from '../router';
import type { ImageType } from '../image';
import Image from './Image.vue';
import Swal from 'sweetalert2';

const route = useRoute();

const isLiked = ref(false);
const isConnected = ref(false);
const newComment = ref('');
const comments = ref<string[]>([]);

const imageList = ref<ImageType[]>([]); //Liste des images
const imageId = ref<number>(Number(route.params.id)); // Recupere l'id de l'image en detail
const imageName = ref<string | null>(null); // Stocke le nom de l'image en detail
const imageSrc = ref<string | null>(null); // Recupere les data de l'image en détail
//Metadonnées
const metadata = ref<any>(null); // Metadonnées
//Similarité d'images
const similarImages = ref<ImageType[]>([]); // Liste des images similaires
const descriptorParams = ref<string>('default'); // params descriptor que l'on souhaite
const paramsDescriptor = ['-----', '2D', '3D'];// Liste des params similaire possible
const numberSimilarImage = ref<number>(0); // nb d'image similaire que l'on veut
//Fonction contraste 
const alpha = ref<number>(0);//paramètres alpha
const beta = ref<number>(0);//paramètres beta
//Fonction qui requit un argument number(threshold,modification luminosité,filter,contraste)
const numberParams = ref<number>(0); // paramètres number que l'on souhaite

//Fonction RGB
const numberParamsRed = ref<number>(0); // paramètres number R que l'on souhaite
const numberParamsGreen = ref<number>(0); // paramètres number G que l'on souhaite
const numberParamsBlue = ref<number>(0); // paramètres number B que l'on souhaite

//Fonction HSV
const numberParamsTeinte = ref<number>(0); // paramètres number teinte que l'on souhaite
const numberParamsSaturation = ref<number>(0); // paramètres number saturation que l'on souhaite
const numberParamsValeur = ref<number>(0); // paramètres number valeur que l'on souhaite

//Fonction miroir
const sens = ref<string>('?');

const Option = ref<string[]>(["default","filters","miroir","mean filter","contraste","pixel","threshold","luminosité","rgb","hsv"])
const filterOption  = ref<string[]>(["griser","extension","ancien","negatif","pixel","prewitt","sobel","sharpen","laplacian"])
const selectedOption = ref<string>('default'); // type d'images que l'on veut


api.getStatus().then(status => {
  isConnected.value = status.connected;
  if (status.connected && status.user) {
    api.getUtilisateurByUsername(status.user).then(user => {
      isLiked.value = user.images_like.some(img => img.id === imageId.value);
    });
  }
});

const toggleLike = async () => {
  if (!isConnected.value) {
    Swal.fire({
      icon: "warning",
      title: "Connexion requise",
      text: "Vous devez être connecté pour liker une image",
    });
    return;
  }

  try {
    await api.likeImage(imageId.value);
    isLiked.value = !isLiked.value;
  } catch (err: any) {
    console.error("Erreur lors du like :", err.message);
    Swal.fire({
      icon: "error",
      title: "Erreur",
      text: "Impossible de mettre à jour le like, réessayez plus tard",
    });
  }
};

const fetchComments = async () => {
  try {
    comments.value = await api.getCommentsForImage(imageId.value);
  } catch (err) {
    console.error("Erreur lors du chargement des commentaires :", err);
  }
};

onMounted(() => {
  fetchComments();
});

const sendComment = async () => {
  if (!isConnected.value) {
    Swal.fire("Vous devez être connecté pour commenter !");
    return;
  }

  try {
    await api.addCommentToImage(imageId.value, newComment.value);
    newComment.value = '';
    fetchComments();
  } catch (err) {
    Swal.fire("Erreur lors de l'envoi du commentaire !");
    console.error(err);
  }
};


api.getImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
  };
}).catch(e => console.log(e.message));
  
api.getImageList()
  .then((data) => {
    imageList.value = data.sort((img1, img2) => img1.id - img2.id);
  })
  .catch((e) => {
    console.log(e.message);
  });

function showSimilary(){
  api.getSimilarImage(imageId.value, numberSimilarImage.value, descriptorParams.value)
  .then(data => {
    console.log(imageId.value);
    console.log(descriptorParams.value);
    console.log(numberSimilarImage.value);
    similarImages.value = data.sort((img1, img2) => img1.id - img2.id);
    console.log("longueur d'image que j'ai recup " + similarImages.value.length);
    for(let i = 0 ;i < similarImages.value.length;i++){
      console.log(similarImages.value[i].name);
    }
    console.log("fin similary image");
  })
  .catch(e => {
    console.log(e.message);
  });
}



const isMetadata = ref<boolean>(false); // etat de l'affichage métadata
function showMetadonnees(){
  if (isMetadata.value === false){
    isMetadata.value = true;
    api.getMetadonnees(imageId.value) 
    .then(data => {
      metadata.value = data;
    })
    .catch(e => console.log(e.message));
  } else {
    isMetadata.value = !isMetadata.value;
  }
}
function getButtonText_metadata() {
  if (isMetadata.value) {
    return "Masquer les Métadonnées";
  } else {
    return "Afficher les Métadonnées";
  }
}

function showImageOrigin(){
  api.getImage(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showGriser(){
  api.getGriserImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showExtension(){
  api.getExtensionImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showNegatif(){
  api.getNegatifImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showAncien(){
  api.getAncienImage(imageId.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showMiroir(){
  api.getMiroirImage(imageId.value, sens.value)
  .then((data: Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    };
  }).catch(e => console.log(e.message));
}

function showThreshold(){
  api.getImage_Threshold(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function showPixel(){
  api.getPixelImage(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function showModif_Lum(){
  api.getModificationLuminosity(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function showModif_Contraste(){
  api.getModifContrasteImage(imageId.value,alpha.value,beta.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showMeanFilter(){
  api.getMeanFilterImage(imageId.value,numberParams.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showHSV(){
  api.getImageTeinteHSV(imageId.value,numberParamsTeinte.value,numberParamsSaturation.value,numberParamsValeur.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showRGB(){
  api.getImageTeinteRGB(imageId.value,numberParamsRed.value, numberParamsGreen.value,numberParamsBlue.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function showPrewitt(){
  api.getImagePrewitt(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function showSobel(){
  api.getImageSobel(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showSharpen(){
  api.getImageSharpen(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}
function showLaplacian(){
  api.getImageLaplacian(imageId.value)
  .then((data : Blob) => {
    const reader = new FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      imageSrc.value = reader.result as string;
    }
  }).catch(e => console.log(e.message));
}

function applyDescriptor(){
  switch(selectedOption.value){
    case "default":
      showImageOrigin();
      break;
    case "griser":
      showGriser();
      break;
    case "extension":
      showExtension();
      break;
    case "ancien":
      showAncien();
      break;
    case "negatif":
      showNegatif();
      break;
    case "prewitt":
      showPrewitt();
      break;
    case "sobel":
      showSobel();
      break;
    case "sharpen":
      showSharpen();
      break;
    case "laplacian":
      showLaplacian();
      break;
    default:
      console.log("Effet non implémentée...");
  }
}

const isOption = ref<boolean>(false); // état de l'affichage de la barre d'option
function showOption(){
  if (isOption.value === false){
    isOption.value = true;
    console.log("La barre est afficher");
  } else {
    isOption.value = !isOption.value;
    console.log("La barre est caché");
  }
}

function enregistrer(){
  if (imageSrc.value) {
    if(imageName.value){

      const fileName = prompt("Entrez le nom du fichier à télécharger :", imageName.value.split(".")[0]);
      if (!fileName){
        Swal.fire({
          icon: "error",
          title: "Save failed !",
          text: "Veuiller rentrer un nom correcte pour enregistrer une image",
          confirmButtonText: "OK"
        });
        return;
      }
      const link = document.createElement('a');
      link.href = imageSrc.value;
      link.download = imageName.value + ".jpg";
      link.click();
      Swal.fire({
        position: "top-end",
        icon: "success",
        title: "Téléchargement réussi !",
        text: "Votre image modifiée a bien été enregistrée.",
        confirmButtonText: "OK"
      });
    }
  }
}

(async () => {
  await api.getImageList();
  for(let i = 0 ;i < imageList.value.length;i++){
    if(imageList.value[i].id === imageId.value){
      imageName.value = imageList.value[i].name;
    }
  }
  const response = imageName.value;
  const trueName = response?.split(".");
  if(trueName){
    imageName.value = trueName[0];
  }
})();

onMounted(async () => {
  const status = await api.getStatus();
  if (status.connected && status.user) {
    const user = await api.getUtilisateurByUsername(status.user);
    isLiked.value = user.images_like.some(img => img.id === imageId.value);
  }
});

const isSelect = ref<boolean>(false);
function takeOption(option: string) {
  if (isSelect.value === false){
    selectedOption.value = option;
    isSelect.value = true;
  } else if (isSelect.value === true && selectedOption.value !== option){
    selectedOption.value = option;
  } else{
    isSelect.value = !selectedOption.value;
  }
  applyDescriptor();
}
const saturationBackground = computed(() => {
  return `linear-gradient(to right, hsl(${numberParamsTeinte.value}, 0%, 50%), hsl(${numberParamsTeinte.value}, 100%, 50%))`;
});

const valueBackground = computed(() => {
  return `linear-gradient(to right, #000, hsl(${numberParamsTeinte.value}, ${numberParamsSaturation.value * 100}%, 50%))`;
});

function fetchImageData() {
  api.getImage(imageId.value)
    .then((data: Blob) => {
      const reader = new FileReader();
      reader.readAsDataURL(data);
      reader.onload = () => {
        imageSrc.value = reader.result as string;
      };
    }).catch(e => console.log(e.message));

  api.getImageList()
    .then((data) => {
      imageList.value = data.sort((img1, img2) => img1.id - img2.id);
    })
    .catch((e) => {
      console.log(e.message);
    });
}


function give_more_details(id: number) {
  router.push({ name: 'details', params: { id } });
}

watch(() => route.params.id, (newId) => {
  imageId.value = Number(newId);
  router.replace({ name: 'imageDetail', params: { id: newId } })
    .then(() => {
      fetchImageData();
      similarImages.value = [];
    });
  setTimeout(() => {
    location.reload();
  }, 100);
});

fetchImageData();
</script>

<template>
  <h2 class="name">Details de l'Image {{ imageName }}</h2>
  <div class="image-detail">
    <div v-if="imageSrc" class="image-container">
      <img :src="imageSrc" alt="Selected Image"/>
    </div>
    <div v-if="isOption" class="option-container">
      <div v-for="option in Option" :key="option" class="option-name" :class="{'active': selectedOption === option }" @click="takeOption(option)">
        {{ option }}
      </div>
      <transition name="slide">
        <div v-if="selectedOption === 'filters'" class="sub-options">
          <div v-for="option in filterOption" :key="option" class="option-name" :class="{'active': selectedOption === option }" @click="takeOption(option)">
            {{ option }}
          </div>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'mean filter'" class="sub-options">
          <label>Valeur Filtrage :</label>
          <input type="number" v-model="numberParams" min="0" max="100" />
          <button @click="showMeanFilter" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>

      <transition name="slide">
        <div v-if="selectedOption === 'contraste'" class="sub-options">
          <label>Valeur Contraste :</label>
          <input type="number" v-model="alpha" min="0" max="3" />
          <input type="number" v-model="beta" min="-50" max="50" />
          <button @click="showModif_Contraste" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'threshold'" class="sub-options">
          <label>Threshold : {{ numberParams }}</label>
          <input type="range" v-model.number="numberParams" min="0" max="255" class="slider-bw">
          <button @click="showThreshold" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'pixel'" class="sub-options">
          <label>Pixel : {{ numberParams }}</label>
          <input type="range" v-model.number="numberParams" min="0" max="255" class="slider-bw">
          <button @click="showPixel" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'miroir'" class="sub-options">
          <label>Miroir : {{ sens }}</label>
          <div>
            <button @click="sens = 'horizontal'">Horizontal</button>
            <button @click="sens = 'vertical'">Vertical</button>
          </div>
          <button @click="showMiroir" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'luminosité'" class="sub-options">
          <label>Luminosité : {{ numberParams }}</label>
          <input type="range" v-model.number="numberParams"  min="-255" max="255" class="slider-bw">
          <button @click="showModif_Lum" class="button-print" :class="{active: isSelect}">Afficher</button>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'rgb'" class="sub-options">
          <div class="slider">
            <label>R: {{ numberParamsRed }}</label>
            <input type="range" v-model.number="numberParamsRed" min="0" max="255" class="slider-red">
            <label>G: {{ numberParamsGreen }}</label>
            <input type="range" v-model.number="numberParamsGreen" min="0" max="255" class="slider-green">
            <label>B: {{ numberParamsBlue }}</label>
            <input type="range" v-model.number="numberParamsBlue" min="0" max="255" class="slider-blue">
          </div>
          <div class="sub-options-2">
            <button @click="showRGB" class="button-print" :class="{active: isSelect}">Afficher</button>
            <div class="color-block"
              :style="{background: `rgb(${numberParamsRed}, ${numberParamsGreen}, ${numberParamsBlue})`}">
            </div>
          </div>
        </div>
      </transition>
      <transition name="slide">
        <div v-if="selectedOption === 'hsv'" class="sub-options">
          <div class="slider">
          <label>H: {{ numberParamsTeinte }}</label>
          <input type="range" v-model.number="numberParamsTeinte" min="0" max="360" class="slider-hue">

          <label>S: {{ numberParamsSaturation }}</label>
          <input 
            type="range" 
            v-model.number="numberParamsSaturation" 
            step="0.01" 
            min="0.0" 
            max="1.0" 
            class="slider-saturation"
            :style="{ background: saturationBackground }">

          <label>V: {{ numberParamsValeur }}</label>
          <input 
            type="range" 
            v-model.number="numberParamsValeur" 
            step="0.01" 
            min="0.0" 
            max="1.0" 
            class="slider-value"
            :style="{ background: valueBackground }">
        </div>
        <div class="sub-options-2">
          <button @click="showHSV" class="button-print" :class="{active: isSelect}">Afficher</button>
          <div class="color-block"
            :style="{background: `hsl(${numberParamsTeinte}, ${numberParamsSaturation * 100}%, ${numberParamsValeur * 50}%)`}">
            
          </div>
        </div>
      </div>
      </transition>
    </div>
  </div>

  <div class="button">
    <button @click="showOption" class="button-option" :class="{active: isOption}">Option</button>
    <button @click="showMetadonnees" class="button-metadata" :class="{active: isMetadata}">
      {{ getButtonText_metadata() }}
    </button>
    <button @click="toggleLike">
      <span v-if="isLiked">💔 Je n'aime plus</span>
      <span v-else>❤️ J'aime</span>
    </button>
    <button class="button-enregistrer" @click="enregistrer">Save</button>
  </div>

  <div v-if="isMetadata" class="metadata">
    <h3>Metadonnées de l'image {{ imageName }} </h3>
    <pre v-for="(argument, index) in metadata" :key="index" class="element-data">
        <strong>ID:</strong> {{ argument.id }}<br>
        <strong>Nom:</strong>  {{ argument.name }}<br>
        <strong>Type:</strong> {{ argument.type }}<br>
        <strong>Taille:</strong> {{ argument.size }}<br>
    </pre>
  </div>

  <div class="similar-images">
    <div class="similar-images-box">
      <button class="button" @click="showSimilary">Afficher les images similaires</button>
      <select v-model="descriptorParams">
        <option value="" disabled selected>Choose a description</option>
        <option v-for="desc in paramsDescriptor" :key="desc" :value="desc">{{ desc }}</option>
      </select>    
      <input v-model.number="numberSimilarImage" min="0" max="10">
    </div>
      <div class="gallery-container">
        <Image 
        v-for="image in similarImages" 
        :key="image.id + '_' + descriptorParams"
        :id="image.id" 
        @click="give_more_details(image.id)"
        />
      </div>
  </div>
  <div class="comment-section">
    <h3>Commentaires</h3>
    <div v-if="comments.length === 0">
      <p>Aucun commentaire pour le moment.</p>
    </div>
    <ul>
      <li v-for="(c, i) in comments" :key="i" class="comment">{{ c }}</li>
    </ul>
    <div v-if="isConnected" class="comment-form">
      <input v-model="newComment" placeholder="Écris un commentaire..." />
      <button @click="sendComment">Envoyer</button>
    </div>
  </div>
</template>

<style scoped>
  .name {
    text-align: center;
  }
  .image-detail {
	  text-align: center;
    align-items: center;
    justify-items: center;
    justify-content: center;
    display:flex;
    flex-direction: row;
  }

  .image-container img {
    min-height: 400px;
    max-height: 400px;
    border-radius: 8px; 
  }

  .gallery-container {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    justify-content: center;
    background-color: rgb(123, 135, 145);
    border: 5px solid rgb(79, 91, 92);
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


  .option-container {
    display: flex;
    align-items: center;
    flex-direction: column;
    gap: 10px;
    background-color: rgb(115, 115, 115);
    padding: 15px;
    border-radius: 10px;
    width: 330px;
  }


  .option-name {
    color: white;
    padding: 5px;
    min-width: 90%;
    max-width: 90%;
    background-color: #9499be;
    border: rgb(0, 0, 0) 2px solid;
    min-width: 250px;
    cursor: pointer;
    border-radius: 5px;
  }

  .option-name:hover {
    background-color:#224dda;
    scale: 1.09;
  }

  .option-name:active {
    scale: 1.2;
    background-color: #970606;
    color: black; 
    font-weight: bold;
  }

  .sub-options {
    border: rgb(0, 0, 0) 2px solid;
    background-color: #224dda;
    padding: 8px;
  }

  .button {
    justify-content: center;
    display: flex;
    gap: 20px;
  }

  input{
    margin-right: 4px;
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
    background-color: #5c5e64;
  }

  .button-option.active {
    background-color: #224dda;
  }
  .button-metadata.active {
    background-color: #224dda;
  }

  .like-btn {
    padding: 0.5rem 1rem;
    font-size: 1.2rem;
    background-color: #9499be;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  .button-metadata.active {
    background-color: #224dda;
  }

  .like-btn.liked {
    background-color: #ffaaaa;
  }
  .comment-section {
    margin-top: 30px;
    background-color: #2c2c2c;
    padding: 20px;
    border-radius: 10px;
    color: white;
  }

  .comment {
    background-color: #444;
    padding: 10px;
    border-radius: 5px;
    margin-bottom: 8px;
  }

  .comment-form input {
    padding: 8px;
    width: 60%;
    margin-right: 10px;
    border-radius: 5px;
    border: none;
  }

  .comment-form button {
    background-color: #224dda;
    color: white;
  }


  .metadata {
    background-color: #222;
    justify-items: center;
    padding: 25px;
    border-radius: 8px;
    margin-top: 25px;
    color: #fff;
    max-width: 500px;
    margin-left: auto;
    margin-right: auto;
  }
  .element-data {
    display: flex;
    flex-direction: column;
    align-items:center;
  }

  .element-data strong {
      width: 400px;
      color: #224dda;
  }


  .similar-images {
	  margin-top: 20px;
    display: flex;
    text-align: center;
    align-items: center;
    align-content: center;
    justify-content: center;
    justify-items: center;
    flex-direction: column;
  }

  .similar-images-list {
    display: flex;
    max-width: 100vh;
  }
  
  .similar-images-box {
    display: flex;
    gap: 10px;
  }

  .similar-image a {
	color: #fff;
	text-decoration: none;
  }

  select {
	  background-color: #170169;
    color: #fff;
    border: 2px solid #fff;
    width: 100px;
    margin-left: 10px;
    margin-right: 30px;
  }

  input[type="range"] {
    appearance: none;
    width: 100%;
    height: 8px;
    border-radius: 5px;
    /* background-color: red; */
  }

  .slider {
    display: flex;
    flex-direction: column;
  }

  .slider-bw {
    background: linear-gradient(to right, black, white);
  }

  .slider-red {
    background: linear-gradient(to right, black, red);
  }

  .slider-green {
    background: linear-gradient(to right, black, green);
  }

  .slider-blue {
    background: linear-gradient(to right, black, blue);
  }

  .slider-hue {
    background: linear-gradient(to right, red, yellow, green, cyan, blue, magenta, red);
  }

  .sub-options-2 {
    display: flex;
  }

  .color-block {
    width: 50%;
    border: solid 5px black;
  }
</style>