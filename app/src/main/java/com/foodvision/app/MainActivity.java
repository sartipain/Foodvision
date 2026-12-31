package com.foodvision.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CaptureRequest;
import android.os.Bundle;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.graphics.SurfaceTexture;
import android.widget.*;
import java.util.Arrays;

public class MainActivity extends Activity {

    TextureView cameraView;
    CameraDevice camera;
    TextView status;
    LinearLayout checklist;
    boolean hindi = false;
    boolean[] checked = new boolean[4];

    String[] english = {
        "Holes or cracks",
        "Mould or unusual spots",
        "Soft or damaged areas",
        "Visible insects"
    };

    String[] hindiText = {
        "छेद या दरार",
        "फफूंदी या असामान्य धब्बे",
        "नरम या खराब हिस्सा",
        "दिखने वाले कीड़े"
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(20, 20, 20, 20);
        layout.setBackgroundColor(0xff10251e);

        TextView title = new TextView(this);
        title.setText("🌿 FOODVISION");
        title.setTextSize(28);
        title.setTextColor(0xff91e3ac);
        layout.addView(title);

        Button language = new Button(this);
        language.setText("English / हिन्दी");
        layout.addView(language);

        status = new TextView(this);
        status.setText("Camera starting...");
        status.setTextColor(-1);
        layout.addView(status);

        cameraView = new TextureView(this);
        layout.addView(cameraView,
            new LinearLayout.LayoutParams(-1, 0, 1));

        checklist = new LinearLayout(this);
        checklist.setOrientation(1);
        layout.addView(checklist);

        TextView warning = new TextView(this);
        warning.setText(
            "Manual inspection only. This app cannot " +
            "detect hidden worms, germs or internal infection. " +
            "Clear appearance does not prove food safety."
        );
        warning.setTextColor(0xffffcc80);
        layout.addView(warning);

        setContentView(layout);

        renderChecklist();

        language.setOnClickListener(v -> {
            hindi = !hindi;
            renderChecklist();
        });

        cameraView.setSurfaceTextureListener(
            new TextureView.SurfaceTextureListener() {
                public void onSurfaceTextureAvailable(
                    SurfaceTexture s, int w, int h) {
                    checkCamera();
                }

                public void onSurfaceTextureSizeChanged(
                    SurfaceTexture s, int w, int h) {}

                public boolean onSurfaceTextureDestroyed(
                    SurfaceTexture s) {
                    closeCamera();
                    return true;
                }

                public void onSurfaceTextureUpdated(
                    SurfaceTexture s) {}
            }
        );
    }

    void renderChecklist() {
        checklist.removeAllViews();

        for (int i = 0; i < 4; i++) {
            final int index = i;

            CheckBox box = new CheckBox(this);
            box.setText(hindi ? hindiText[i] : english[i]);
            box.setTextColor(-1);
            box.setChecked(checked[i]);

            box.setOnCheckedChangeListener(
                (button, value) -> checked[index] = value
            );

            checklist.addView(box);
        }
    }

    void checkCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            requestPermissions(
                new String[]{Manifest.permission.CAMERA}, 1
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode, String[] permissions, int[] results
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results
        );

        if (requestCode == 1 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            status.setText("Camera permission required");
        }
    }

    void openCamera() {
        try {
            CameraManager manager =
                (CameraManager) getSystemService(CAMERA_SERVICE);

            for (String id : manager.getCameraIdList()) {
                CameraCharacteristics characteristics =
                    manager.getCameraCharacteristics(id);

                Integer facing = characteristics.get(
                    CameraCharacteristics.LENS_FACING
                );

                if (facing != null &&
                    facing == CameraCharacteristics.LENS_FACING_BACK) {

                    manager.openCamera(
                        id,
                        new CameraDevice.StateCallback() {
                            public void onOpened(CameraDevice device) {
                                camera = device;
                                startPreview();
                            }

                            public void onDisconnected(
                                CameraDevice device
                            ) {
                                device.close();
                            }

                            public void onError(
                                CameraDevice device, int error
                            ) {
                                device.close();
                                runOnUiThread(() ->
                                    status.setText("Camera error")
                                );
                            }
                        },
                        null
                    );
                    return;
                }
            }

            status.setText("Rear camera unavailable");

        } catch (Exception e) {
            status.setText("Camera unavailable");
        }
    }

    void startPreview() {
        try {
            SurfaceTexture texture =
                cameraView.getSurfaceTexture();

            if (texture == null || camera == null) return;

            texture.setDefaultBufferSize(1280, 720);
            Surface surface = new Surface(texture);

            CaptureRequest.Builder request =
                camera.createCaptureRequest(
                    CameraDevice.TEMPLATE_PREVIEW
                );

            request.addTarget(surface);

            camera.createCaptureSession(
                Arrays.asList(surface),
                new CameraCaptureSession.StateCallback() {
                    public void onConfigured(
                        CameraCaptureSession session
                    ) {
                        try {
                            session.setRepeatingRequest(
                                request.build(), null, null
                            );
                            runOnUiThread(() ->
                                status.setText("Live rear camera")
                            );
                        } catch (Exception ignored) {}
                    }

                    public void onConfigureFailed(
                        CameraCaptureSession session
                    ) {
                        runOnUiThread(() ->
                            status.setText("Preview failed")
                        );
                    }
                },
                null
            );

        } catch (Exception e) {
            runOnUiThread(() ->
                status.setText("Preview unavailable")
            );
        }
    }

    void closeCamera() {
        if (camera != null) {
            camera.close();
            camera = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        closeCamera();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cameraView != null && cameraView.isAvailable()
                && camera == null) {
            checkCamera();
        }
    }
}
