import { Injectable, signal } from '@angular/core';

export interface ConfirmRequest {
  title: string;
  message: string;
  action: string;
  danger?: boolean;
}

/** Fenêtre de confirmation du projet, à la place de confirm() du navigateur. */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly current = signal<ConfirmRequest | null>(null);
  private resolve: (ok: boolean) => void = () => {};

  ask(request: ConfirmRequest): Promise<boolean> {
    this.current.set(request);
    return new Promise(resolve => this.resolve = resolve);
  }

  answer(ok: boolean): void {
    this.current.set(null);
    this.resolve(ok);
  }
}
