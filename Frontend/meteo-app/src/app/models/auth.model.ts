export enum NomRole {
  USER = 'USER',
  ADMIN = 'ADMIN'
}

export interface Utilisateur {
  id?: number;
  nomUtilisateur: string;
  email: string;
  dateCreation: string;
}

export interface Role {
  id?: number;
  nom: NomRole;
  permissions: string;
}

export interface CleApi {
  id?: number;
  cle: string;
  idUtilisateur: number;
  dateExpiration: string;
  actif: boolean;
}
