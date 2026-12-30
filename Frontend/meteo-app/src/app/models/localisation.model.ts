export enum Continent {
  AFRIQUE = 'AFRIQUE',
  AMERIQUE = 'AMERIQUE',
  ASIE = 'ASIE',
  EUROPE = 'EUROPE',
  OCEANIE = 'OCEANIE'
}

// Pays

export interface PaysRequest {
  nom: string;
  code: string;
  continent: Continent;
}

export interface Pays extends PaysRequest {
  id: number;
}

// Region

export interface RegionRequest {
  nom: string;
  paysId: number;
}

export interface Region extends RegionRequest {
  id: number;
  paysNom: string;
}

// Ville

export interface VilleRequest {
  nom: string;
  regionId: number;
  latitude: number;
  longitude: number;
}

export interface Ville extends VilleRequest {
  id: number;
  regionNom: string;
}

// Meteo actuelle d'une ville (appel OpenFeign)

export interface DonneeMeteo {
  id: string;
  idVille: string;
  temperature: number;
  humidite: number;
  vitesseVent: number;
  condition: string;
  qualiteAir: number;
  uvIndex: number;
}

export interface VilleMeteo {
  ville: Ville;
  meteo: DonneeMeteo[];
}