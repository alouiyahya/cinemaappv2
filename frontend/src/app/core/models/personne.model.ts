import { Nationalite } from './nationalite.model';

export type TypePersonne = 'ACTEUR' | 'REALISATEUR';

export interface Personne {
  id: number;
  nom: string;
  prenom: string;
  photo?: string;
  dateNaissance?: string;
  typePersonne: TypePersonne;
  nationalite?: Nationalite;
}
