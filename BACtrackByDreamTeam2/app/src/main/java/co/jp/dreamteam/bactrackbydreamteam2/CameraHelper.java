package co.jp.dreamteam.bactrackbydreamteam2;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.*;
import android.util.Base64;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;

import androidx.core.app.ActivityCompat;
import androidx.annotation.NonNull;

import java.io.ByteArrayOutputStream;
import java.util.Collections;

public class CameraHelper {

    private static final String TAG = "CameraHelper";

    public interface CameraCallback {
        void onCameraReady();
        void onPhotoSaved(String base64Image);
        void onPermissionDenied();
        void onError(String message);
    }

    private final Activity activity;
    private final TextureView textureView;
    private final CameraCallback callback;
    private final int permissionRequestCode;

    private CameraDevice mCameraDevice;
    private CameraCaptureSession mCaptureSession;
    private CaptureRequest mPreviewRequest;
    private CaptureRequest.Builder mPreviewRequestBuilder;

    // ★ 権限取得後に実行するアクションを保持
    private Runnable pendingAction = null;

    public CameraHelper(Activity activity,
                        TextureView textureView,
                        CameraCallback callback,
                        int permissionRequestCode) {
        this.activity = activity;
        this.textureView = textureView;
        this.callback = callback;
        this.permissionRequestCode = permissionRequestCode;
    }

    // ── 公開メソッド ──────────────────────────────────────────────────

    /**
     * ★ 権限を確認してからアクションを実行する
     * - 権限あり  → action をそのまま実行
     * - 権限なし  → ダイアログ表示後、許可されたら action を実行
     *
     * 使用例：
     *   cameraHelper.checkPermissionThenRun(() -> startDriverAuthentication());
     *   cameraHelper.checkPermissionThenRun(() -> openCamera());
     */
    public void checkPermissionThenRun(Runnable action) {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            // 権限あり → そのまま実行
            action.run();
        } else {
            // 権限なし → アクションを保持してダイアログ表示
            pendingAction = action;
            showPermissionRationaleDialog();
        }
    }

    /** カメラを開く（権限チェック込み） */
    public void openCamera() {
        CameraManager manager = (CameraManager)
                activity.getSystemService(Context.CAMERA_SERVICE);
        try {
            String frontCameraId = findFrontCameraId(manager);
            if (frontCameraId == null) {
                callback.onError("インカメラが見つかりません");
                return;
            }
            if (!checkAndRequestPermission()) return;
            manager.openCamera(frontCameraId, mStateCallback, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "openCamera失敗: " + e.getMessage(), e);
            callback.onError(e.getMessage());
        }
    }

    /** 写真を撮影して SharedPreferences に保存する */
    public void savePhoto(String prefGlobalKey, String prefPhotoKey) {
        try {
            if (mCaptureSession != null) {
                mCaptureSession.stopRepeating();
            }
            if (!textureView.isAvailable()) return;

            Bitmap bmp = textureView.getBitmap();
            if (bmp == null) return;

            bmp = Bitmap.createBitmap(bmp, 0, 0,
                    bmp.getWidth(), bmp.getHeight(),
                    textureView.getTransform(null), true);
            bmp = resize(bmp, 320, 320);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, out);
            String base64 = Base64.encodeToString(out.toByteArray(), Base64.DEFAULT);

            SharedPreferences pref =
                    activity.getSharedPreferences(prefGlobalKey, Activity.MODE_PRIVATE);
            pref.edit().putString(prefPhotoKey, base64).apply();

            callback.onPhotoSaved(base64);

        } catch (Exception e) {
            Log.e(TAG, "savePhoto失敗: " + e.getMessage(), e);
            callback.onError(e.getMessage());
        }
    }

    /** プレビューを再開する（認証失敗後のリトライ時に使う） */
    public void resumePreview() {
        if (mCaptureSession == null || mPreviewRequest == null) return;
        try {
            mCaptureSession.setRepeatingRequest(mPreviewRequest, null, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "resumePreview失敗: " + e.getMessage(), e);
        }
    }

    /** カメラを解放する */
    public void closeCamera() {
        if (mCaptureSession != null) {
            mCaptureSession.close();
            mCaptureSession = null;
        }
        if (mCameraDevice != null) {
            mCameraDevice.close();
            mCameraDevice = null;
        }
    }

    /**
     * ★ onRequestPermissionsResult から委譲して呼ぶ
     * - 許可 → pendingAction があれば実行、なければ openCamera()
     * - 拒否 → 拒否ダイアログを表示
     */
    public boolean handlePermissionResult(int requestCode, int[] grantResults) {
        if (requestCode != permissionRequestCode) return false;

        if (grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            // ★ 権限許可 → 保持していたアクションを実行
            if (pendingAction != null) {
                Runnable action = pendingAction;
                pendingAction = null;
                action.run();
            } else {
                openCamera();
            }
        } else {
            // 権限拒否
            pendingAction = null;
            showPermissionDeniedDialog();
        }
        return true;
    }

    // ── 内部ロジック ──────────────────────────────────────────────────

    private String findFrontCameraId(CameraManager manager)
            throws CameraAccessException {
        for (String id : manager.getCameraIdList()) {
            CameraCharacteristics ch = manager.getCameraCharacteristics(id);
            Integer facing = ch.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                return id;
            }
        }
        return null;
    }

    /** true = 権限あり、false = リクエスト中 */
    private boolean checkAndRequestPermission() {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        showPermissionRationaleDialog();
        return false;
    }

    private void showPermissionRationaleDialog() {
        new AlertDialog.Builder(activity)
                .setCancelable(false)
                .setTitle(activity.getString(R.string.ALERT_TITLE_INFO))
                .setMessage("カメラの使用を求めています。\n"
                        + "アルコールチェック時に写真撮影を行い、サーバーに送信されます。")
                .setPositiveButton(android.R.string.ok,
                        (d, w) -> ActivityCompat.requestPermissions(
                                activity,
                                new String[]{Manifest.permission.CAMERA},
                                permissionRequestCode))
                // ★ キャンセル時はアクションをクリアして拒否扱い
                .setNegativeButton(android.R.string.cancel, (d, w) -> {
                    pendingAction = null;
                    callback.onPermissionDenied();
                })
                .show();
    }

    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(activity)
                .setCancelable(false)
                .setTitle(activity.getString(R.string.ALERT_TITLE_ERROR))
                .setMessage(activity.getString(R.string.TEXT_PERMISSION_CAMERA_NG))
                .setPositiveButton(activity.getString(R.string.ALERT_BTN_OK),
                        (d, w) -> activity.finish())
                .setOnDismissListener(d -> activity.finish())
                .show();
        callback.onPermissionDenied();
    }

    private final CameraDevice.StateCallback mStateCallback =
            new CameraDevice.StateCallback() {
                @Override
                public void onOpened(@NonNull CameraDevice cam) {
                    mCameraDevice = cam;
                    createCameraPreviewSession();
                }
                @Override
                public void onDisconnected(@NonNull CameraDevice cam) {
                    cam.close(); mCameraDevice = null;
                }
                @Override
                public void onError(@NonNull CameraDevice cam, int error) {
                    cam.close(); mCameraDevice = null;
                    callback.onError("CameraDevice エラーコード: " + error);
                }
            };

    private void createCameraPreviewSession() {
        try {
            int h = Math.min(textureView.getWidth(), textureView.getHeight());
            int w = (int)(h * 0.75f);
            configureTransform(w, h);

            SurfaceTexture tex = textureView.getSurfaceTexture();
            if (tex == null) return;
            tex.setDefaultBufferSize(320, 240);
            Surface surface = new Surface(tex);

            mPreviewRequestBuilder =
                    mCameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            mPreviewRequestBuilder.addTarget(surface);

            mCameraDevice.createCaptureSession(Collections.singletonList(surface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(@NonNull CameraCaptureSession session) {
                            mCaptureSession = session;
                            try {
                                mPreviewRequest = mPreviewRequestBuilder.build();
                                mCaptureSession.setRepeatingRequest(
                                        mPreviewRequest, null, null);
                                callback.onCameraReady();
                            } catch (CameraAccessException e) {
                                Log.e(TAG, e.getMessage(), e);
                            }
                        }
                        @Override
                        public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                            callback.onError("CameraCaptureSession の設定に失敗しました");
                        }
                    }, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "createCameraPreviewSession失敗: " + e.getMessage(), e);
            callback.onError(e.getMessage());
        }
    }

    private void configureTransform(int previewWidth, int previewHeight) {
        int rotation = activity.getWindowManager().getDefaultDisplay().getRotation();
        Matrix matrix = new Matrix();
        RectF viewRect   = new RectF(0, 0, textureView.getWidth(), textureView.getHeight());
        RectF bufferRect = new RectF(0, 0, previewWidth, previewHeight);
        PointF center = new PointF(viewRect.centerX(), viewRect.centerY());

        bufferRect.offset(center.x - bufferRect.centerX(),
                center.y - bufferRect.centerY());
        matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);

        float scale = Math.min(
                (float) textureView.getWidth()  / previewWidth,
                (float) textureView.getHeight() / previewHeight);
        matrix.postScale(scale, scale, center.x, center.y);

        int rotateDeg = (rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270)
                ? 90 * (rotation - 2) : 90 * rotation;
        matrix.postRotate(rotateDeg, center.x, center.y);

        textureView.setTransform(matrix);
    }

    public static Bitmap resize(Bitmap image, int maxWidth, int maxHeight) {
        int w = image.getWidth(), h = image.getHeight();
        if (w <= maxWidth && h <= maxHeight) return image;
        float wr = (float) maxWidth  / w;
        float hr = (float) maxHeight / h;
        float r  = Math.min(wr, hr);
        return Bitmap.createScaledBitmap(image, (int)(w * r), (int)(h * r), true);
    }
}