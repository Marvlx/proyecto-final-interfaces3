import { WeightedGrade, calculateWeightedAverage } from './grade.util';

describe('calculateWeightedAverage', () => {
  it('uses each grade weight instead of a simple average', () => {
    const grades = [grade(10, 20), grade(18, 80)];

    expect(calculateWeightedAverage(grades)).toBe(16.4);
  });

  it('returns null when there are no grades', () => {
    expect(calculateWeightedAverage([])).toBeNull();
  });
});

function grade(calificacion: number, ponderacion: number): WeightedGrade {
  return {
    calificacion,
    ponderacion,
  };
}
