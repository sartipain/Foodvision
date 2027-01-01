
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
import android.os.Handler;
import android.os.Looper;
import android.view.Surface;
import android.view.TextureView;
import android.graphics.SurfaceTexture;
import android.widget.*;
import android.view.ViewGroup;
import android.graphics.Color;

import java.util.Arrays;

public class MainActivity extends Activity {

    TextureView cameraView;
    CameraDevice camera;
    CameraCaptureSession previewSession;
Surface previewSurface;

Handler cameraHandler =
    new Handler(Looper.getMainLooper());

boolean cameraOpening = false;
boolean activityResumed = false;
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

    int dp(float value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        // Main screen
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(12));
        layout.setBackgroundColor(0xff10251e);

        // Responsive header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("🌿 FOODVISION");
        title.setTextSize(23);
        title.setSingleLine(true);
        title.setTextColor(0xff91e3ac);

        header.addView(title,
            new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
            ));

        Button language = new Button(this);
        language.setText("English / हिन्दी");
        language.setTextSize(12);
        language.setAllCaps(false);

        header.addView(language,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

        layout.addView(header);

        // Scrollable content
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(12), 0, dp(16));

        // Camera status
        status = new TextView(this);
        status.setText("Camera starting...");
        status.setTextSize(15);
        status.setTextColor(Color.WHITE);

        content.addView(status);

        // Responsive camera height
        float density = getResources()
            .getDisplayMetrics().density;

        float screenWidth =
            getResources().getDisplayMetrics().widthPixels
            / density;

        int cameraHeight = dp(
            Math.max(160,
                Math.min(240, (screenWidth - 32) * 9 / 16))
        );

        cameraView = new TextureView(this);

        LinearLayout.LayoutParams cameraParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                cameraHeight
            );

        cameraParams.setMargins(0, dp(10), 0, dp(16));

        content.addView(cameraView, cameraParams);

        // Safety checklist
        TextView checkTitle = new TextView(this);
        checkTitle.setText("Food Safety Inspection");
        checkTitle.setTextSize(19);
        checkTitle.setTextColor(0xff91e3ac);

        content.addView(checkTitle);

        checklist = new LinearLayout(this);
        checklist.setOrientation(LinearLayout.VERTICAL);

        content.addView(checklist);

        // Safety warning
        TextView warning = new TextView(this);

        warning.setText(
            "IMPORTANT SAFETY NOTICE\n\n" +
            "Manual inspection only. This app cannot " +
            "detect hidden worms, germs or internal infection. " +
            "Clear appearance does not prove food safety."
        );

        warning.setTextSize(14);
        warning.setTextColor(0xffffcc80);
        warning.setPadding(
            dp(12), dp(12), dp(12), dp(12)
        );

        content.addView(warning);

        scroll.addView(content,
            new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

        layout.addView(scroll,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1
            ));

        setContentView(layout);
layout.setOnApplyWindowInsetsListener((v, insets) -> {
    int top = insets.getSystemWindowInsetTop();
    int bottom = insets.getSystemWindowInsetBottom();

    v.setPadding(
        dp(16),
        dp(12) + top,
        dp(16),
        dp(12) + bottom
    );

    return insets;
});

layout.requestApplyInsets();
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
            box.setTextColor(Color.WHITE);
            box.setTextSize(15);
            box.setMinHeight(dp(48));
            box.setPadding(dp(4), dp(4), dp(4), dp(4));
            box.setChecked(checked[i]);

            box.setOnCheckedChangeListener(
                (button, value) -> checked[index] = value
            );

            checklist.addView(box,
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ));
        }
    }

    
void checkCamera() {

    if (!activityResumed ||
        cameraView == null ||
        !cameraView.isAvailable()) {
        return;
    }

    if (camera != null || cameraOpening) return;

    if (checkSelfPermission(Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {

        requestPermissions(
            new String[]{Manifest.permission.CAMERA}, 1
        );
        return;
    }

    openCamera();
}

@Override
public void onRequestPermissionsResult(
    int requestCode,
    String[] permissions,
    int[] results
) {
    super.onRequestPermissionsResult(
        requestCode, permissions, results
    );

    if (requestCode == 1) {

        if (results.length > 0 &&
            results[0] == PackageManager.PERMISSION_GRANTED) {

            checkCamera();

        } else {
            status.setText("Camera permission required");
        }
    }
}

void openCamera() {

    if (cameraOpening || camera != null) return;

    cameraOpening = true;

    try {

        CameraManager manager =
            (CameraManager) getSystemService(CAMERA_SERVICE);

        String rearCameraId = null;

        for (String id : manager.getCameraIdList()) {

            CameraCharacteristics characteristics =
                manager.getCameraCharacteristics(id);

            Integer facing = characteristics.get(
                CameraCharacteristics.LENS_FACING
            );

            if (facing != null &&
                facing == CameraCharacteristics.LENS_FACING_BACK) {

                rearCameraId = id;
                break;
            }
        }

        if (rearCameraId == null) {
            cameraOpening = false;
            status.setText("Rear camera unavailable");
            return;
        }

        status.setText("Opening camera...");

        manager.openCamera(
            rearCameraId,

            new CameraDevice.StateCallback() {

                @Override
                public void onOpened(CameraDevice device) {

                    cameraOpening = false;

                    if (!activityResumed ||
                        cameraView == null ||
                        !cameraView.isAvailable()) {

                        device.close();
                        return;
                    }

                    camera = device;
                    startPreview();
                }

                @Override
                public void onDisconnected(CameraDevice device) {

                    device.close();

                    if (camera == device) {
                        closeCamera();
                    }

                    status.setText("Camera disconnected");
                }

                @Override
                public void onError(
                    CameraDevice device, int error
                ) {

                    device.close();

                    if (camera == device) {
                        closeCamera();
                    }

                    cameraOpening = false;
                    status.setText("Camera error: " + error);
                }
            },

            cameraHandler
        );

    } catch (Exception e) {

        cameraOpening = false;
        status.setText("Camera unavailable: " + e.getMessage());
    }
}

void startPreview() {

    try {

        if (camera == null ||
            cameraView == null ||
            !cameraView.isAvailable()) {
            return;
        }

        SurfaceTexture texture =
            cameraView.getSurfaceTexture();

        if (texture == null) return;

        texture.setDefaultBufferSize(1280, 720);

        previewSurface = new Surface(texture);

        CaptureRequest.Builder request =
            camera.createCaptureRequest(
                CameraDevice.TEMPLATE_PREVIEW
            );

        request.addTarget(previewSurface);

        CameraDevice currentCamera = camera;

        currentCamera.createCaptureSession(
            Arrays.asList(previewSurface),

            new CameraCaptureSession.StateCallback() {

                @Override
                public void onConfigured(
                    CameraCaptureSession session
                ) {

                    if (camera != currentCamera ||
                        !activityResumed ||
                        !cameraView.isAvailable()) {

                        session.close();
                        return;
                    }

                    previewSession = session;

                    try {

                        session.setRepeatingRequest(
                            request.build(),
                            null,
                            cameraHandler
                        );

                        status.setText("Live rear camera");

                    } catch (Exception e) {

                        status.setText("Preview failed");
                        closeCamera();
                    }
                }

                @Override
                public void onConfigureFailed(
                    CameraCaptureSession session
                ) {

                    session.close();
                    status.setText("Preview configuration failed");
                }
            },

            cameraHandler
        );

    } catch (Exception e) {

        status.setText("Preview unavailable");
        closeCamera();
    }
}

void closeCamera() {

    if (previewSession != null) {
        previewSession.close();
        previewSession = null;
    }

    if (previewSurface != null) {
        previewSurface.release();
        previewSurface = null;
    }

    if (camera != null) {
        camera.close();
        camera = null;
    }

    cameraOpening = false;
}

@Override
protected void onPause() {

    activityResumed = false;

    closeCamera();

    super.onPause();
}

@Override
protected void onResume() {

    super.onResume();

    activityResumed = true;

    if (cameraView != null && cameraView.isAvailable()) {
        checkCamera();
    }
}
