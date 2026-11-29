package com.plawyue.AndroidDSU;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Surface;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

/**
 * Visible settings screen: orientation (landscape / portrait / automatic), physical controller
 * options, motion gains and the optional on-screen controls.
 *
 * <p>Everything is saved immediately into the shared preference file, so MainActivity picks the
 * changes up in {@code onResume()}.</p>
 */
public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView gyroValue;
    private TextView accValue;
    private boolean bindingUi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // keep the settings screen in the same orientation mode as the main screen
        AppPrefs.applyStoredOrientation(this);
        setContentView(R.layout.activity_settings);

        prefs = AppPrefs.get(this);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }

        bindOrientation();
        bindControllerSwitch();
        bindGains();
        bindSensorOrientation();
        bindOnScreenControls();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshControllerStatus();
        refreshRotationStatus();
    }

    /* ------------------------------------------------------------------ */

    private void bindOrientation() {
        RadioGroup group = findViewById(R.id.orientation_group);
        String mode = AppPrefs.getOrientation(this);

        bindingUi = true;
        if (AppPrefs.ORIENTATION_PORTRAIT.equals(mode)) {
            group.check(R.id.radio_portrait);
        } else if (AppPrefs.ORIENTATION_AUTO.equals(mode)) {
            group.check(R.id.radio_auto);
        } else {
            group.check(R.id.radio_landscape);
        }
        bindingUi = false;

        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                if (bindingUi) {
                    return;
                }
                String selected;
                if (checkedId == R.id.radio_portrait) {
                    selected = AppPrefs.ORIENTATION_PORTRAIT;
                } else if (checkedId == R.id.radio_auto) {
                    selected = AppPrefs.ORIENTATION_AUTO;
                } else {
                    selected = AppPrefs.ORIENTATION_LANDSCAPE;
                }
                AppPrefs.setOrientation(SettingsActivity.this, selected);
                // applies immediately; the screens are re-created with the matching layout
                AppPrefs.applyOrientation(SettingsActivity.this, selected);
            }
        });
    }

    private void refreshControllerStatus() {
        TextView status = findViewById(R.id.settings_controller_status);
        if (status == null) {
            return;
        }
        String name = GamepadManager.findConnectedGamepadName(this);
        if (name == null) {
            status.setText(R.string.Settings_ControllerNone);
        } else {
            status.setText(getString(R.string.Settings_ControllerFound) + " " + name);
        }
    }

    private void bindControllerSwitch() {
        SwitchCompat swap = findViewById(R.id.switch_swap_ab);
        swap.setChecked(prefs.getBoolean(AppPrefs.KEY_SWAP_AB, false));
        swap.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(AppPrefs.KEY_SWAP_AB, isChecked).apply();
            }
        });
    }

    private void bindGains() {
        SeekBar gyro = findViewById(R.id.seek_gyro);
        SeekBar acc = findViewById(R.id.seek_acc);
        gyroValue = findViewById(R.id.text_gyro_value);
        accValue = findViewById(R.id.text_acc_value);

        float gyroGain = prefs.getFloat(AppPrefs.KEY_GYRO_GAIN, AppPrefs.DEFAULT_GYRO_GAIN);
        float accGain = prefs.getFloat(AppPrefs.KEY_ACC_GAIN, AppPrefs.DEFAULT_ACC_GAIN);

        gyro.setProgress(Math.round(gyroGain * 10f));
        acc.setProgress(Math.round(accGain * 10f));
        gyroValue.setText(formatGain(gyroGain));
        accValue.setText(formatGain(accGain));

        gyro.setOnSeekBarChangeListener(new GainListener(AppPrefs.KEY_GYRO_GAIN, gyroValue));
        acc.setOnSeekBarChangeListener(new GainListener(AppPrefs.KEY_ACC_GAIN, accValue));
    }

    private void bindSensorOrientation() {
        SwitchCompat follow = findViewById(R.id.switch_sensor_follow);
        follow.setChecked(prefs.getBoolean(AppPrefs.KEY_SENSOR_FOLLOW_SCREEN, true));
        follow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(AppPrefs.KEY_SENSOR_FOLLOW_SCREEN, isChecked).apply();
            }
        });

        SwitchCompat invert = findViewById(R.id.switch_sensor_invert);
        invert.setChecked(prefs.getBoolean(AppPrefs.KEY_SENSOR_INVERT_LANDSCAPE, false));
        invert.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(AppPrefs.KEY_SENSOR_INVERT_LANDSCAPE, isChecked).apply();
            }
        });
    }

    /** Shows the rotation the app currently sees, so the invert switch is easy to reason about. */
    private void refreshRotationStatus() {
        TextView status = findViewById(R.id.settings_rotation_status);
        if (status == null) {
            return;
        }
        int rotation = getWindowManager().getDefaultDisplay().getRotation();
        int degrees = 0;
        if (rotation == Surface.ROTATION_90) {
            degrees = 90;
        } else if (rotation == Surface.ROTATION_180) {
            degrees = 180;
        } else if (rotation == Surface.ROTATION_270) {
            degrees = 270;
        }
        status.setText(getString(R.string.Settings_CurrentRotation) + " " + degrees + "\u00B0");
    }

    private void bindOnScreenControls() {
        SwitchCompat joystick = findViewById(R.id.switch_joystick);
        joystick.setChecked(prefs.getBoolean(AppPrefs.KEY_SHOW_JOYSTICK, false));
        joystick.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(AppPrefs.KEY_SHOW_JOYSTICK, isChecked).apply();
            }
        });

        SwitchCompat touchpad = findViewById(R.id.switch_touchpad);
        touchpad.setChecked(prefs.getBoolean(AppPrefs.KEY_SHOW_TOUCHPAD, false));
        touchpad.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(AppPrefs.KEY_SHOW_TOUCHPAD, isChecked).apply();
            }
        });
    }

    private static String formatGain(float gain) {
        return String.format(Locale.US, "%.1f", gain);
    }

    private final class GainListener implements SeekBar.OnSeekBarChangeListener {

        private final String key;
        private final TextView valueLabel;

        GainListener(String key, TextView valueLabel) {
            this.key = key;
            this.valueLabel = valueLabel;
        }

        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            float gain = progress / 10f;
            valueLabel.setText(formatGain(gain));
            prefs.edit().putFloat(key, gain).apply();
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}
