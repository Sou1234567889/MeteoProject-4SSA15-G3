export enum Severite {
  INFO = 'INFO',
  AVERTISSEMENT = 'AVERTISSEMENT',
  CRITIQUE = 'CRITIQUE',
  URGENCE = 'URGENCE'
}

export interface Alerte {
  id?: number;
  idVille: number;
  idTypeAlerte: number;
  message: string;
  severite: Severite;
  dateCreation?: string;
}

export interface TypeAlerte {
  id?: number;
  nom: string;
  description: string;
  icone?: string;
}

export interface SeuilAlerte {
  id?: number;
  idTypeAlerte: number;
  valeurMin: number;
  valeurMax: number;
  unite: string;
}