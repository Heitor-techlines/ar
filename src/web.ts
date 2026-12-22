import { WebPlugin } from '@capacitor/core';

import type { ARPlugin, Vector3 } from './definitions';

export class ARWeb extends WebPlugin implements ARPlugin {
  async isSupported(): Promise<{ supported: boolean }> {
    return { supported: false };
  }

  async start(): Promise<void> {
    throw this.unavailable('AR is not available on the web.');
  }

  async hitTest(): Promise<{ position: Vector3 | null }> {
    throw this.unavailable('AR is not available on the web.');
  }

  async placeModel(): Promise<void> {
    throw this.unavailable('AR is not available on the web.');
  }

  async stop(): Promise<void> {
    throw this.unavailable('AR is not available on the web.');
  }
}
