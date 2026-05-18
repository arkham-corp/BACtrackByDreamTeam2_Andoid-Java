package co.jp.dreamteam.bactrackbydreamteam2;

import static java.lang.Float.parseFloat;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.SurfaceTexture;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FaceReconditionActivity extends Activity {
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    private static final String TAG = "FaceReconditionActivity";
    private TextView statusMessageTextView;
    private TextView driverCodeTextView;
    final int MY_PERMISSIONS_REQUEST_CAMERA = 1;
    Button driver_btnDecision;
    String company_code;
    EditText editTextDriver;
    private boolean isCameraTargeted = false; // カメラを起動すべき状態か
    private boolean isProcessingFace = false; // 現在顔認証処理中か（重複防止）
    private int captureCount = 0; // 試行回数をカウント
    private final int MAX_CAPTURE_RETRY = 10; // 最大試行回数
    private CameraHelper cameraHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_face_recondition);
        driver_btnDecision = this.findViewById(R.id.driver_btnDecision2);
        driver_btnDecision.setOnClickListener(btnDecisionClicked);
        //表示するテクスチャー
        TextureView mTextureView = findViewById(R.id.textureView);
        cameraHelper = new CameraHelper(
                this,
                mTextureView,
                new CameraHelper.CameraCallback() {
                    @Override
                    public void onCameraReady() {
                        // プレビュー開始の通知（特に追加処理なし）
                    }
                    @Override
                    public void onPhotoSaved(String base64Image) {
                        // 写真保存完了 → 顔認証を開始
                        startFaceAuthentication();
                    }
                    @Override
                    public void onPermissionDenied() {
                        finish();
                    }
                    @Override
                    public void onError(String message) {
                        Log.e(TAG, "カメラエラー: " + message);
                    }
                },
                MY_PERMISSIONS_REQUEST_CAMERA
        );
        mTextureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                //openCamera();
            }

            @Override
            public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {

            }

            @Override
            public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                return true;
            }

            @Override
            /*
            public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {
            }
            */
            public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {
                // 条件：カメラ起動中 且つ API通信中でない場合のみ実行
                if (isCameraTargeted && !isProcessingFace) {
                    isProcessingFace = true;

                    // 撮影と認証を少し遅らせる（毎フレームだと早すぎるため。200ms〜500ms推奨）
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (isCameraTargeted) { // 待機中に画面が閉じられていないか再確認
                            //SavePhoto();
                            //startFaceAuthentication();
                            cameraHelper.savePhoto(
                                    getString(R.string.PREF_GLOBAL),
                                    getString(R.string.PREF_KEY_PHOTO)
                            );
                        }
                    }, 1000);
                }
            }
        });

        this.editTextDriver = this.findViewById(R.id.driver_editTextDriver2);
        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
        company_code = pref.getString(getString(R.string.PREF_KEY_COMPANY), "");
        editTextDriver.setText(pref.getString(getString(R.string.PREF_KEY_DRIVER), ""));

        cameraHelper = new CameraHelper(
                this,
                mTextureView,
                new CameraHelper.CameraCallback() {
                    @Override
                    public void onCameraReady() {
                        // プレビュー開始後に必要な処理があればここに
                    }
                    @Override
                    public void onPhotoSaved(String base64Image) {
                        // 写真保存後 → 顔認証を開始
                        startFaceAuthentication();
                    }
                    @Override
                    public void onPermissionDenied() { finish(); }
                    @Override
                    public void onError(String message) {
                        Log.e(TAG, message);
                    }
                },
                MY_PERMISSIONS_REQUEST_CAMERA
        );

    }

    View.OnClickListener btnDecisionClicked = v -> {
        if(editTextDriver.getText().toString().isEmpty())
        {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(FaceReconditionActivity.this);
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage(getString(R.string.TEXT_ERROR_DRIVER_CODE));
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> driver_btnDecision.setEnabled(true));
            alertDialog.show();
        } else {

            driver_btnDecision.setEnabled(false);

            editor = pref.edit();
            editor.putString(getString(R.string.PREF_KEY_DRIVER), editTextDriver.getText().toString());
            editor.commit();

            String status = pref.getString(getString(R.string.PREF_KEY_STATUS), "0");
            if (status.equals("1")) {
                //SavePhoto();
                startDriverAuthentication();
            } else {
                Intent intent = new Intent(getApplication(), CarNoActivity.class);
                startActivity(intent);
            }
            driver_btnDecision.setEnabled(true);
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        driver_btnDecision.setEnabled(true);
        startMain();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {

       cameraHelper.handlePermissionResult(requestCode, grantResults);

    }
    /*
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == MY_PERMISSIONS_REQUEST_CAMERA) {
            if (grantResults.length != 0) {
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // ユーザーが許可したとき
                    // 許可が必要な機能を改めて実行する
                    openCamera();
                } else {
                    // ユーザーが許可しなかったとき
                    // 許可されなかったため機能が実行できないことを表示する
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

                    // ダイアログの設定
                    alertDialog.setCancelable(false);
                    alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
                    alertDialog.setMessage(getString(R.string.TEXT_PERMISSION_CAMERA_NG));

                    // OK(肯定的な)ボタンの設定
                    alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                        // OKボタン押下時の処理
                        finish();
                    });

                    alertDialog.setOnDismissListener(dialogInterface -> {
                        // OKボタン押下時の処理
                        finish();
                    });

                    alertDialog.show();
                }
            }
        }
    }

    private void openCamera() {
        //CameraManagerの取得
        Context context = getApplicationContext();
        CameraManager mCameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        // インカメラのIDを取得
        String mCameraId = null;
        try {
            //利用可能なカメラIDのリストを取得
            String[] cameraIdList;

            cameraIdList = mCameraManager.getCameraIdList();

            //用途に合ったカメラIDを設定
            for (String cameraId : cameraIdList) {
                //カメラの向き(インカメラ/アウトカメラ)は以下のロジックで判別可能です。(インカメラを使用します)
                CameraCharacteristics characteristics;
                characteristics = mCameraManager.getCameraCharacteristics(cameraId);
                Integer i = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (i != null && i == CameraCharacteristics.LENS_FACING_FRONT) {
                    // インカメラ（前面カメラ）
                    mCameraId = cameraId;
                }

            }

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                // permissionが許可されていません
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
                    // 権限チェックした結果、持っていない場合はダイアログを出す
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

                    alertDialog.setCancelable(false);
                    alertDialog.setTitle(getString(R.string.ALERT_TITLE_INFO));
                    alertDialog.setMessage("アルコールマネージャー業務用アプリ 写真撮影版がカメラの使用を求めています。\n" +
                            "アルコールチェック時に写真撮影を行い、撮影した画像は、サーバーに送信され、運行管理者が確認するために使用されます。");

                    alertDialog.setPositiveButton(android.R.string.ok, (dialog, which) -> ActivityCompat.requestPermissions(FaceReconditionActivity.this,
                            new String[]{Manifest.permission.CAMERA},
                            MY_PERMISSIONS_REQUEST_CAMERA));
                    alertDialog.setOnDismissListener(dialog -> ActivityCompat.requestPermissions(FaceReconditionActivity.this,
                            new String[]{Manifest.permission.CAMERA},
                            MY_PERMISSIONS_REQUEST_CAMERA));
                    alertDialog.create();
                    alertDialog.show();
                } else {
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

                    alertDialog.setCancelable(false);
                    alertDialog.setTitle(getString(R.string.ALERT_TITLE_INFO));
                    alertDialog.setMessage("アルコールマネージャー業務用アプリ 写真撮影版がカメラの使用を求めています。\n" +
                            "アルコールチェック時に写真撮影を行い、撮影した画像は、サーバーに送信され、運行管理者が確認するために使用されます。");

                    alertDialog.setPositiveButton(android.R.string.ok, (dialog, which) -> ActivityCompat.requestPermissions(FaceReconditionActivity.this,
                            new String[]{Manifest.permission.CAMERA},
                            MY_PERMISSIONS_REQUEST_CAMERA));
                    alertDialog.setOnDismissListener(dialog -> ActivityCompat.requestPermissions(FaceReconditionActivity.this,
                            new String[]{Manifest.permission.CAMERA},
                            MY_PERMISSIONS_REQUEST_CAMERA));
                    alertDialog.create();
                    alertDialog.show();
                }

                return;
            }
            assert mCameraId != null;
            mCameraManager.openCamera(mCameraId, mStateCallback, null);

        } catch (CameraAccessException e) {
            Log.e(TAG, "openCameraでエラーが発生しました: " + e.getMessage(), e);
        }
    }

    private final CameraDevice.StateCallback mStateCallback = new CameraDevice.StateCallback() {
        @Override
        public void onOpened(@NonNull CameraDevice cameraDevice) {
            //            createCameraPreviewSession();
        }

        @Override
        public void onDisconnected(CameraDevice cameraDevice) {
            cameraDevice.close();
        }

        @Override
        public void onError(CameraDevice cameraDevice, int error) {
            cameraDevice.close();
        }

    };

    void configureTransformKeepAspect(TextureView textureView, int previewWidth, int previewHeight) {
        int rotation = FaceReconditionActivity.this.getWindowManager().getDefaultDisplay().getRotation();
        Matrix matrix = new Matrix();
        RectF viewRect = new RectF(0, 0, textureView.getWidth(), textureView.getHeight());
        RectF bufferRect = new RectF(0, 0, previewWidth, previewHeight);
        PointF center = new PointF(viewRect.centerX(), viewRect.centerY());

        if (Surface.ROTATION_90 == rotation || Surface.ROTATION_270 == rotation) {
            bufferRect.offset(center.x - bufferRect.centerX(), center.y - bufferRect.centerY());
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);

            float scale = Math.min(
                    (float) textureView.getWidth() / previewWidth,
                    (float) textureView.getHeight() / previewHeight);
            matrix.postScale(scale, scale, center.x, center.y);

            matrix.postRotate(90 * (rotation - 2), center.x, center.y);
        } else {
            bufferRect.offset(center.x - bufferRect.centerX(), center.y - bufferRect.centerY());
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);

            float scale = Math.min(
                    (float) textureView.getWidth() / previewWidth,
                    (float) textureView.getHeight() / previewHeight);
            matrix.postScale(scale, scale, center.x, center.y);

            matrix.postRotate(90 * rotation, center.x, center.y);
        }

        textureView.setTransform(matrix);
    }

    private void createCameraPreviewSession() {
        try {
            // アスペクト比調整
            int height = Math.min(mTextureView.getWidth(), mTextureView.getHeight());
            int width = (int) (height * 0.75);
            configureTransformKeepAspect(mTextureView, width, height);

            SurfaceTexture texture = mTextureView.getSurfaceTexture();

            //バッファのサイズをプレビューサイズに設定(画面サイズ等適当な値を入れる)
            assert texture != null;
            texture.setDefaultBufferSize(320, 240);

            Surface surface = new Surface(texture);

            // CaptureRequestを生成
            mPreviewRequestBuilder = mCameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            mPreviewRequestBuilder.addTarget(surface);

            // CameraCaptureSessionを生成
            mCameraDevice.createCaptureSession(Collections.singletonList(surface),
                new CameraCaptureSession.StateCallback() {

                    @Override
                    public void onConfigured(@NonNull CameraCaptureSession cameraCaptureSession) {
                        //Session設定完了(準備完了)時、プレビュー表示を開始
                        mCaptureSession = cameraCaptureSession;
                        try {
                            // カメラプレビューを開始(TextureViewにカメラの画像が表示され続ける)
                            mPreviewRequest = mPreviewRequestBuilder.build();
                            mCaptureSession.setRepeatingRequest(mPreviewRequest, null, null);
                        } catch (Exception e) {
                            Log.e(TAG, "onConfiguredでエラーが発生しました: " + e.getMessage(), e);
                        }
                    }

                    @Override
                    public void onConfigureFailed(@NonNull CameraCaptureSession cameraCaptureSession) {
                        //Session設定失敗時
                        Log.e(TAG, "error");
                    }
                }, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "createCameraPreviewSessionでエラーが発生しました: " + e.getMessage(), e);
        }
    }
*/
    private void startMain() {

        Log.d(TAG, "startMain");

        // 設定情報表示
        this.driverCodeTextView = this.findViewById(R.id.meas_textViewDriver);
        driverCodeTextView.setText("");

        // 測定
        this.statusMessageTextView = this.findViewById(R.id.message_text_view_id);
        this.statusMessageTextView.setText(getString(R.string.TEXT_DRIVER_INPUT_MESSAGE));

    }

/*    private void SavePhoto() {
        try {
            //カメラプレビューを中断させる
            mCaptureSession.stopRepeating();
            if (mTextureView.isAvailable()) {
                //TextureViewに表示されている画像をBitmapで取得
                Bitmap bmp = mTextureView.getBitmap();
                if (bmp != null) {
                    bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), mTextureView.getTransform(null), true);
                    bmp = resize(bmp);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    bmp.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                    String bitmapStr = Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT);

                    SharedPreferences pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putString(getString(R.string.PREF_KEY_PHOTO), bitmapStr);
                    editor.apply();
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "SavePhotoでエラーが発生しました: " + e.getMessage(), e);
        }


    }
*/
/*    private Bitmap resize(Bitmap image) {
        final int MAX_WIDTH = 320;
        final int MAX_HEIGHT = 320;

        int width = image.getWidth();
        int height = image.getHeight();

        // 元のサイズが制限を超えている場合のみリサイズ
        if (width > MAX_WIDTH || height > MAX_HEIGHT) {
            float widthRate = (float) MAX_WIDTH / (float) width;
            float heightRate = (float) MAX_HEIGHT / (float) height;

            int finalWidth;
            int finalHeight;

            // アスペクト比を維持して計算
            if (widthRate > heightRate) {
                finalWidth = (int) ((float) width * heightRate);
                finalHeight = (int) ((float) height * heightRate);
            } else {
                finalWidth = (int) ((float) width * widthRate);
                finalHeight = (int) ((float) height * widthRate);
            }
            return Bitmap.createScaledBitmap(image, finalWidth, finalHeight, true);
        }
        return image;
    }

 */
    private void errorHttp() {
        runOnUiThread(() -> {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(FaceReconditionActivity.this);
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage("インターネット接続時にエラーが発生しました。\nこのまま続けて測定は可能です");
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_STATUS), "2");
                editor.commit();
                driver_btnDecision.setEnabled(true);
            });
            alertDialog.show();
        });
    }
    /**
     * 認証エラー
     */
    private void errorFaceRecondition() {
        runOnUiThread(() -> {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(FaceReconditionActivity.this);

            // ダイアログの設定
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage(getString(R.string.TEXT_ERR_FACE_RECONDITION));

            // OK(肯定的な)ボタンの設定
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_YES), (dialog, which) -> {
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_STATUS), "1");
                editor.commit();
                Intent intent = FaceReconditionActivity.this.getIntent();
                FaceReconditionActivity.this.finish(); // 現在のActivityを終了
                FaceReconditionActivity.this.startActivity(intent); // Activityを再開
            });
            alertDialog.setNegativeButton(getString(R.string.ALERT_BTN_NO), (dialog, which) ->
                    FaceReconditionActivity.this.finish());

            alertDialog.show();
        });
    }

    private void startFaceAuthentication() {

        FaceAuthApiHelper apiHelper = new FaceAuthApiHelper();

        String companyCode = pref.getString(getString(R.string.PREF_KEY_COMPANY), "");
        String employeeId = pref.getString(getString(R.string.PREF_KEY_DRIVER), "");
        String base64Image = pref.getString(getString(R.string.PREF_KEY_PHOTO), "");
        String api_url = pref.getString(getString(R.string.PREF_KEY_API_URL), "");
        String threshold = pref.getString(getString(R.string.PREF_KEY_RECOGNITION_SIMILARITY), "95.0");

        if (companyCode.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_COMPANY_NOT_FOUND)));
            return ;
        }
        if (employeeId.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_DRIVER_NOT_FOUND)));
            return ;
        }
        if (base64Image.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERROR_NO_AUTH_PHOTO)));
            return ;
        }
        if (api_url.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_CONNECTION_FILED)));
            return ;
        }

        //Toast.makeText(FaceReconditionActivity.this,getString(R.string.TEXT_START_AUTH), Toast.LENGTH_SHORT).show();
        String message = getString(R.string.TEXT_AUTHENTICATION) + "...";
        runOnUiThread(() -> statusMessageTextView.setText(message));

        // ローディングダイアログ等を表示する場合はここで開始
        apiHelper.executeFaceRecognition(this, api_url,base64Image, companyCode, employeeId, parseFloat(threshold), new FaceAuthApiHelper.FaceAuthCallback() {
            @Override
            public void onSuccess(boolean isMatch) {
                if (isMatch) {
                    // 認証OKの処理
                    isCameraTargeted = false; // 撮影ループ終了
                    isProcessingFace = false;
                    runOnUiThread(() -> {
                        statusMessageTextView.setText(getString(R.string.TEXT_AUTH_SUCCESS));
                        // 次の画面へ遷移
                        Intent intent = new Intent(getApplication(), CarNoActivity.class);
                        startActivity(intent);
                    });
                } else {
                    runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_AUTH_NG)));
                    // 認証NGの処理
 //                   Toast.makeText(FaceReconditionActivity.this, "顔が一致しませんでした（NG）", Toast.LENGTH_SHORT).show();
                    //isProcessingFace = false;
                    //errorFaceRecondition();
                    // 少し待ってからフラグを下ろして再試行
                    //new Handler(Looper.getMainLooper()).postDelayed(() -> isProcessingFace = false, 1000);
                    handleFailure(getString(R.string.TEXT_AUTH_NG)); // 判定失敗時もカウント
                }
            }

            @Override
            public void onErrorUserNotFound() {
                runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_FACE_NOT_FOUND)));
//                Toast.makeText(FaceReconditionActivity.this, "顔データが登録されていません", Toast.LENGTH_LONG).show();
                isProcessingFace = false;
                errorFaceRecondition();

            }

            @Override
            public void onErrorNoFace() {
                runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_FACE_NO)));
//                Toast.makeText(FaceReconditionActivity.this, "画像から顔を検出できませんでした。もう一度撮影してください。", Toast.LENGTH_LONG).show();
                isProcessingFace = false;
                handleFailure(getString(R.string.TEXT_AUTH_NG)); // 判定失敗時もカウント
                //errorFaceRecondition();
            }

            @Override
            public void onSystemError(String message) {
                String errorMessage = getString(R.string.TEXT_ERROR_SYSTEM_ERROR) + message;
                runOnUiThread(() -> statusMessageTextView.setText(errorMessage));
                Log.e(TAG, errorMessage);
 //               Toast.makeText(FaceReconditionActivity.this, "システムエラー: " + message, Toast.LENGTH_LONG).show();
                isCameraTargeted = false;
                isProcessingFace = false;
                errorHttp();
            }
        });

    }
    // 失敗時の共通処理メソッド
    @SuppressLint("SetTextI18n")
    private void handleFailure(String message) {
        captureCount++;
        isProcessingFace = false;

        if (captureCount >= MAX_CAPTURE_RETRY) {
            isCameraTargeted = false;
            runOnUiThread(() -> {
                statusMessageTextView.setText(getString(R.string.TEXT_ERROR_OVER_MAX_REQUEST));
                errorFaceRecondition();
            });
        } else {
            runOnUiThread(() -> statusMessageTextView.setText(message + " (" + captureCount + "/" + MAX_CAPTURE_RETRY + ")"));
            if (isCameraTargeted) {
                cameraHelper.resumePreview(); // ← CameraHelperに委譲、try/catchも不要
            }
        }
    }

    /*
    private void handleFailure(String message) {
        captureCount++;
        isProcessingFace = false; // 通信フラグを下ろす

        if (captureCount >= MAX_CAPTURE_RETRY) {
            // 上限回に達した：ループを止めてダイアログ表示
            isCameraTargeted = false;
            runOnUiThread(() -> {
                statusMessageTextView.setText(getString(R.string.TEXT_ERROR_OVER_MAX_REQUEST));
                errorFaceRecondition(); // 既存のエラーダイアログを呼ぶ
            });
        } else {
            // まだ10回未満：次の撮影を予約
            runOnUiThread(() -> statusMessageTextView.setText(message + " (" + captureCount + "/" + MAX_CAPTURE_RETRY + ")"));
            if (isCameraTargeted) {
                try {
                    mCaptureSession.setRepeatingRequest(mPreviewRequest, null, null);
                } catch (CameraAccessException e) {
                    e.printStackTrace();
                }
            }
        }
    }

     */
    public static class FaceAuthApiHelper {
        private final okhttp3.MediaType JSON_MEDIA_TYPE = okhttp3.MediaType.get("application/json; charset=utf-8");
        private final OkHttpClient client;

        // 認証結果を返すためのコールバックインターフェース
        public interface FaceAuthCallback {
            void onSuccess(boolean isMatch); // true: OK, false: NG
            void onErrorUserNotFound();      // ユーザー未登録・FaceIdなし
            void onErrorNoFace();            // 画像に顔がない
            void onSystemError(String message); // その他のエラーや通信エラー
        }

        public FaceAuthApiHelper() {
            this.client = new OkHttpClient();
        }

        /**
         * 顔認証APIを実行する
         *
         * @param base64Image Base64エンコードされた画像文字列
         * @param companyCode 会社キー
         * @param employeeId 運転手コード
         * @param threshold  判定の閾値 (デフォルト95.0)
         * @param callback   結果を受け取るコールバック
         */
        public void executeFaceRecognition(Context context, String api_url, String base64Image, String companyCode, String employeeId, float threshold, FaceAuthCallback callback) {

            Handler mainHandler = new Handler(Looper.getMainLooper());

            try {

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("image", base64Image);
                jsonBody.put("companyCode", companyCode);
                jsonBody.put("employeeId", employeeId);
                jsonBody.put("similarityThreshold", threshold);

                RequestBody body = RequestBody.create(jsonBody.toString(), JSON_MEDIA_TYPE);

                Request request = new Request.Builder()
                        .url(api_url)
                        .post(body)
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NonNull Call call, @NonNull IOException e) {
                        mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_COMMUNICATION) + e.getMessage()));
                    }

                    @Override
                    public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {

                        String responseString = response.body().string();
                        Log.d("FaceAuthAPI", "Response: " + responseString);

                        try {
                            JSONObject resJson = new JSONObject(responseString);

                            if (resJson.has("error")) {
                                String errorMsg = resJson.getString("error");

                                if (errorMsg.contains("Target user not found")) {
                                    // 認証元画像が登録されていない場合
                                    mainHandler.post(callback::onErrorUserNotFound);
                                } else if (errorMsg.contains("There are no faces")) {
                                    // 画像に顔がない場合
                                    mainHandler.post(callback::onErrorNoFace);
                                } else {
                                    // その他のエラー
                                    mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_AUTH_API) + errorMsg));
                                }
                            }
                            else if (resJson.has("result")) {
                                String result = resJson.getString("result");
                                if ("OK".equals(result)) {
                                    // 認証OK
                                    mainHandler.post(() -> callback.onSuccess(true));
                                } else if ("NG".equals(result)) {
                                    // 認証NG
                                    mainHandler.post(() -> callback.onSuccess(false));
                                } else {
                                    mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_UNKNOWN) + result));
                                }
                            } else {
                                mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_RESPONSE_FORMAT)));
                            }

                        } catch (JSONException e) {
                            mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_JSON) + e.getMessage()));
                        }
                    }
                });

            } catch (JSONException e) {
                mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_REQUEST)  + e.getMessage()));
            }
        }
    }

    /**
     * 運転手コードの確認エラー
     */
    private void errorDriverCheck() {
        runOnUiThread(() -> {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(FaceReconditionActivity.this);

            // ダイアログの設定
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage(getString(R.string.TEXT_ERR_DRIVER_NOT_FOUND));

            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> driver_btnDecision.setEnabled(true));

            alertDialog.show();
        });
    }
    private void startDriverAuthentication() {

        DriverAuthApiHelper apiHelper = new DriverAuthApiHelper();

        runOnUiThread(() -> statusMessageTextView.setText(""));

        String companyCode = pref.getString(getString(R.string.PREF_KEY_COMPANY), "");
        String driverCode = pref.getString(getString(R.string.PREF_KEY_DRIVER), "");
        String strHttpUrl = pref.getString(getString(R.string.PREF_KEY_HTTP_URL), "");

        String api_url = strHttpUrl + getString(R.string.HTTP_GET_DRIVER);

        if (companyCode.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_COMPANY_NOT_FOUND)));
            return ;
        }
        if (driverCode.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_DRIVER_NOT_FOUND)));
            return ;
        }
        if (api_url.isEmpty()) {
            runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_ERR_CONNECTION_FILED)));
            return ;
        }

        //Toast.makeText(FaceReconditionActivity.this,getString(R.string.TEXT_START_COMPANY_AUTH), Toast.LENGTH_SHORT).show();
        String message = getString(R.string.TEXT_AUTHENTICATION) + "...";
        runOnUiThread(() -> statusMessageTextView.setText(message));
        runOnUiThread(() -> driverCodeTextView.setText(""));
        apiHelper.executeDriverCheck(this, api_url, companyCode, driverCode, new DriverAuthApiHelper.DriverAuthCallback() {
            @Override
            public void onSuccess(int face_ng,String driver_name) {
                if (face_ng != 9) {
                    runOnUiThread(() -> {
                        statusMessageTextView.setText(getString(R.string.TEXT_DRIVER_CHECK_SUCCESS));
                        driverCodeTextView.setText(driver_name);
                    });
                    if(face_ng == 1) {
                        runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_FACE_ANNOUNCE)));
                        isCameraTargeted = true;
                        isProcessingFace = false;
                        captureCount = 0; // カウントをリセット
                        runOnUiThread(() -> cameraHelper.openCamera()); // ← CameraHelperに委譲
                        //runOnUiThread(FaceReconditionActivity.this::openCamera);
                        //startFaceAuthentication();
                    } else {
                        String message = "(顔認証なし) " + driver_name;
                        runOnUiThread(() -> driverCodeTextView.setText(message));
                        Intent intent = new Intent(getApplication(), CarNoActivity.class);
                        startActivity(intent);
                        Toast.makeText(FaceReconditionActivity.this,message, Toast.LENGTH_SHORT).show();

                    }

                } else {
                    runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_DRIVER_CHECK_NG)));
                    errorDriverCheck();
                }
            }
            @Override
            public void onErrorUserNotFound() {
                runOnUiThread(() -> statusMessageTextView.setText(getString(R.string.TEXT_DRIVER_CHECK_NG)));
                errorDriverCheck();
            }

            @Override
            public void onSystemError(String message) {
                String errorMessage = getString(R.string.TEXT_ERROR_SYSTEM_ERROR) + message;
                runOnUiThread(() -> statusMessageTextView.setText(errorMessage));
                Log.e(TAG, errorMessage);
                errorHttp();
            }
        });

    }

    public static class DriverAuthApiHelper {
        private final okhttp3.MediaType JSON_MEDIA_TYPE = okhttp3.MediaType.get("application/json; charset=utf-8");
        private final OkHttpClient client;

        // 認証結果を返すためのコールバックインターフェース
        public interface DriverAuthCallback {
            void onSuccess(int face_ng,String driver_name);
            void onErrorUserNotFound();
            void onSystemError(String message); // その他のエラーや通信エラー
        }

        public DriverAuthApiHelper() {
            this.client = new OkHttpClient();
        }

        /**
         * 運転手の確認を実行する
         *
         * @param companyCode 会社キー
         * @param driverCode 運転手コード
         */
        public void executeDriverCheck(Context context, String api_url, String companyCode, String driverCode, DriverAuthCallback callback) {

            Handler mainHandler = new Handler(Looper.getMainLooper());

            try {

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("companyCode", companyCode);
                jsonBody.put("DriverCode", driverCode);

                RequestBody body = RequestBody.create(jsonBody.toString(), JSON_MEDIA_TYPE);

                Request request = new Request.Builder()
                        .url(api_url)
                        .post(body)
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NonNull Call call, @NonNull IOException e) {
                        mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_COMMUNICATION) + e.getMessage()));
                    }

                    @Override
                    public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                        if (!response.isSuccessful()) {
                            mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_SYSTEM_ERROR) + response.code()));

                        } else {
                            String responseString = response.body().string();
                            Log.d("DriverAuthAPI", "Response: " + responseString);

                            try {
                                JSONObject resJson = new JSONObject(responseString);
                                if (resJson.getString("status").equals("true")) {

                                    String data_list = resJson.getString("data");
                                    String[] values = data_list.split(",");

                                    String face_ng = "9";//運転手ごとに顔認証を行うかの設定 0:顔認証しない 1:顔認証する
                                    String driver_name = "";
                                    if (values.length == 3) {
                                        face_ng = values[0].trim();
                                        driver_name = values[2].trim();
                                    }

                                    String finalFace_ng = face_ng;
                                    String finalDriverName = driver_name;
                                    mainHandler.post(() -> callback.onSuccess(Integer.parseInt(finalFace_ng), finalDriverName));

                                } else {
                                    mainHandler.post(callback::onErrorUserNotFound);
                                }

                            } catch (JSONException e) {
                                mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_JSON) + e.getMessage()));
                            }
                        }
                    }
                });

            } catch (JSONException e) {
                mainHandler.post(() -> callback.onSystemError(context.getString(R.string.TEXT_ERROR_REQUEST)  + e.getMessage()));
            }
        }
    }

}
