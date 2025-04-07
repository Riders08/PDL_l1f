import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';
import type { UtilisateurType } from './utilisateur';

const instance = axios.create({
  baseURL: "/",
  timeout: 0,
});

const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, param: {}) => instance.get(url, param).then(responseBody),
  post: (url: string, body: {}) => instance.post(url, body, { headers: { "Content-Type": "multipart/form-data" }, }).then(responseBody),
  put: (url: string, body: {}) => instance.put(url, body).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const api = {
  getConnection: (username: string, password: string): Promise<Blob> => requests.get(`utilisateurs/${username}/${password}`, { responseType: "blob" }),
  getUtilisateurs:(): Promise<UtilisateurType[]> => requests.get('utilisateurs', {}), 
  getUtilisateur: (id: number): Promise<Blob> => requests.get(`utilisateurs/${id}`, { responseType: "blob" }),
  createUtilisateur: (data: { username: string; password: string }): Promise<UtilisateurType> => {const params = new URLSearchParams(); params.append('username', data.username); params.append('password', data.password); return instance.post('utilisateurs', params, { headers: { 'Content-Type': 'application/x-www-form-urlencoded' },}).then(responseBody);},
  deleteUtilisateur: (id: number): Promise<void> => requests.delete(`utilisateurs/${id}`),
  getImageList: (): Promise<ImageType[]> => requests.get('images', {}),
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImage: (id: number, N: number, descr: string): Promise<ImageType[]> => requests.get(`images/${id}/similar?number=${N}&descriptor=${descr}`, { responseType: "blob" }),
  getGriserImage: (id: number):Promise<Blob> => requests.get(`images/${id}/griser`, { responseType: "blob" }),
  getExtensionImage: (id: number): Promise<Blob> => requests.get(`images/${id}/ext`, { responseType: "blob" }),
  getMetadonnees: (id: number): Promise<ImageType[]> => requests.get(`/images/${id}/metadonnees`, {}),
  getMeanFilterImage: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/filter?number=${N}`, { responseType: "blob" }),
  getModificationLuminosity: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/modif_lum?number=${N}`, { responseType: "blob" }),
  getImage_Threshold: (id: number, N: number): Promise<Blob> => requests.get(`images/${id}/threshold?number=${N}`, { responseType: "blob" }),
  getImageTeinteHSV: (id: number, H: number, S: number, V: number): Promise<Blob> => requests.get(`images/${id}/hsv?teinte=${H}&saturation=${S.toFixed(2)}&valeur=${V.toFixed(2)}`, { responseType: "blob" }),
  getImageTeinteRGB: (id: number, RED: number, GREEN: number, BLUE: number): Promise<Blob> => requests.get(`images/${id}/rgb?red=${RED}&green=${GREEN}&blue=${BLUE}`, { responseType: "blob" }),
};