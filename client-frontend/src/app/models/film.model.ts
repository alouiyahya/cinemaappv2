import { Genre } from './genre.model';
import { Nationalite } from './nationalite.model';
import { Personne } from './personne.model';

/**
 * Film interface — represents a movie from the backend.
 * Maps to com.aflami.model.Film entity.
 * The backend serializes: id, titre, duree, annee, genre, nationalite,
 * realisateur, acteurs (list), addedDate.
 * seances and medias are @JsonIgnore on the Film entity.
 */
export interface Film {
  id: number;
  titre: string;
  duree: number;
  annee: number;
  genre: Genre;
  nationalite: Nationalite;
  realisateur: Personne;
  acteurs: Personne[];
  addedDate?: string;
}
