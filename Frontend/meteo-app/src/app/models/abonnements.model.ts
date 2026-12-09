export enum CategorieAbonnement {
  CHALEUR = 'CHALEUR',
  PLUIE = 'PLUIE',
  VENT = 'VENT',
  ORAGE = 'ORAGE',
  FROID = 'FROID'
}

export enum StatutAbonnement {
  ACTIF = 'ACTIF',
  SUSPENDU = 'SUSPENDU',
  ANNULE = 'ANNULE'
}

export interface AbonnementAlerte {
  id?: number;
  idUtilisateur: number;
  idVille: number;
  categorie: CategorieAbonnement;
  statut: StatutAbonnement;
  dateCreation: string;
}

export interface AbonnementRequest {
  idUtilisateur: number;
  idVille: number;
  categorie: CategorieAbonnement;
}

/** Instance d'un service telle que renvoyee par Eureka (GET /eureka/apps). */
export interface EurekaInstance {
  app: string;
  status: string;
  hostName: string;
  port: number;
}
