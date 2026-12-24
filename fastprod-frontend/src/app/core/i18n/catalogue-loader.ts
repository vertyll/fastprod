import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { TranslateLoader } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { API } from '../api';

/** The back end's catalogue, which holds every text of FastProd. */
@Injectable()
export class CatalogueLoader implements TranslateLoader {
  private readonly http = inject(HttpClient);

  getTranslation(language: string): Observable<Record<string, string>> {
    return this.http.get<Record<string, string>>(`${API}/translations/${language}`);
  }
}
