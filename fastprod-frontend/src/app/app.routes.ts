import { Routes } from '@angular/router';
import { sessionGuard } from './core/session/session-guard';
import { Layout } from './layout/layout';

export const routes: Routes = [
  {
    path: '',
    component: Layout,
    children: [
      {
        path: '',
        pathMatch: 'full',
        title: 'nav.dashboard',
        loadComponent: () => import('./home/home-page').then(m => m.HomePage),
      },
      {
        path: 'employees',
        title: 'employees.title',
        canActivate: [sessionGuard('ADMIN', 'MANAGER')],
        loadComponent: () => import('./employees/employees-page').then(m => m.EmployeesPage),
      },
      {
        path: 'employees/new',
        title: 'employees.create',
        canActivate: [sessionGuard('ADMIN')],
        loadComponent: () => import('./employees/edit-employee-page').then(m => m.EditEmployeePage),
      },
      {
        path: 'employees/:id/edit',
        title: 'employees.edit',
        canActivate: [sessionGuard('ADMIN')],
        loadComponent: () => import('./employees/edit-employee-page').then(m => m.EditEmployeePage),
      },
      {
        path: 'employees/:id',
        title: 'employees.details',
        canActivate: [sessionGuard('ADMIN', 'MANAGER')],
        loadComponent: () => import('./employees/employee-page').then(m => m.EmployeePage),
      },
      {
        path: 'translations',
        title: 'translations.title',
        canActivate: [sessionGuard('ADMIN')],
        loadComponent: () => import('./translations/translations-page').then(m => m.TranslationsPage),
      },
      {
        path: 'profile',
        title: 'profile.title',
        canActivate: [sessionGuard()],
        loadComponent: () => import('./profile/profile-page').then(m => m.ProfilePage),
      },
      {
        path: 'profile/edit',
        title: 'profile.edit',
        canActivate: [sessionGuard()],
        loadComponent: () => import('./profile/edit-profile-page').then(m => m.EditProfilePage),
      },
      {
        path: 'terms',
        title: 'legal.terms.title',
        data: { document: 'terms' },
        loadComponent: () => import('./legal/legal-page').then(m => m.LegalPage),
      },
      {
        path: 'privacy',
        title: 'legal.privacy.title',
        data: { document: 'privacy' },
        loadComponent: () => import('./legal/legal-page').then(m => m.LegalPage),
      },
      {
        path: 'forbidden',
        title: 'errors.page.forbidden',
        loadComponent: () => import('./shared/forbidden').then(m => m.Forbidden),
      },
      {
        path: '**',
        title: 'errors.page.notFound',
        loadComponent: () => import('./shared/not-found').then(m => m.NotFound),
      },
    ],
  },
];
