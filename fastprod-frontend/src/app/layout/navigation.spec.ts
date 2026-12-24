import { moduleAt, modulesFor, NavModule } from './navigation';

const MODULES: readonly NavModule[] = [
  { label: 'work', icon: '', places: [{ path: '/', label: 'home', icon: '' }] },
  {
    label: 'administration',
    icon: '',
    places: [{ path: '/users', label: 'users', icon: '', roles: ['ADMIN'] }],
    actions: [{ path: '/users/new', label: 'add', icon: '', roles: ['ADMIN'] }],
  },
];

describe('modulesFor', () => {
  it('leaves out a module in which nothing may be opened', () => {
    expect(modulesFor(['USER'], MODULES).map(({ label }) => label)).toEqual(['work']);
    expect(modulesFor(['ADMIN'], MODULES).map(({ label }) => label)).toEqual(['work', 'administration']);
  });
});

describe('moduleAt', () => {
  it('finds the module of a page and of the pages under it', () => {
    expect(moduleAt(MODULES, '/?login=failed')?.label).toBe('work');
    expect(moduleAt(MODULES, '/users/7/edit')?.label).toBe('administration');
  });

  it('finds none for a page outside of all of them', () => {
    expect(moduleAt(MODULES, '/terms')).toBeUndefined();
    expect(moduleAt(MODULES, '/users-of-old')).toBeUndefined();
  });
});
