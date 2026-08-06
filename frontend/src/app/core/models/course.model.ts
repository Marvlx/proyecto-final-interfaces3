export interface Course {
  id_curso: number;
  id_seccion: number;
  nombre_seccion: string;
  nombre: string;
  descripcion: string;
  estado: boolean;
  fecha_creacion: string;
}

export interface CoursePayload {
  id_seccion: number;
  nombre: string;
  descripcion: string;
  estado: boolean;
}
