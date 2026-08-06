import { InitialsPipe } from './initials.pipe';

describe('InitialsPipe', () => {
  const pipe = new InitialsPipe();

  it('returns at most two initials', () => {
    expect(pipe.transform('Ana Maria Paredes')).toBe('AM');
  });

  it('ignores extra spaces', () => {
    expect(pipe.transform('  Jorge   Ramirez ')).toBe('JR');
  });
});
