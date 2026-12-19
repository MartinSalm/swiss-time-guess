import { Component } from '@angular/core';
import { GamePage } from './game/game-page';

@Component({
  selector: 'app-root',
  imports: [GamePage],
  template: `
    <header>
      <h1>Swiss Time Guess</h1>
    </header>
    <main>
      <app-game-page />
    </main>
    <footer>
      Aerial photos:
      <a href="https://www.swisstopo.admin.ch" target="_blank" rel="noopener"
        >Bundesamt für Landestopografie swisstopo</a
      >
    </footer>
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      min-height: 100dvh;
      max-width: 1080px;
      margin: 0 auto;
      padding: 0 16px;
    }

    header {
      padding: 16px 0 12px;
    }

    h1 {
      margin: 0;
      font-size: 1.25rem;
      letter-spacing: -0.01em;
    }

    main {
      flex: 1;
    }

    footer {
      padding: 24px 0 16px;
      color: var(--muted);
      font-size: 0.85rem;
    }

    a {
      color: inherit;
    }
  `,
})
export class App {}
