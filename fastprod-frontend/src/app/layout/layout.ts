import { Component, computed, inject, linkedSignal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroCog6Tooth,
  heroCube,
  heroHome,
  heroLanguage,
  heroPlus,
  heroSquares2x2,
  heroUser,
  heroUserGroup,
} from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDivider } from '@vertyll/ui/divider';
import { UiNavBar, UiNavBarItem } from '@vertyll/ui/nav';
import { UiSideBar, UiSideBarHead, UiSideBarItem } from '@vertyll/ui/side-bar';
import { UiTabBar, UiTabBarItem, UiTabBarLevels } from '@vertyll/ui/tab-bar';
import { UiTopBar } from '@vertyll/ui/top-bar';
import { UiLink, UiText } from '@vertyll/ui/typography';
import { storedSignal } from '@vertyll/ui/utilities';
import { KeycloakPages } from '../core/keycloak';
import { Session } from '../core/session/session';
import { AccountMenu } from './account-menu';
import { LanguageMenu } from './language-menu';
import { LegalMenu } from './legal-menu';
import { moduleAt, modulesFor, NavModule } from './navigation';
import { ThemeMenu } from './theme-menu';

/** What is around every page: the places a signed-in person may go at the side, or below on a phone. */
@Component({
  selector: 'app-layout',
  imports: [
    AccountMenu,
    LanguageMenu,
    LegalMenu,
    NgIcon,
    RouterLink,
    RouterLinkActive,
    RouterOutlet,
    ThemeMenu,
    TranslatePipe,
    UiButton,
    UiDivider,
    UiLink,
    UiNavBar,
    UiNavBarItem,
    UiSideBar,
    UiSideBarHead,
    UiSideBarItem,
    UiTabBar,
    UiTabBarItem,
    UiTabBarLevels,
    UiText,
    UiTopBar,
  ],
  viewProviders: [
    provideIcons({
      heroCog6Tooth,
      heroCube,
      heroHome,
      heroLanguage,
      heroPlus,
      heroSquares2x2,
      heroUser,
      heroUserGroup,
    }),
  ],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {
  private readonly router = inject(Router);

  protected readonly session = inject(Session);
  protected readonly pages = inject(KeycloakPages);

  protected readonly modules = computed(() => modulesFor(this.session.me()?.roles ?? []));

  /** The module of the page that is open; a page outside of all of them, such as the terms, leaves the last one. */
  protected readonly module = linkedSignal<NavModule | undefined, NavModule | undefined>({
    source: () => moduleAt(this.modules(), this.router.lastSuccessfulNavigation()?.finalUrl?.toString() ?? ''),
    computation: (found, before) => found ?? before?.value ?? this.modules()[0],
  });

  protected readonly year = new Date().getFullYear();
  protected readonly collapsed = storedSignal(
    'side_bar_collapsed',
    false,
    (value): value is boolean => typeof value === 'boolean',
  );

  /** How wide the side bar was dragged; none until it was. */
  protected readonly width = storedSignal<number | undefined>(
    'side_bar_width',
    undefined,
    (value): value is number | undefined => value === undefined || typeof value === 'number',
  );
}
