import type { PluginListenerHandle } from '@capacitor/core';

export type PlaneDirection = 'horizontal' | 'vertical' | 'both';

export interface Vector3 {
  x: number;
  y: number;
  z: number;
}

export interface Plane {
  id: string;
  alignment: 'horizontal' | 'vertical';
  /** Meters */
  width: number;
  /** Meters */
  height: number;
  position: Vector3;
}

export interface ARPlugin {
  /** Whether the device supports AR. */
  isSupported(): Promise<{ supported: boolean }>;
  /** Opens the camera behind the WebView and starts plane detection. */
  start(options?: { planes?: PlaneDirection }): Promise<void>;
  /** Finds the real-world point under a screen point (CSS pixels). */
  hitTest(options: { x: number; y: number }): Promise<{ position: Vector3 | null }>;
  /**
   * Places a model (USDZ on iOS, GLB on Android). `url` is a `file://` URL or a path inside the web assets.
   *
   */
  placeModel(options: { url: string; position: Vector3 }): Promise<void>;
  /** Stops the session and closes the camera. */
  stop(): Promise<void>;
  addListener(eventName: 'planeDetected', listenerFunc: (plane: Plane) => void): Promise<PluginListenerHandle>;
  removeAllListeners(): Promise<void>;
}
