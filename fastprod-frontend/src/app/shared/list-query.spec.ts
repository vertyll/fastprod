import { formatSort, parseSort } from './list-query';

describe('the sort in the address', () => {
  it('is the column, with a minus from the last to the first', () => {
    expect(parseSort('email')).toEqual({ column: 'email', direction: 'ascending' });
    expect(parseSort('-email')).toEqual({ column: 'email', direction: 'descending' });
    expect(parseSort('')).toBeNull();
  });

  it('reads back as it was written', () => {
    expect(['', 'email', '-email'].map(text => formatSort(parseSort(text)))).toEqual(['', 'email', '-email']);
  });
});
