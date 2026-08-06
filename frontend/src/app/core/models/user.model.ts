export type AppRole = 'admin' | 'profesor' | 'estudiante';

export interface User {
  id_usuario: number;
  dni: string;
  nombre: string;
  apellido: string;
  email: string;
  estado: boolean;
  fecha_creacion: string;
  rol: AppRole;
  id_docente: number | null;
  especialidad: string | null;
  grado_academico: string | null;
  telefono: string | null;
  id_alumno: number | null;
  dni_apoderado: string | null;
  fecha_nacimiento: string | null;
}

export interface UserPayload {
  dni: string;
  nombre: string;
  apellido: string;
  email: string;
  password?: string;
  rol: Uppercase<AppRole>;
  estado: boolean;
  especialidad?: string;
  grado_academico?: string;
  telefono?: string;
  dni_apoderado?: string;
  fecha_nacimiento?: string;
}
