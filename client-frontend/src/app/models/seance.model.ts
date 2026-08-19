import { Film } from './film.model';
import { Salle } from './salle.model';

/**
 * Seance interface — represents a movie screening/showtime from the backend.
 * Maps to com.aflami.model.Seance entity.
 * dateProjection is a date (yyyy-MM-dd), heureDebut/heureFin are times (HH:mm).
 */
export interface Seance {
  id: number;
  dateProjection: string;
  heureDebut: string;
  heureFin: string;
  film: Film;
  salle: Salle;
}
