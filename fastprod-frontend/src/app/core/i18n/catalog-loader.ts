import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { TranslateLoader } from '@ngx-translate/core';
import { map, Observable } from 'rxjs';
import { API } from '../api';

type Catalog = Record<string, string>;

interface CatalogResponse {
  entries: Catalog;
}

/** The back end's catalog, which holds every text of FastProd. */
@Injectable()
export class CatalogLoader implements TranslateLoader {
  private readonly http = inject(HttpClient);

  getTranslation(language: string): Observable<Catalog> {
    return this.http.get<CatalogResponse>(`${API}/translations/${language}`).pipe(map(({ entries }) => entries));
  }
}
