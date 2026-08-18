import { Pipe, PipeTransform } from '@angular/core';
import { translate } from './messages.pt-BR';

@Pipe({ name: 'i18n' })
export class I18nPipe implements PipeTransform {
  transform(key: string): string {
    return translate(key);
  }
}
