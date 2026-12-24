import { Role } from '../core/session/role';

/** A place of the application, or something that can be begun there. */
export interface Place {
  readonly label: string;
  readonly icon: string;
  readonly path: string;
  /** Who it is for; everybody signed in without it. */
  readonly roles?: readonly Role[];
}

/** A part of the application: its name stands in the top bar, and what is in it in the side bar. */
export interface NavModule {
  readonly label: string;
  readonly icon: string;
  readonly places: readonly Place[];
  /** What can be begun from anywhere in the module; a line parts it from the places. */
  readonly actions?: readonly Place[];
}

/** The navigation: the only place to change when a module, a place or an action comes or goes. */
export const NAV_MODULES: readonly NavModule[] = [
  {
    label: 'nav.module.general',
    icon: 'heroSquares2x2',
    places: [
      { path: '/', label: 'nav.dashboard', icon: 'heroHome' },
      { path: '/profile', label: 'nav.profile', icon: 'heroUser' },
    ],
  },
  {
    label: 'nav.module.administration',
    icon: 'heroCog6Tooth',
    places: [
      { path: '/employees', label: 'nav.employees', icon: 'heroUserGroup', roles: ['ADMIN', 'MANAGER'] },
      { path: '/translations', label: 'nav.translations', icon: 'heroLanguage', roles: ['ADMIN'] },
    ],
    actions: [{ path: '/employees/new', label: 'employees.add', icon: 'heroPlus', roles: ['ADMIN'] }],
  },
];

/** The modules with only what a person of these roles may open; a module with nothing left is not there. */
export function modulesFor(roles: readonly Role[], modules = NAV_MODULES): NavModule[] {
  const open = ({ roles: allowed }: Place) => !allowed || allowed.some(role => roles.includes(role));
  return modules
    .map(module => ({ ...module, places: module.places.filter(open), actions: module.actions?.filter(open) ?? [] }))
    .filter(({ places }) => places.length > 0);
}

/** The module that a page belongs to, by its address. */
export function moduleAt(modules: readonly NavModule[], url: string): NavModule | undefined {
  const [path = ''] = url.split(/[?#]/);
  return modules.find(({ places }) =>
    places.some(place => path === place.path || (place.path !== '/' && path.startsWith(`${place.path}/`))),
  );
}
