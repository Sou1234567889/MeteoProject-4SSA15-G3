export enum TypePeriode {
  JOUR = 'JOUR',
  SEMAINE = 'SEMAINE',
  MOIS = 'MOIS',
  ANNEE = 'ANNEE'
}

export enum DirectionTendance {
  HAUSSE = 'HAUSSE',
  BAISSE = 'BAISSE',
  STABLE = 'STABLE'
}

export interface RapportStatistique {
  id?: string;
  idVille: string;
  debut: string;
  fin: string;
  dateGeneration?: string;
  periode: TypePeriode;
  statistiques: StatistiqueVille[];
}

export interface StatistiqueVille {
  id?: string;
  idRapport?: string | null;
  idVille: string;
  periode: TypePeriode;
  tempMoyenne: number;
  tempMin: number;
  tempMax: number;
  cumulPluie: number;
  dateCalcul?: string;
}

export interface StatistiqueVilleRequest {
  idRapport?: string | null;
  idVille: string;
  periode: TypePeriode;
  tempMoyenne: number;
  tempMin: number;
  tempMax: number;
  cumulPluie: number;
}

export interface RapportRequest {
  idVille: string;
  debut: string;
  fin: string;
  periode: TypePeriode;
  tempMoyenne?: number;
  tempMin?: number;
  tempMax?: number;
  cumulPluie?: number;
}

export interface TendanceResponse {
  idVille: string;
  moyenneGlobale: number;
  minGlobal: number;
  maxGlobal: number;
  cumulPluieTotal: number;
  tendanceTemperature: DirectionTendance;
  nombreMesures: number;
  historique: StatistiqueVille[];
}