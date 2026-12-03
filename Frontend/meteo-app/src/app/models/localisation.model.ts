export enum Continent {
  AFRIQUE = 'AFRIQUE',
  AMERIQUE = 'AMERIQUE',
  ASIE = 'ASIE',
  EUROPE = 'EUROPE',
  OCEANIE = 'OCEANIE'
}

export interface Pays {
  id?: number;
  nom: string;
  code: string;
  continent: Continent;
}

export interface Region {
  id?: number;
  nom: string;
  idPays: number;
}

export interface Ville {
  id?: number;
  nom: string;
  idRegion: number;
  latitude: number;
  longitude: number;
}
