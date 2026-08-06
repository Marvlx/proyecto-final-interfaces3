import { AppRole } from './user.model';

export interface Session {
  id: number;
  dni: string;
  name: string;
  role: AppRole;
  position: string;
  token: string;
}

export interface LoginResponse {
  token: string;
  usuario: {
    id_usuario: number;
    dni: string;
    nombre: string;
    apellido: string;
    rol: AppRole;
  };
}
