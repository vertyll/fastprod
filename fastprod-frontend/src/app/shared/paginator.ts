import { Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiPaginator } from '@vertyll/ui/pagination';
import { PAGE_SIZES, PageQuery } from './list-query';

/** The library's paginator in FastProd's words. */
@Component({
  selector: 'app-paginator',
  imports: [TranslatePipe, UiPaginator],
  templateUrl: './paginator.html',
})
export class Paginator {
  readonly paging = input.required<PageQuery>();
  readonly total = input.required<number>();

  protected readonly sizes = PAGE_SIZES;
}
