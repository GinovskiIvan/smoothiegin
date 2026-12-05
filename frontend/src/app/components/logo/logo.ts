import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

export type LogoVariant = 'full' | 'mark';
export type LogoTone = 'color' | 'mono';

/**
 * The Smoothiegin logo: an SG monogram on a bubbly berry cluster (with a sage accent bubble),
 * optionally followed by the Manrope wordmark. Construction and usage rules are in DESIGN.md.
 */
@Component({
  selector: 'app-logo',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './logo.html',
  styleUrl: './logo.scss',
  host: {
    '[class.tone-mono]': "tone() === 'mono'",
    '[class.collapse]': 'collapse()',
    '[style.--mark-size]': 'size()',
    role: 'img',
    '[attr.aria-label]': 'label()',
  },
})
export class Logo {
  /** `full` is mark plus wordmark, `mark` is the monogram alone. */
  readonly variant = input<LogoVariant>('full');
  /** `mono` paints everything in `currentColor`, for one-colour print or dark overlays. */
  readonly tone = input<LogoTone>('color');
  /** Hide the wordmark below 400px so the mark stands alone on narrow phones. */
  readonly collapse = input(false);
  /** Height of the mark as any CSS length. */
  readonly size = input('2rem');
  readonly label = input('Smoothiegin');

  protected readonly showWordmark = computed(() => this.variant() === 'full');
}
