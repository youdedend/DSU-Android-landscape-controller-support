package com.plawyue.AndroidDSU;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;

/**
 * Single place for the keys of the app preferences, plus the orientation helper used by
 * {@link MainActivity} and {@link SettingsActivity}.
 *
 * <p>The same "PREFS_NAME" file is used by the original upstream code, so its existing keys
 * ("sensisavin", "accsensisavin", "gamepad_swap", button labels...) keep working.</p>
 */
public final class AppPrefs {

    public static final String PREFS_NAME = "PREFS_NAME";

    /* Screen orientation: landscape (default), portrait, auto */
    public static final String KEY_ORIENTATION = "orientation_mode";
    public static final String ORIENTATION_LANDSCAPE = "landscape";
    public static final String ORIENTATION_PORTRAIT = "portrait";
    public static final String ORIENTATION_AUTO = "auto";

    /* Motion gains, written by the gain dialog and by Settings */
    public static final String KEY_GYRO_GAIN = "sensisavin";
    public static final String KEY_ACC_GAIN = "accsensisavin";
    public static final float DEFAULT_GYRO_GAIN = 0.9f;
    public static final float DEFAULT_ACC_GAIN = 1.0f;

    /* Physical controller */
    public static final String KEY_SWAP_AB = "gamepad_swap";

    /* Motion sensors: rotate the axes with the screen, and optionally invert the landscape side */
    public static final String KEY_SENSOR_FOLLOW_SCREEN = "sensor_follow_screen";
    public static final String KEY_SENSOR_INVERT_LANDSCAPE = "sensor_invert_landscape";

    /* Optional on-screen controls */
    public static final String KEY_SHOW_JOYSTICK = "show_joystick";
    public static final String KEY_SHOW_TOUCHPAD = "show_touchpad";

    public static final int DSU_PORT = 26760;

    private AppPrefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getOrientation(Context context) {
        return get(context).getString(KEY_ORIENTATION, ORIENTATION_LANDSCAPE);
    }

    public static void setOrientation(Context context, String mode) {
        get(context).edit().putString(KEY_ORIENTATION, mode).apply();
    }

    /** Applies the stored orientation to an activity (no-op when it is already correct). */
    public static void applyOrientation(Activity activity, String mode) {
        int requested;
        if (ORIENTATION_PORTRAIT.equals(mode)) {
            requested = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
        } else if (ORIENTATION_AUTO.equals(mode)) {
            requested = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
        } else {
            requested = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        }
        if (activity.getRequestedOrientation() != requested) {
            activity.setRequestedOrientation(requested);
        }
    }

    public static void applyStoredOrientation(Activity activity) {
        applyOrientation(activity, getOrientation(activity));
    }
}
