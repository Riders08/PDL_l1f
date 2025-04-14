import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';
import type { UtilisateurType } from './utilisateur';

const instance = axios.create({
  baseURL: "/",
  withCredentials: true,
  timeout: 0,
});

instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, param: {}) => instance.get(url, param).then(responseBody),
  post: (url: string, body: {}) => instance.post(url, body, { headers: { "Content-Type": "multipart/form-data" } }).then(responseBody),
  put: (url: string, body: {}) => instance.put(url, body).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const getStatus = async (): Promise<{ connected: boolean; user?: string }> => {
  try {
    const res = await instance.get<string>('/status');
    return {
      connected: true,
      user: res.data,
    };
  } catch (err: any) {
    if (err.response?.status === 401) {
      return { connected: false };
    }
    throw err;
  }
};

export const api = {
  getStatus,
  getDeconnection: (): Promise<void> => { return requests.post('logout', {}).then(() => {localStorage.removeItem('authToken');localStorage.removeItem('connectedUsername');});},
  getConnection: (username: string, password: string) => requests.get(`login/${username}/${password}`,{}),  
  getUtilisateurs: (): Promise<UtilisateurType[]> => requests.get('utilisateurs', {}),
  getUtilisateurByUsername: (username: string): Promise<UtilisateurType> => instance.get(`/utilisateur/${username}`).then(responseBody),  
  getUtilisateur: (id: number): Promise<Blob> => requests.get(`utilisateurs/${id}`, { responseType: "blob" }),
  createUtilisateur: (data: { username: string; password: string }): Promise<UtilisateurType> => { const params = new URLSearchParams(); params.append('username', data.username);params.append('password', data.password);return instance.post('utilisateurs', params, { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }).then(responseBody);},
  deleteUtilisateur: (id: number): Promise<void> => requests.delete(`utilisateurs/${id}`),
  getImageList: (): Promise<ImageType[]> => requests.get('images', {}),
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  likeImage: (id: number): Promise<string> => instance.post(`images/${id}/like`, null, {headers: { 'Content-Type': 'application/x-www-form-urlencoded' }}).then(responseBody),
  addCommentToImage: (id: number, comment: string): Promise<string> => { const params = new URLSearchParams(); params.append('comment', comment); return instance.post(`images/${id}/comments`, params, { headers: { 'Content-Type': 'application/x-www-form-urlencoded' }}).then(responseBody); },
  getCommentsForImage: (id: number): Promise<string[]> => instance.get(`images/${id}/comments`).then(response => response.data),  
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImage: (id: number, N: number, descr: string): Promise<ImageType[]> => requests.get(`images/${id}/similar?number=${N}&descriptor=${descr}`, {}),
  getGriserImage: (id: number): Promise<Blob> => requests.get(`images/${id}/griser`, { responseType: "blob" }),
  getExtensionImage: (id: number): Promise<Blob> => requests.get(`images/${id}/ext`, { responseType: "blob" }),
  getMetadonnees: (id: number): Promise<ImageType[]> => requests.get(`/images/${id}/metadonnees`, {}),
  getRotateImage: (id: number, deg: number): Promise<Blob> => requests.get(`images/${id}/rotate?degres=${deg}`, { responseType: "blob" }),
  getRecadrerImage: (id: number, x: number, y: number, width: number, height:number): Promise<Blob> => requests.get(`images/${id}/recadrer?x=${x}&y=${y}&width=${width}&height=${height}`, { responseType: "blob" }),
  getMeanFilterImage: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/filter?number=${N}`, { responseType: "blob" }),
  getPixelImage: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/pixel?number=${N}`, { responseType: "blob" }),
  getModifContrasteImage: (id: number, alpha: number, beta: number): Promise<Blob> => requests.get(`images/${id}/contraste?alpha=${alpha}&beta=${beta}`, { responseType: "blob" }),
  getModificationLuminosity: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/modif_lum?number=${N}`, { responseType: "blob" }),
  getImage_Threshold: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/threshold?number=${N}`, { responseType: "blob" }),
  getImageTeinteHSV: (id: number, H: number, S: number, V: number): Promise<Blob> => requests.get(`images/${id}/hsv?teinte=${H}&saturation=${S.toFixed(2)}&valeur=${V.toFixed(2)}`, { responseType: "blob" }),
  getImageTeinteRGB: (id: number, RED: number, GREEN: number, BLUE: number): Promise<Blob> => requests.get(`images/${id}/rgb?red=${RED}&green=${GREEN}&blue=${BLUE}`, { responseType: "blob" }),
  getNegatifImage: (id: number): Promise<Blob> => requests.get(`images/${id}/negatif`, { responseType: "blob" }),
  getAncienImage: (id: number): Promise<Blob> => requests.get(`images/${id}/ancien`, { responseType: "blob" }),
  getMiroirImage: (id: number, sens: string): Promise<Blob> => requests.get(`images/${id}/miroir=${sens}`, { responseType: "blob" }),
  getImagePrewitt: (id: number): Promise<Blob> => requests.get(`images/${id}/prewitt`, { responseType: "blob" }),
  getImageSobel: (id: number): Promise<Blob> => requests.get(`images/${id}/sobel`, { responseType: "blob" }),
  getImageSharpen: (id: number): Promise<Blob> => requests.get(`images/${id}/sharpen`, { responseType: "blob" }),
  getImageLaplacian: (id: number): Promise<Blob> => requests.get(`images/${id}/laplacian`, { responseType: "blob" }),
};
