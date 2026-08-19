import { Nationalite } from './nationalite.model';

/**
 * Personne interface — represents an actor or director from the backend.
 * Maps to com.aflami.model.Personne entity.
 * The typePersonne field distinguishes between ACTEUR and REALISATEUR.
 */
export interface Personne {
  id: number;
  nom: string;
  prenom: string;
  photo?: string;
  dateNaissance: string;
  typePersonne?: 'ACTEUR' | 'REALISATEUR';
  nationalite?: Nationalite;
  addedDate?: string;
}
