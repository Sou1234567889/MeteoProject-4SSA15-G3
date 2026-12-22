export enum ConditionMeteo {
  ENSOLEILLE = 'ENSOLEILLE',
  NUAGEUX = 'NUAGEUX',
  PLUVIEUX = 'PLUVIEUX',
  ORAGEUX = 'ORAGEUX',
  NEIGEUX = 'NEIGEUX',
  VENTEUX = 'VENTEUX'
}

export interface DonneesMeteo {
  id?: string;
  idVille: string;
  temperature: number;
  humidite: number;
  vitesseVent: number;
  condition: ConditionMeteo;
  qualiteAir: number;
  uvIndex: number;
}

export interface Prevision {
  id?: string;
  idVille: string;
  date: string;
  tempMin: number;
  tempMax: number;
  probabilitePluie: number;
  condition: ConditionMeteo;
}

export interface HistoriqueMeteo {
  id?: string;
  idVille: string;
  date: string;
  tempMoyenne: number;
  precipitation: number;
}
