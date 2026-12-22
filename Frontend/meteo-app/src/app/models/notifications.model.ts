export enum TypeCanal {
  EMAIL = 'EMAIL',
  SMS = 'SMS',
  PUSH = 'PUSH'
}

export enum StatutNotification {
  EN_ATTENTE = 'EN_ATTENTE',
  ENVOYEE = 'ENVOYEE',
  ECHOUEE = 'ECHOUEE',
  LUE = 'LUE'
}

export interface Notification {
  id?: string;
  idUtilisateur: string;
  message: string;
  type: TypeCanal;
  statut: StatutNotification;
  dateEnvoi: string;
}

export interface CanalNotification {
  id?: string;
  nom: string;
  type: TypeCanal;
  configuration: string;
}

export interface ModeleNotification {
  id?: string;
  nom: string;
  sujet: string;
  corps: string;
  canal: TypeCanal;
}
