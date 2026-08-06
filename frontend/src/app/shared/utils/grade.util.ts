export interface WeightedGrade {
  calificacion: number;
  ponderacion: number;
}

export function calculateWeightedAverage(grades: readonly WeightedGrade[]): number | null {
  if (!grades.length) return null;

  const totalWeight = grades.reduce((sum, grade) => sum + Number(grade.ponderacion), 0);
  if (totalWeight <= 0) return null;

  const weightedSum = grades.reduce(
    (sum, grade) => sum + Number(grade.calificacion) * Number(grade.ponderacion),
    0,
  );
  return weightedSum / totalWeight;
}
