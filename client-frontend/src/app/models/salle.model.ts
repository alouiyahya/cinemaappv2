/**
 * Salle interface — represents a cinema room from the backend.
 * Maps to com.aflami.model.Salle entity.
 * Note: the backend uses 'numero' (int) for the room number, not 'nom'.
 */
export interface Salle {
  id: number;
  numero: number;
  capacite: number;
  addedDate?: string;
}
