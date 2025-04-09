import type { ImageType } from './image';

export interface UtilisateurType{
    id: number;
    username: string;
    isAdmin: boolean;
    password: string;
    images: Array<ImageType>;
    images_like: Array<ImageType>;
    token?: string;
}