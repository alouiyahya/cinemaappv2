import { Film } from './film.model';

export interface Salle {
  id: number;
  numero: number;
  capacite: number;
}

export interface Seance {
  id: number;
  dateProjection: string;
  heureDebut: string;
  heureFin: string;
  film?: Film;
  salle?: Salle;
}
