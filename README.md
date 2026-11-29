# DSU Landscape — AndroidDSU with a landscape UI and Bluetooth / OTG gamepad support

A separate, landscape-first build of **[AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU)**
(MIT, by PlayXboxtion963): a Cemuhook/DSU server for Android that streams buttons, sticks and
motion data to Cemu, Dolphin, yuzu, Ryujinx and any other emulator that speaks DSU.

**Short answer to “is it possible?”: yes — and this repository is that version.**
Android routes *both* Bluetooth HID pads and USB/OTG pads through the same
`InputDevice` → `KeyEvent` / `MotionEvent` pipeline, so one input layer covers both transports.
No root, no special Bluetooth permission, no vendor SDK.

```
┌──────────────────────────────┐        UDP 26760 (DSU)       ┌────────────────────┐
│  phone (landscape)           │  ─────────────────────────▶  │  PC emulator       │
│  ┌───────────────────┐       │  buttons / sticks / triggers │  Cemu · Dolphin    │
│  │ Bluetooth HID pad │──┐    │  + phone gyro & accel        │  yuzu · Ryujinx    │
│  │ USB OTG pad       │──┴──▶ │                              │                    │
│  └───────────────────┘       │                              │                    │
└──────────────────────────────┘                              └────────────────────┘
```

---

## What this version adds

| Feature | Status |
| --- | --- |
| **Settings screen** (gear button in the toolbar): orientation, controller, motion gains, on-screen controls | ✅ |
| **On-screen Options (⋮) button** — same menu as the old toolbar overflow, always visible and tappable | ✅ |
| **Orientation switch at runtime**: landscape (default) / portrait / automatic | ✅ |
| **Rebuilt portrait layout** (upstream one collapsed on some devices — toolbar took the whole screen) | ✅ |
| **Motion axes follow the screen rotation** — tilting feels identical in portrait and landscape | ✅ |
| Arabic UI (`values-ar`) in addition to English and Chinese | ✅ |
| Landscape layout (shoulders top, d-pad bottom-left, A/B/X/Y bottom-right, system row on top) | ✅ |
| Physical gamepad over **Bluetooth HID** | ✅ |
| Physical gamepad over **USB / OTG** | ✅ |
| Analog sticks with radial dead zone, analog triggers, hat switch d-pad | ✅ |
| Hot-plug: pad connected/removed while the app runs | ✅ |
| Status line in the toolbar (`USB/OTG: …` / `Bluetooth: …` / no controller) | ✅ |
| On-screen buttons light up when the pad is used | ✅ |
| Nintendo A/B · X/Y swap option (overflow menu, remembered) | ✅ |
| Immersive full-screen landscape (no status/nav bars stealing the thumb area) | ✅ |
| Connection type reported to the emulator (USB vs Bluetooth byte in the DSU slot info) | ✅ |
| Clean shutdown of the UDP server and worker threads (`onDestroy`) | ✅ |
| Install side-by-side with the original AndroidDSU (different `applicationId`) | ✅ |
| Everything upstream had: all DSU buttons, gyro/accel, rumble, touchpad, edit button text, gain sliders, EN/ZH UI | ✅ (unchanged) |

The portrait layout in `res/layout/` was rebuilt with the same ids and the same explicit-height
structure as the landscape one: the upstream version stacked `wrap_content` rows with weights inside
a `wrap_content` toolbar whose child `RelativeLayout` was `match_parent`, which on several devices
made the toolbar expand to the full screen and squeezed every button to zero height.

---

## Why Bluetooth *and* OTG “just work”

A gamepad attached over Bluetooth HID and a gamepad attached over a USB-C OTG cable are both
enumerated by Android as an `InputDevice` with `SOURCE_GAMEPAD` / `SOURCE_JOYSTICK`.
The app therefore never talks to Bluetooth or USB directly:

* `MainActivity.dispatchKeyEvent()` → buttons, shoulders, d-pad keys, start/select/home
* `MainActivity.dispatchGenericMotionEvent()` → sticks (`AXIS_X/Y`, `AXIS_Z/RZ`, fallback `RX/RY`),
  triggers (`AXIS_LTRIGGER/RTRIGGER`, fallback `BRAKE/GAS`), hat d-pad (`AXIS_HAT_X/Y`)
* `InputManager.registerInputDeviceListener()` → connect/disconnect detection for the status line

`GamepadManager` translates those into the DSU fields of the shared controller object, exactly the
same object the touch buttons write to, so touch, physical pad and phone motion can be mixed freely
in one slot (slot 0). Motion still comes from the **phone's** gyroscope and accelerometer — Android
does not expose a pad's internal IMU through public APIs.

---

## Controller mapping

| Physical pad | DSU / emulator | On-screen button that lights up |
| --- | --- | --- |
| A (or `BUTTON_1`) | A / Cross | A |
| B (or `BUTTON_2`) | B / Circle | B |
| X (or `BUTTON_3`) | X / Square | X |
| Y (or `BUTTON_4`) | Y / Triangle | Y |
| LB / L1 | L1 | L1 |
| RB / R1 | R1 | R1 |
| LT / L2 (analog ≥ 45 %) | L2 | L2 |
| RT / R2 (analog ≥ 45 %) | R2 | R2 |
| Left stick click | L3 | L3 |
| Right stick click | R3 | R3 |
| Start | Option | Op |
| Back / Select / Share | Share | Sh |
| Guide / PS / Mode | PS (Home) | PS |
| D-pad (keys or hat axis) | D-pad | arrows |
| Left stick | left stick | — |
| Right stick | right stick | — |

Notes:

* Pads that only report `KEYCODE_BUTTON_1 … 13` are mapped 1:1 to A, B, X, Y, L1, R1, L2, R2,
  Share, Option, L3, R3, PS.
* Overflow menu → **Swap A/B and X/Y (Nintendo layout)** swaps the face buttons for pads whose
  printed labels follow the Nintendo layout. The setting is stored in `SharedPreferences`.
* Phone volume keys still act as A and B (upstream behaviour).
* Analog triggers are only reported as pressed/released because the unofficial DSU rumble extension
  used here carries digital buttons; the DSU button bytes are 0/255.

---

## Build

The APK has to be built with the Android SDK (it cannot be produced inside this workspace).
Two ways:

### 1. GitHub Actions (no local setup)

`.github/workflows/android.yml` builds a debug APK on every push and on manual runs:

1. open **Actions → Android CI → Run workflow**,
2. download the `dsu-landscape-debug-apk` artifact.

### 2. Android Studio / Gradle

```bash
# Android Studio: File → Open → this folder, then Run
./gradlew assembleDebug          # output: app/build/outputs/apk/debug/app-debug.apk
```

* JDK 11, Android Gradle Plugin 7.2.1, Gradle 7.3.3 (the versions upstream used).
* `minSdk 22` (Android 5.0), `targetSdk 33`.
* `applicationId` is `com.plawyue.wiimotedsu.landscape`, so this build installs **next to** the
  original AndroidDSU instead of replacing it.

---

## Using it

1. Connect the pad:
   * **Bluetooth:** pair it in Android settings first (the app lists it while connected).
   * **OTG:** plug it in through a USB-C/USB-A adapter; Android usually shows a permission-free
     HID device and it appears immediately.
2. Join the same Wi-Fi network as the PC, note the IP shown in the toolbar.
3. In the emulator add a DSU / Cemuhook motion source with that IP, port **26760**.
4. The cloud icon turns to “connected” once the emulator talks to the phone.

Only one DSU client at a time is tracked (upstream behaviour), and slot 0 is the phone.

---

## Settings screen

Tap the **gear button** in the top-right corner of the toolbar (or Options → *Settings*).
Next to it, the **⋮ (Options) button** opens the same list that used to live in the toolbar
overflow menu — the toolbar icons were being clipped by the system bars in landscape, so both
actions are now real, full-size buttons in the layout. Everything is saved instantly:

| Setting | Effect |
| --- | --- |
| **Screen orientation** — Landscape / Portrait / Automatic | Applies immediately (`setRequestedOrientation`) and is restored on the next launch. |
| **Swap A/B and X/Y (Nintendo layout)** | Same option as the overflow menu entry. |
| **Controller status** | Shows the connected pad name, or that none is attached. |
| **Gyroscope gain / Accelerometer gain** | 0.0–10.0 sliders, same values as the sensitivity dialog. |
| **Show virtual joystick / Show touch pad** | Same toggles as the overflow menu, now remembered between launches. |
| **Rotate with the screen** (Motion axes) | Default on: the gyroscope/accelerometer frame is rotated by the display rotation, so "up" is always the top of the screen. |
| **Invert landscape direction** | Swaps the two landscape directions (90° ↔ 270°) if the motion feels rotated the wrong way on your device. |

### Motion axes (gyroscope / accelerometer)

Android never rotates the sensor axes with the UI: device X is always "right" and device Y always
"up" *as printed on the phone*. The app therefore rotates every sensor sample by the current
display rotation before applying the DSU mapping:

| Screen rotation | Remap (x, y) | Meaning |
| --- | --- | --- |
| 0° (portrait) | `x, y` | unchanged |
| 90° | `-y, x` | phone turned 90° counter-clockwise, top edge to the left |
| 180° | `-x, -y` | upside down |
| 270° | `y, -x` | phone turned 90° clockwise, top edge to the right |

`z` (out of the screen) is untouched by an in-plane rotation. This is why motion now behaves
identically whether you hold the phone in portrait or landscape.

* `ROTATION_90` / `ROTATION_270` are both handled and re-checked on every display change, so
  turning the phone around in landscape (which does not re-create the activity) is picked up too.
* Settings → **Motion axes** shows the rotation the app currently detects and lets you turn the
  remap off (old fixed portrait behaviour) or invert the landscape side if your device reports the
  opposite direction.

Orientation notes:

* **Landscape (default)** locks to `sensorLandscape` (both left- and right-handed landscape).
* **Portrait** uses the rebuilt portrait layout (shoulders on top, d-pad bottom-left,
  A/B/X/Y bottom-right, system row along the bottom).
* **Automatic** follows the device; rotating re-creates the activity, and the UDP server, the
  gamepad listener and the UI refresh thread are stopped in `onDestroy`, so the new instance
  rebinds port 26760 cleanly. The emulator may need to reconnect after a rotation.

The manifest still declares `android:screenOrientation="sensorLandscape"` — that is just the
value used before the stored preference is applied in `onCreate`.

---

## Limitations / things to know

* **Motion comes from the phone.** A pad's own gyro is not reachable through public Android APIs.
  Put the phone on the table or in a stand for a “pad + phone motion” setup.
* The `USB/OTG` vs `Bluetooth` label is a best-effort guess (a USB HID device in `UsbManager`'s
  device list → USB). Input is identical either way; only the label and the DSU connection-type
  byte differ.
* Rumble from the emulator vibrates the **phone** (upstream feature), not the physical pad.
* Virtual joystick overlay: with a physical pad you do not need it (overflow → Joystick). When it
  is shown it sits in the lower centre and the two pads capture touches inside their own bounds;
  the rest of the overlay is transparent to touches.
* The app is a debug-buildable fork of an unmaintained project; no Play Store signing is included.

---

## Verification done in this repo

* All Java sources parse (`javalang`), no unresolved `R.*` resource references, no missing
  strings/colors/drawables/layouts/menus; every id used by `findViewById` exists in both layouts
  (dialog/`inflate`-only ids live in their own layouts).
* The Gradle build itself must run where the Android SDK and Maven/JitPack repositories are
  reachable (this workspace has neither), so the first real compile is the CI workflow/manual build.

---

## Credits & license

* Original project: **[PlayXboxtion963/AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU)** — MIT.
  All upstream code is kept as-is, except for the additions described above.
* DSU protocol documentation: [v1993/cemuhook-protocol](https://github.com/v1993/cemuhook-protocol).
* Rumble support reference: [breeze2/dsu-controller-guides](https://github.com/breeze2/dsu-controller-guides).
* Virtual sticks: `com.gitee.y141111:RockerView`.

Distributed under the MIT License, see [LICENSE](LICENSE).

## Layout preview

A browser-viewable, clearly-labelled mock-up of the landscape layout (not a screenshot):
[`docs/landscape-layout-preview.html`](docs/landscape-layout-preview.html).
