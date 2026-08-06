export interface Section {
  id_seccion: number;
  nombre_seccion: string;
  periodo_academico: string;
  capacidad_maxima: number;
  estado: boolean;
  matriculados: number;
}

export type SectionPayload = Omit<Section, 'id_seccion' | 'matriculados'>;

export interface Teacher {
  id_docente: number;
  id_usuario: number;
  dni: string;
  nombre: string;
  especialidad: string;
  grado_academico: string;
  telefono: string;
}

export interface Student {
  id_alumno: number;
  id_usuario: number;
  dni: string;
  nombre: string;
  dni_apoderado: string;
  telefono: string;
  fecha_nacimiento: string;
}

export interface Assignment {
  id_asignacion: number;
  id_docente: number;
  docente: string;
  id_curso: number;
  curso: string;
  estado: boolean;
  fecha_asignacion: string;
}

export interface AssignmentPayload {
  id_docente: number;
  id_curso: number;
  estado: boolean;
}

export interface Enrollment {
  id_matricula: number;
  id_alumno: number;
  alumno: string;
  id_seccion: number;
  seccion: string;
  fecha_matricula: string;
  estado: boolean;
}

export interface EnrollmentPayload {
  id_alumno: number;
  id_seccion: number;
  fecha_matricula: string;
  estado: boolean;
}

export interface Grade {
  id_nota: number;
  id_curso: number;
  curso: string;
  id_alumno: number;
  alumno: string;
  nombre_evaluacion: string;
  calificacion: number;
  ponderacion: number;
  fecha_registro: string;
}

export interface GradePayload {
  id_curso: number;
  id_alumno: number;
  nombre_evaluacion: string;
  calificacion: number;
  ponderacion: number;
}
