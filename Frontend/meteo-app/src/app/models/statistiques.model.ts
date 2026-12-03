export enum TypePeriode {
  JOUR = 'JOUR',
  SEMAINE = 'SEMAINE',
  MOIS = 'MOIS',
  ANNEE = 'ANNEE'
}

export interface RapportStatistique {
  id?: string;
  idVille: string;
  dateCalcul: string;
  periode: TypePeriode;
}

export interface StatistiqueVille {
  id?: string;
  temperatureMoyenne: number;
  temperatureMin: number;
  temperatureMax: number;
  precipitation: number;
}
