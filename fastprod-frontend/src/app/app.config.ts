import { provideHttpClient, withInterceptors, withXsrfConfiguration } from '@angular/common/http';
import { ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, TitleStrategy, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';
import { provideNgIconsConfig, withContentSecurityPolicy } from '@ng-icons/core';
import {
  provideMissingTranslationHandler,
  provideTranslateCompiler,
  provideTranslateLoader,
  provideTranslateService,
} from '@ngx-translate/core';
import { provideUiLocale } from '@vertyll/ui/utilities';
import { forkJoin } from 'rxjs';
import { routes } from './app.routes';
import { CatalogueLoader } from './core/i18n/catalogue-loader';
import { IcuMessageCompiler } from './core/i18n/icu-message-compiler';
import { LanguageChoice } from './core/i18n/language-choice';
import { ReportingMissingTranslationHandler } from './core/i18n/reporting-missing-translation-handler';
import { KeycloakPreferences } from './core/keycloak';
import { PageTitle } from './core/page-title';
import { csrfCookieName } from './core/session/csrf-cookie';
import { Session } from './core/session/session';
import { sessionInterceptor } from './core/session/session-interceptor';
import { uiTexts } from './core/ui-texts';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(
      withXsrfConfiguration({ cookieName: csrfCookieName(location.protocol), headerName: 'X-XSRF-TOKEN' }),
      withInterceptors([sessionInterceptor]),
    ),
    provideRouter(routes, withComponentInputBinding(), withInMemoryScrolling({ scrollPositionRestoration: 'enabled' })),
    { provide: TitleStrategy, useExisting: PageTitle },
    provideTranslateService(),
    provideTranslateLoader(CatalogueLoader),
    provideTranslateCompiler(IcuMessageCompiler),
    provideMissingTranslationHandler(ReportingMissingTranslationHandler),
    // The texts and who is signed in, before the first page shows. `/session` brings the CSRF cookie too.
    provideAppInitializer(() => {
      inject(KeycloakPreferences).start();
      return forkJoin([inject(LanguageChoice).start(), inject(Session).load()]);
    }),
    provideUiLocale(() => inject(LanguageChoice).current),
    uiTexts,
    // Icons apply their SVG style through the DOM, as the Content Security Policy refuses style attributes.
    provideNgIconsConfig({}, withContentSecurityPolicy()),
  ],
};
