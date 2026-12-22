# @worldlines/ar

ARKit and ARCore for Capacitor with a simple TypeScript API.

| Method | iOS | Android |
| --- | --- | --- |
| `isSupported` | yes | yes |
| `start`, `hitTest`, `placeModel`, `stop` | yes | yes |
| `planeDetected` event | yes | yes |

## Install

```bash
npm install @worldlines/ar
npx cap sync
```

iOS 16+. Add `NSCameraUsageDescription` to `Info.plist`. Models are USDZ on iOS and GLB on Android.

The `example/` folder is a test app. CI uploads its Android APK as `ar-test-apk`.

## Usage

The camera sits behind the WebView, so make your page background transparent.

```ts
import { AR } from '@worldlines/ar';

await AR.addListener('planeDetected', (plane) => console.log(plane.id));
await AR.start({ planes: 'horizontal' });

const { position } = await AR.hitTest({ x: 180, y: 400 });
if (position) await AR.placeModel({ url: 'models/chair.usdz', position });

await AR.stop();
```

## API

<docgen-index>

* [`isSupported()`](#issupported)
* [`start(...)`](#start)
* [`hitTest(...)`](#hittest)
* [`placeModel(...)`](#placemodel)
* [`stop()`](#stop)
* [`addListener('planeDetected', ...)`](#addlistenerplanedetected-)
* [`removeAllListeners()`](#removealllisteners)
* [Interfaces](#interfaces)
* [Type Aliases](#type-aliases)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

### isSupported()

```typescript
isSupported() => Promise<{ supported: boolean; }>
```

Whether the device supports AR.

**Returns:** <code>Promise&lt;{ supported: boolean; }&gt;</code>

--------------------


### start(...)

```typescript
start(options?: { planes?: PlaneDirection | undefined; } | undefined) => Promise<void>
```

Opens the camera behind the WebView and starts plane detection.

| Param         | Type                                                                    |
| ------------- | ----------------------------------------------------------------------- |
| **`options`** | <code>{ planes?: <a href="#planedirection">PlaneDirection</a>; }</code> |

--------------------


### hitTest(...)

```typescript
hitTest(options: { x: number; y: number; }) => Promise<{ position: Vector3 | null; }>
```

Finds the real-world point under a screen point (CSS pixels).

| Param         | Type                                   |
| ------------- | -------------------------------------- |
| **`options`** | <code>{ x: number; y: number; }</code> |

**Returns:** <code>Promise&lt;{ position: <a href="#vector3">Vector3</a> | null; }&gt;</code>

--------------------


### placeModel(...)

```typescript
placeModel(options: { url: string; position: Vector3; }) => Promise<void>
```

Places a model (USDZ on iOS, GLB on Android). `url` is a `file://` URL or a path inside the web assets.

| Param         | Type                                                                    |
| ------------- | ----------------------------------------------------------------------- |
| **`options`** | <code>{ url: string; position: <a href="#vector3">Vector3</a>; }</code> |

--------------------


### stop()

```typescript
stop() => Promise<void>
```

Stops the session and closes the camera.

--------------------


### addListener('planeDetected', ...)

```typescript
addListener(eventName: 'planeDetected', listenerFunc: (plane: Plane) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                        |
| ------------------ | ----------------------------------------------------------- |
| **`eventName`**    | <code>'planeDetected'</code>                                |
| **`listenerFunc`** | <code>(plane: <a href="#plane">Plane</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

--------------------


### removeAllListeners()

```typescript
removeAllListeners() => Promise<void>
```

--------------------


### Interfaces


#### Vector3

| Prop    | Type                |
| ------- | ------------------- |
| **`x`** | <code>number</code> |
| **`y`** | <code>number</code> |
| **`z`** | <code>number</code> |


#### PluginListenerHandle

| Prop         | Type                                      |
| ------------ | ----------------------------------------- |
| **`remove`** | <code>() =&gt; Promise&lt;void&gt;</code> |


#### Plane

| Prop            | Type                                        | Description |
| --------------- | ------------------------------------------- | ----------- |
| **`id`**        | <code>string</code>                         |             |
| **`alignment`** | <code>'horizontal' \| 'vertical'</code>     |             |
| **`width`**     | <code>number</code>                         | Meters      |
| **`height`**    | <code>number</code>                         | Meters      |
| **`position`**  | <code><a href="#vector3">Vector3</a></code> |             |


### Type Aliases


#### PlaneDirection

<code>'horizontal' | 'vertical' | 'both'</code>

</docgen-api>
