import { Genre } from './genre.model';
import { Nationalite } from './nationalite.model';
import { Personne } from './personne.model';
import { Media } from './media.model';

export interface Film {
  id: number;
  titre: string;
  synopsis?: string;
  duree: number;
  annee: number;
  genre?: Genre;
  nationalite?: Nationalite;
  realisateur?: Personne;
  acteurs?: Personne[];
  medias?: Media[];
}
