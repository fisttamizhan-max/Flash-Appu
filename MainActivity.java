package com.appu.flash;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.view.Gravity;
import android.view.ViewGroup;
import android.graphics.Typeface;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final int CAMERA_PERMISSION_REQUEST = 101;
    private CameraManager cameraManager;
    private String cameraId;
    private Switch flashSwitch;
    private boolean pendingTurnOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            for (String id : cameraManager.getCameraIdList()) {
                Boolean hasFlash = cameraManager.getCameraCharacteristics(id)
                        .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (Boolean.TRUE.equals(hasFlash)) {
                    cameraId = id;
                    break;
                }
            }
        } catch (CameraAccessException ignored) { }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Hello Hem");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(25, 25, 25));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        flashSwitch = new Switch(this);
        flashSwitch.setText("Flash");
        flashSwitch.setTextSize(20);
        flashSwitch.setTextColor(Color.DKGRAY);
        flashSwitch.setShowText(true);
        flashSwitch.setTextOn("ON");
        flashSwitch.setTextOff("OFF");
        flashSwitch.setChecked(false);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = 36;
        layout.addView(title, titleParams);
        layout.addView(flashSwitch);

        setContentView(layout);

        flashSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) turnFlashOn();
            else turnFlashOff();
        });

        if (cameraId == null) {
            flashSwitch.setEnabled(false);
            flashSwitch.setText("Flash not available");
        }
    }

    private void turnFlashOn() {
        if (cameraId == null) return;
        if (Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            pendingTurnOn = true;
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
            return;
        }
        setTorch(true);
    }

    private void turnFlashOff() {
        pendingTurnOn = false;
        setTorch(false);
    }

    private void setTorch(boolean enabled) {
        try {
            if (cameraId != null) cameraManager.setTorchMode(cameraId, enabled);
        } catch (CameraAccessException | IllegalArgumentException e) {
            flashSwitch.setOnCheckedChangeListener(null);
            flashSwitch.setChecked(false);
            flashSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) turnFlashOn();
                else turnFlashOff();
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingTurnOn) setTorch(true);
            } else {
                flashSwitch.setChecked(false);
            }
            pendingTurnOn = false;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Keep the torch state controlled by the switch while the app is open.
    }

    @Override
    protected void onDestroy() {
        setTorch(false);
        super.onDestroy();
    }
}
