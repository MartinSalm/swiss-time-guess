import { inject, Pipe, PipeTransform } from '@angular/core';
import { TranslationService } from './translation.service';

@Pipe({ name: 'placeName', pure: false })
export class PlaceNamePipe implements PipeTransform {
  private readonly translation = inject(TranslationService);

  transform(localName: string): string {
    return this.translation.placeName(localName);
  }
}
