export enum Langue {
  FR = 'FR',
  EN = 'EN',
  AR = 'AR'
}

export enum UniteTemperature {
  CELSIUS = 'CELSIUS',
  FAHRENHEIT = 'FAHRENHEIT'
}

export interface PreferenceUtilisateur {
  id?: string;
  idUtilisateur: string;
  idVille: string;
  langue: Langue;
  unites: UniteTemperature;
}

export interface Favori {
  id?: string;
  idUtilisateur: string;
  idVille: string;
  dateAjout: string;
}

export interface Parametre {
  id?: string;
  idUtilisateur: string;
  nom: string;
  valeur: string;
}
