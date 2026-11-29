package com.plawyue.AndroidDSU;

import android.app.Activity;
import android.hardware.display.DisplayManager;
import android.view.Display;
import android.view.Surface;

/**
 * Rotates the raw accelerometer / gyroscope values from the phone's natural coordinate system
 * (portrait on phones) into the current <b>screen</b> coordinate system.
 *
 * <p>Android never rotates the sensor axes with the UI: device X is always "right" and device Y
 * always "up" <i>as printed on the phone</i>. That is why motion felt perfect in portrait but
 * looked rotated by 90 degrees in landscape - the DSU mapping in {@link MainActivity} assumes the
 * phone is upright.</p>
 *
 * <p>The remap follows the platform convention of {@code Display.getRotation()}:</p>
 * <ul>
 *     <li>{@code ROTATION_0} - device upright: x, y unchanged</li>
 *     <li>{@code ROTATION_90} - device turned 90 deg counter-clockwise (top edge to the left):
 *         screen x = -device y, screen y = device x</li>
 *     <li>{@code ROTATION_180} - upside down: -x, -y</li>
 *     <li>{@code ROTATION_270} - device turned 90 deg clockwise (top edge to the right):
 *         screen x = device y, screen y = -device x</li>
 * </ul>
 *
 * <p>The z axis (out of the screen) is unaffected by an in-plane rotation.</p>
 */
public class SensorOrientation implements DisplayManager.DisplayListener {

    private static final int ROTATION_UNKNOWN = -1;

    private final Activity activity;
    private final float[] remapped = new float[3];

    private DisplayManager displayManager;
    private int screenRotation = Surface.ROTATION_0;
    private boolean followScreen = true;
    private boolean invertLandscape = false;
    private boolean running = false;

    public SensorOrientation(Activity activity) {
        this.activity = activity;
        updateRotation();
    }

    /** Starts listening for display (rotation) changes. Call from onResume. */
    public void start() {
        updateRotation();
        if (running) {
            return;
        }
        running = true;
        displayManager = (DisplayManager) activity.getSystemService(Activity.DISPLAY_SERVICE);
        if (displayManager != null) {
            try {
                displayManager.registerDisplayListener(this, null);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Stops listening for rotation changes. Call from onPause. */
    public void stop() {
        running = false;
        if (displayManager != null) {
            try {
                displayManager.unregisterDisplayListener(this);
            } catch (Throwable ignored) {
            }
        }
        displayManager = null;
    }

    /** When false the sensors keep their fixed natural (portrait) axes - the old behaviour. */
    public void setFollowScreen(boolean follow) {
        this.followScreen = follow;
    }

    /** Swaps ROTATION_90 and ROTATION_270 for devices that report the opposite direction. */
    public void setInvertLandscape(boolean invert) {
        this.invertLandscape = invert;
    }

    public boolean isFollowScreen() {
        return followScreen;
    }

    public boolean isInvertLandscape() {
        return invertLandscape;
    }

    public int getScreenRotation() {
        return screenRotation;
    }

    /** Reads the current rotation of the display; safe to call from any UI callback. */
    public void updateRotation() {
        try {
            Display display = activity.getWindowManager().getDefaultDisplay();
            if (display != null) {
                screenRotation = display.getRotation();
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Remaps one sensor sample.
     *
     * @param values the raw {@code SensorEvent.values} (at least 3 elements)
     * @return a reused 3 element array expressed in screen coordinates
     */
    public float[] remap(float[] values) {
        float x = values[0];
        float y = values[1];
        remapped[2] = values[2];

        if (!followScreen) {
            remapped[0] = x;
            remapped[1] = y;
            return remapped;
        }

        int rotation = screenRotation;
        if (invertLandscape) {
            if (rotation == Surface.ROTATION_90) {
                rotation = Surface.ROTATION_270;
            } else if (rotation == Surface.ROTATION_270) {
                rotation = Surface.ROTATION_90;
            }
        }

        switch (rotation) {
            case Surface.ROTATION_90:
                remapped[0] = -y;
                remapped[1] = x;
                break;
            case Surface.ROTATION_180:
                remapped[0] = -x;
                remapped[1] = -y;
                break;
            case Surface.ROTATION_270:
                remapped[0] = y;
                remapped[1] = -x;
                break;
            case ROTATION_UNKNOWN:
            case Surface.ROTATION_0:
            default:
                remapped[0] = x;
                remapped[1] = y;
                break;
        }
        return remapped;
    }

    /* ------------------------------------------------------------------ */
    /* DisplayManager.DisplayListener                                      */
    /* ------------------------------------------------------------------ */

    @Override
    public void onDisplayAdded(int displayId) {
    }

    @Override
    public void onDisplayRemoved(int displayId) {
    }

    @Override
    public void onDisplayChanged(int displayId) {
        // a rotation between the two landscape directions does not re-create the activity
        updateRotation();
    }
}
