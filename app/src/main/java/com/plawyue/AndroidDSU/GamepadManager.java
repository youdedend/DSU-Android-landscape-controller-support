package com.plawyue.AndroidDSU;

import android.content.Context;
import android.hardware.input.InputManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.Looper;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Feeds a physical gamepad into the DSU controller data.
 *
 * <p>Android exposes every game controller through the same input pipeline, no matter how it is
 * attached: USB/OTG pads show up as {@link InputDevice}s with {@code SOURCE_JOYSTICK}, Bluetooth
 * (HID) pads show up exactly the same way. That is why a single implementation covers both
 * transports - the framework already did the transport work.</p>
 *
 * <p>Key events and generic motion events are translated to the DSU button / stick / trigger
 * fields of the shared {@link DsuCtrlType} instance. On-screen button views are highlighted as a
 * visual confirmation and the connected device is reported to the UI.</p>
 */
public class GamepadManager implements InputManager.InputDeviceListener {

    /** Callbacks used to paint the UI. */
    public interface Listener {
        /** Highlight an on-screen button (0 = ignore). */
        void onGamepadButtonVisual(int viewId, boolean pressed);

        /** Report the active controller, {@code connectionType} is a DsuCtrlType.CONNECTION_* value. */
        void onGamepadChanged(String label, int connectionType);
    }

    /* ------------------------------------------------------------------ */
    /* Logical buttons                                                     */
    /* ------------------------------------------------------------------ */
    private static final int BTN_A = 1;
    private static final int BTN_B = 2;
    private static final int BTN_X = 3;
    private static final int BTN_Y = 4;
    private static final int BTN_L1 = 5;
    private static final int BTN_R1 = 6;
    private static final int BTN_L2 = 7;
    private static final int BTN_R2 = 8;
    private static final int BTN_L3 = 9;
    private static final int BTN_R3 = 10;
    private static final int BTN_OPTION = 11;
    private static final int BTN_SHARE = 12;
    private static final int BTN_PS = 13;
    private static final int BTN_DPAD_UP = 14;
    private static final int BTN_DPAD_DOWN = 15;
    private static final int BTN_DPAD_LEFT = 16;
    private static final int BTN_DPAD_RIGHT = 17;
    private static final int BTN_COUNT = BTN_DPAD_RIGHT;

    /** Radial dead zone of the analog sticks. */
    private static final float STICK_DEADZONE = 0.15f;
    /** Analog triggers are treated as pressed above this value. */
    private static final float TRIGGER_THRESHOLD = 0.45f;

    private final Context context;
    private final DsuCtrlType data;
    private final Map<Integer, Boolean> pressedViews = new HashMap<Integer, Boolean>();

    private Listener listener;
    private InputManager inputManager;
    private Handler handler;

    /** Digital state reported through key events (face buttons, shoulders, dpad keys...). */
    private final boolean[] keyPressed = new boolean[BTN_COUNT + 1];
    /** D-pad state reported through the hat axis of a stick. */
    private final boolean[] hatPressed = new boolean[BTN_COUNT + 1];
    /** Trigger state reported through analog axes. */
    private final boolean[] axisPressed = new boolean[BTN_COUNT + 1];

    private InputDevice activeDevice;
    private boolean swapAB;
    private boolean running;

    public GamepadManager(Context context, DsuCtrlType data) {
        this.context = context.getApplicationContext();
        this.data = data;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /* ------------------------------------------------------------------ */
    /* Lifecycle                                                           */
    /* ------------------------------------------------------------------ */

    public void start() {
        if (running) {
            return;
        }
        running = true;
        handler = new Handler(Looper.getMainLooper());
        inputManager = (InputManager) context.getSystemService(Context.INPUT_SERVICE);
        if (inputManager != null) {
            inputManager.registerInputDeviceListener(this, handler);
        }
        refreshActiveDevice();
    }

    public void stop() {
        running = false;
        if (inputManager != null) {
            try {
                inputManager.unregisterInputDeviceListener(this);
            } catch (Throwable ignored) {
            }
        }
        inputManager = null;
        activeDevice = null;
    }

    @Override
    public void onInputDeviceAdded(int deviceId) {
        refreshActiveDevice();
    }

    @Override
    public void onInputDeviceRemoved(int deviceId) {
        if (activeDevice != null && activeDevice.getId() == deviceId) {
            clearAllButtons();
        }
        refreshActiveDevice();
    }

    @Override
    public void onInputDeviceChanged(int deviceId) {
        refreshActiveDevice();
    }

    /* ------------------------------------------------------------------ */
    /* Options                                                             */
    /* ------------------------------------------------------------------ */

    public boolean isSwapAB() {
        return swapAB;
    }

    /** Swaps A/B and X/Y so Nintendo style pads keep their printed labels. */
    public void setSwapAB(boolean swap) {
        this.swapAB = swap;
        clearAllButtons();
    }

    public String getControllerLabel() {
        if (activeDevice == null) {
            return context.getString(R.string.controller_none);
        }
        String name = activeDevice.getName();
        if (name == null || name.length() == 0) {
            name = context.getString(R.string.controller_unknown);
        }
        if (isUsbControllerAttached()) {
            return context.getString(R.string.controller_usb, name);
        }
        return context.getString(R.string.controller_bt, name);
    }

    public int getConnectionType() {
        if (activeDevice == null) {
            return DsuCtrlType.CONNECTION_BLUETOOTH;
        }
        return isUsbControllerAttached()
                ? DsuCtrlType.CONNECTION_USB
                : DsuCtrlType.CONNECTION_BLUETOOTH;
    }

    /* ------------------------------------------------------------------ */
    /* Input handling                                                      */
    /* ------------------------------------------------------------------ */

    /** @return true when the event was produced by a gamepad and consumed. */
    public boolean handleKeyEvent(KeyEvent event) {
        if (event == null || !running || !isGamepadSource(event.getSource())) {
            return false;
        }
        int button = buttonForKeyCode(event.getKeyCode());
        if (button == 0) {
            return false;
        }
        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                keyPressed[button] = true;
                refreshButton(button);
            }
            return true;
        }
        if (action == KeyEvent.ACTION_UP) {
            keyPressed[button] = false;
            refreshButton(button);
            return true;
        }
        return true;
    }

    /** @return true when the event was produced by a gamepad and consumed. */
    public boolean handleMotionEvent(MotionEvent event) {
        if (event == null || !running || !isGamepadSource(event.getSource())) {
            return false;
        }
        InputDevice device = getDevice(event.getDeviceId());
        if (device == null) {
            return false;
        }

        boolean handled = false;

        /* Left stick: X / Y */
        if (hasAxis(device, MotionEvent.AXIS_X) || hasAxis(device, MotionEvent.AXIS_Y)) {
            updateStick(true,
                    event.getAxisValue(MotionEvent.AXIS_X),
                    event.getAxisValue(MotionEvent.AXIS_Y));
            handled = true;
        }

        /* Right stick: Z / RZ on standard pads, RX / RY on pads that use them instead */
        if (hasAxis(device, MotionEvent.AXIS_Z) || hasAxis(device, MotionEvent.AXIS_RZ)) {
            updateStick(false,
                    event.getAxisValue(MotionEvent.AXIS_Z),
                    event.getAxisValue(MotionEvent.AXIS_RZ));
            handled = true;
        } else if (hasAxis(device, MotionEvent.AXIS_RX) || hasAxis(device, MotionEvent.AXIS_RY)) {
            updateStick(false,
                    event.getAxisValue(MotionEvent.AXIS_RX),
                    event.getAxisValue(MotionEvent.AXIS_RY));
            handled = true;
        }

        /* D-pad reported as a hat switch */
        if (hasAxis(device, MotionEvent.AXIS_HAT_X) || hasAxis(device, MotionEvent.AXIS_HAT_Y)) {
            float hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X);
            float hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y);
            setHat(BTN_DPAD_LEFT, hatX <= -0.5f);
            setHat(BTN_DPAD_RIGHT, hatX >= 0.5f);
            setHat(BTN_DPAD_UP, hatY <= -0.5f);
            setHat(BTN_DPAD_DOWN, hatY >= 0.5f);
            handled = true;
        }

        /* Analog triggers */
        float leftTrigger = triggerValue(device, event,
                MotionEvent.AXIS_LTRIGGER, MotionEvent.AXIS_BRAKE);
        float rightTrigger = triggerValue(device, event,
                MotionEvent.AXIS_RTRIGGER, MotionEvent.AXIS_GAS);
        if (!Float.isNaN(leftTrigger)) {
            setAxisButton(BTN_L2, leftTrigger > TRIGGER_THRESHOLD);
            handled = true;
        }
        if (!Float.isNaN(rightTrigger)) {
            setAxisButton(BTN_R2, rightTrigger > TRIGGER_THRESHOLD);
            handled = true;
        }

        return handled;
    }

    /* ------------------------------------------------------------------ */
    /* Applying state                                                      */
    /* ------------------------------------------------------------------ */

    private void refreshButton(int button) {
        int effective = swapAB ? swapped(button) : button;
        boolean down = keyPressed[button] || hatPressed[button] || axisPressed[button];

        switch (effective) {
            case BTN_A:
                data.A = down ? 255 : 0;
                break;
            case BTN_B:
                data.B = down ? 255 : 0;
                break;
            case BTN_X:
                data.X = down ? 255 : 0;
                break;
            case BTN_Y:
                data.Y = down ? 255 : 0;
                break;
            case BTN_L1:
                data.L1 = down ? 255 : 0;
                break;
            case BTN_R1:
                data.R1 = down ? 255 : 0;
                break;
            case BTN_L2:
                data.L2 = down ? 255 : 0;
                break;
            case BTN_R2:
                data.R2 = down ? 255 : 0;
                break;
            case BTN_L3:
                data.L3 = down ? 1 : 0;
                break;
            case BTN_R3:
                data.R3 = down ? 1 : 0;
                break;
            case BTN_OPTION:
                data.Option = down ? 1 : 0;
                break;
            case BTN_SHARE:
                data.Share = down ? 1 : 0;
                break;
            case BTN_PS:
                data.PS = down ? 1 : 0;
                break;
            case BTN_DPAD_UP:
                data.Dpad_UP = down ? 255 : 0;
                break;
            case BTN_DPAD_DOWN:
                data.Dpad_Down = down ? 255 : 0;
                break;
            case BTN_DPAD_LEFT:
                data.Dpad_Left = down ? 255 : 0;
                break;
            case BTN_DPAD_RIGHT:
                data.Dpad_Right = down ? 255 : 0;
                break;
            default:
                return;
        }
        notifyVisual(viewIdFor(effective), down);
    }

    private void setHat(int button, boolean down) {
        if (hatPressed[button] == down) {
            return;
        }
        hatPressed[button] = down;
        refreshButton(button);
    }

    private void setAxisButton(int button, boolean down) {
        if (axisPressed[button] == down) {
            return;
        }
        axisPressed[button] = down;
        refreshButton(button);
    }

    private void clearAllButtons() {
        for (int i = 1; i <= BTN_COUNT; i++) {
            boolean wasDown = keyPressed[i] || hatPressed[i] || axisPressed[i];
            keyPressed[i] = false;
            hatPressed[i] = false;
            axisPressed[i] = false;
            if (wasDown) {
                refreshButton(i);
            }
        }
        data.left_stick_x = 128;
        data.left_stick_y = 128;
        data.right_stick_x = 128;
        data.right_stick_y = 128;
    }

    private void updateStick(boolean left, float x, float y) {
        double magnitude = Math.sqrt(x * x + y * y);
        float outX = 0f;
        float outY = 0f;
        if (magnitude > STICK_DEADZONE) {
            double scaled = (Math.min(magnitude, 1.0d) - STICK_DEADZONE) / (1.0d - STICK_DEADZONE);
            outX = (float) (x / magnitude * scaled);
            outY = (float) (y / magnitude * scaled);
        }
        int dsuX = toDsuX(outX);
        int dsuY = toDsuY(outY);
        if (left) {
            data.left_stick_x = dsuX;
            data.left_stick_y = dsuY;
        } else {
            data.right_stick_x = dsuX;
            data.right_stick_y = dsuY;
        }
    }

    /** Axis value (-1..1) to DSU byte, right is positive. */
    private static int toDsuX(float value) {
        int v = 128 + Math.round(value * 127f);
        return Math.max(0, Math.min(255, v));
    }

    /** Axis value (-1..1) to DSU byte, up is positive. */
    private static int toDsuY(float value) {
        int v = 128 - Math.round(value * 127f);
        return Math.max(0, Math.min(255, v));
    }

    private int swapped(int button) {
        switch (button) {
            case BTN_A:
                return BTN_B;
            case BTN_B:
                return BTN_A;
            case BTN_X:
                return BTN_Y;
            case BTN_Y:
                return BTN_X;
            default:
                return button;
        }
    }

    private int viewIdFor(int button) {
        switch (button) {
            case BTN_A:
                return R.id.button_A;
            case BTN_B:
                return R.id.button_B;
            case BTN_X:
                return R.id.Square;
            case BTN_Y:
                return R.id.Tri;
            case BTN_L1:
                return R.id.button_DEDUCE;
            case BTN_R1:
                return R.id.button_PLUS;
            case BTN_L2:
                return R.id.button_L2;
            case BTN_R2:
                return R.id.button_R2;
            case BTN_L3:
                return R.id.buttonL3;
            case BTN_R3:
                return R.id.buttonR3;
            case BTN_OPTION:
                return R.id.buttonOption;
            case BTN_SHARE:
                return R.id.buttonShare;
            case BTN_PS:
                return R.id.button_home;
            case BTN_DPAD_UP:
                return R.id.button_dUp;
            case BTN_DPAD_DOWN:
                return R.id.button_Ddown;
            case BTN_DPAD_LEFT:
                return R.id.button_Dleft;
            case BTN_DPAD_RIGHT:
                return R.id.button_Dright;
            default:
                return 0;
        }
    }

    private void notifyVisual(int viewId, boolean down) {
        if (listener == null || viewId == 0) {
            return;
        }
        Boolean previous = pressedViews.get(viewId);
        if (previous != null && previous.booleanValue() == down) {
            return;
        }
        pressedViews.put(viewId, Boolean.valueOf(down));
        listener.onGamepadButtonVisual(viewId, down);
    }

    /* ------------------------------------------------------------------ */
    /* Device discovery                                                    */
    /* ------------------------------------------------------------------ */

    /** Name of the first connected gamepad, or null when none is attached (used by Settings). */
    public static String findConnectedGamepadName(Context context) {
        try {
            InputManager manager = (InputManager) context.getSystemService(Context.INPUT_SERVICE);
            if (manager == null) {
                return null;
            }
            int[] ids = manager.getInputDeviceIds();
            for (int i = 0; i < ids.length; i++) {
                InputDevice device = manager.getInputDevice(ids[i]);
                if (device != null && isGamepad(device)) {
                    String name = device.getName();
                    if (name == null || name.length() == 0) {
                        return "gamepad";
                    }
                    return name;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private void refreshActiveDevice() {
        InputDevice device = findGamepad();
        activeDevice = device;
        if (listener != null) {
            listener.onGamepadChanged(getControllerLabel(), getConnectionType());
        }
    }

    private InputDevice findGamepad() {
        if (inputManager == null) {
            return null;
        }
        int[] ids = inputManager.getInputDeviceIds();
        for (int i = 0; i < ids.length; i++) {
            InputDevice device = inputManager.getInputDevice(ids[i]);
            if (device != null && isGamepad(device)) {
                return device;
            }
        }
        return null;
    }

    private InputDevice getDevice(int deviceId) {
        if (inputManager != null) {
            InputDevice device = inputManager.getInputDevice(deviceId);
            if (device != null) {
                return device;
            }
        }
        return InputDevice.getDevice(deviceId);
    }

    private static boolean isGamepad(InputDevice device) {
        int sources = device.getSources();
        return (sources & InputDevice.SOURCE_GAMEPAD) != 0
                || (sources & InputDevice.SOURCE_JOYSTICK) != 0
                || (sources & InputDevice.SOURCE_CLASS_JOYSTICK) != 0;
    }

    private static boolean isGamepadSource(int source) {
        return (source & InputDevice.SOURCE_GAMEPAD) != 0
                || (source & InputDevice.SOURCE_JOYSTICK) != 0
                || (source & InputDevice.SOURCE_CLASS_JOYSTICK) != 0;
    }

    private static boolean hasAxis(InputDevice device, int axis) {
        List<InputDevice.MotionRange> ranges = device.getMotionRanges();
        for (int i = 0; i < ranges.size(); i++) {
            if (ranges.get(i).getAxis() == axis) {
                return true;
            }
        }
        return false;
    }

    /** Returns the value of the first axis the device actually has, NaN when it has none. */
    private static float triggerValue(InputDevice device, MotionEvent event, int primary, int fallback) {
        if (hasAxis(device, primary)) {
            return event.getAxisValue(primary);
        }
        if (hasAxis(device, fallback)) {
            return event.getAxisValue(fallback);
        }
        return Float.NaN;
    }

    /**
     * Best effort transport detection: a USB HID device in the device list means a cable is
     * plugged in, otherwise the pad is assumed to be Bluetooth. It only affects the status text
     * and the connection-type byte sent to the emulator, input itself is identical.
     */
    private boolean isUsbControllerAttached() {
        try {
            UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
            if (usbManager == null) {
                return false;
            }
            Map<String, UsbDevice> devices = usbManager.getDeviceList();
            if (devices == null) {
                return false;
            }
            for (UsbDevice device : devices.values()) {
                for (int i = 0; i < device.getInterfaceCount(); i++) {
                    if (device.getInterface(i).getInterfaceClass() == 3) {
                        return true; // USB HID class
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static int buttonForKeyCode(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_A:
                return BTN_A;
            case KeyEvent.KEYCODE_BUTTON_B:
                return BTN_B;
            case KeyEvent.KEYCODE_BUTTON_X:
                return BTN_X;
            case KeyEvent.KEYCODE_BUTTON_Y:
                return BTN_Y;
            case KeyEvent.KEYCODE_BUTTON_L1:
                return BTN_L1;
            case KeyEvent.KEYCODE_BUTTON_R1:
                return BTN_R1;
            case KeyEvent.KEYCODE_BUTTON_L2:
                return BTN_L2;
            case KeyEvent.KEYCODE_BUTTON_R2:
                return BTN_R2;
            case KeyEvent.KEYCODE_BUTTON_THUMBL:
                return BTN_L3;
            case KeyEvent.KEYCODE_BUTTON_THUMBR:
                return BTN_R3;
            case KeyEvent.KEYCODE_BUTTON_START:
                return BTN_OPTION;
            case KeyEvent.KEYCODE_BUTTON_SELECT:
                return BTN_SHARE;
            case KeyEvent.KEYCODE_BUTTON_MODE:
                return BTN_PS;
            case KeyEvent.KEYCODE_DPAD_UP:
                return BTN_DPAD_UP;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return BTN_DPAD_DOWN;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return BTN_DPAD_LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return BTN_DPAD_RIGHT;

            /* Generic pads that only report numbered buttons */
            case KeyEvent.KEYCODE_BUTTON_1:
                return BTN_A;
            case KeyEvent.KEYCODE_BUTTON_2:
                return BTN_B;
            case KeyEvent.KEYCODE_BUTTON_3:
                return BTN_X;
            case KeyEvent.KEYCODE_BUTTON_4:
                return BTN_Y;
            case KeyEvent.KEYCODE_BUTTON_5:
                return BTN_L1;
            case KeyEvent.KEYCODE_BUTTON_6:
                return BTN_R1;
            case KeyEvent.KEYCODE_BUTTON_7:
                return BTN_L2;
            case KeyEvent.KEYCODE_BUTTON_8:
                return BTN_R2;
            case KeyEvent.KEYCODE_BUTTON_9:
                return BTN_SHARE;
            case KeyEvent.KEYCODE_BUTTON_10:
                return BTN_OPTION;
            case KeyEvent.KEYCODE_BUTTON_11:
                return BTN_L3;
            case KeyEvent.KEYCODE_BUTTON_12:
                return BTN_R3;
            case KeyEvent.KEYCODE_BUTTON_13:
                return BTN_PS;
            default:
                return 0;
        }
    }
}
