export enum CategorieAbonnement {
  CHALEUR = 'CHALEUR',
  PLUIE = 'PLUIE',
  VENT = 'VENT',
  ORAGE = 'ORAGE',
  NEIGE = 'NEIGE'
}

export enum StatutAbonnement {
  ACTIF = 'ACTIF',
  SUSPENDU = 'SUSPENDU',
  ANNULE = 'ANNULE'
}

export interface AbonnementAlerte {
  id?: string;
  idUtilisateur: string;
  idVille: string;
  categorie: CategorieAbonnement;
  statut: StatutAbonnement;
  dateCreation: string;
}
