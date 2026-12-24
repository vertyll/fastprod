import { matching, Translation } from './translation';

const translation = (key: string, pl: string, en: string, customized = false): Translation => ({
  key,
  messages: { pl, en },
  defaults: { pl, en },
  customized,
});

describe('matching', () => {
  const all = [translation('common.save', 'Zapisz', 'Save'), translation('common.cancel', 'Anuluj', 'Cancel', true)];
  const keys = (text: string, onlyChanged = false) => matching(all, text, onlyChanged).map(({ key }) => key);

  it('finds by the key and by the text in either language', () => {
    expect(keys('COMMON')).toEqual(['common.save', 'common.cancel']);
    expect(keys(' zapisz ')).toEqual(['common.save']);
    expect(keys('cancel')).toEqual(['common.cancel']);
  });

  it('leaves only the changed ones when asked', () => {
    expect(keys('', true)).toEqual(['common.cancel']);
    expect(keys('save', true)).toEqual([]);
  });
});
