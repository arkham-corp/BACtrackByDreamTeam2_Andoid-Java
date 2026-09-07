package co.jp.dreamteam.bactrackbydreamteam2;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.SurfaceTexture;
import android.os.Bundle;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import BreathalyzerSDK.API.BACtrackAPI;
import BreathalyzerSDK.API.BACtrackAPICallbacks;
import BreathalyzerSDK.Constants.BACTrackDeviceType;
import BreathalyzerSDK.Constants.BACtrackUnit;
import BreathalyzerSDK.Constants.Errors;
import BreathalyzerSDK.Exceptions.BluetoothLENotSupportedException;
import BreathalyzerSDK.Exceptions.BluetoothNotEnabledException;
import BreathalyzerSDK.Exceptions.LocationServicesNotEnabledException;

public class InspectionActivity extends Activity {
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    private static final String TAG = "InspectionActivity";
    private TextView statusMessageTextView;
    private TextView batteryMessageTextView1;
    private TextView batteryMessageTextView2;
    private ProgressBar progressBar;
    private int progress_max;
    private BACtrackAPI mAPI;
    boolean blnFind = false;
    final int MY_PERMISSIONS_REQUEST_CAMERA = 1;
    final String apiKey = "e10582efcaf64f7d90d947c2899b43";
    BluetoothAdapter mBtAdapter;
    private CameraHelper cameraHelper;
    private int mBlowProgress = 0;
    private boolean mSavePhoto = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inspection);

        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
        editor = pref.edit();
        editor.putString(getString(R.string.PREF_KEY_FIRST_CONNECTION), "");
        editor.commit();

        //フラッシュ用
        View mFlashView = findViewById(R.id.flashView);
        //表示するテクスチャー
        TextureView mTextureView = findViewById(R.id.textureView);

        cameraHelper = new CameraHelper(
                this,
                mFlashView,
                mTextureView,
                new CameraHelper.CameraCallback() {
                    @Override
                    public void onCameraReady() {
                        finishBluetoothCheck();
                    }
                    @Override
                    public void onPhotoSaved(String base64Image) {
                        // 写真保存後 → 顔認証を開始
                    }
                    @Override
                    public void onPermissionDenied() { finish(); }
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
                // 先ほどのカメラを開く部分をメソッド化した
                cameraHelper.openCamera();
            }

            @Override
            public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {

            }

            @Override
            public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {

            }
        });

        // BluetoothAdapterのインスタンス取得
        mBtAdapter = BluetoothAdapter.getDefaultAdapter();

    }
    private void finishBluetoothCheck() {
        // Bluetooth判定
        if (mBtAdapter == null) {

            AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

            // ダイアログの設定
            alertDialog.setCancelable(false);
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage(getString(R.string.TEXT_BLUETOOTH_DISENABLE));

            // OK(肯定的な)ボタンの設定
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                // OKボタン押下時の処理
                finish();
            });

            alertDialog.show();
            return;
        } else {
            if (!mBtAdapter.isEnabled()) {
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

                // ダイアログの設定
                alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
                alertDialog.setMessage(getString(R.string.TEXT_BLUETOOTH_SETTING));

                // OK(肯定的な)ボタンの設定
                alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                    // OKボタン押下時の処理
                    finish();
                });

                alertDialog.show();
                return;
            }
        }

        // 処理開始
        startMain();
    }
    private void startMain() {

        Log.d(TAG, "startMain");

        // 設定情報表示
        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);

        TextView meas_textViewDriver = this.findViewById(R.id.meas_textViewDriver);
        TextView meas_textViewCarNo = this.findViewById(R.id.meas_textViewCarNo);
        TextView meas_textViewAddress = this.findViewById(R.id.meas_textViewAddress);

        meas_textViewDriver.setText(pref.getString(getString(R.string.PREF_KEY_DRIVER), ""));
        meas_textViewCarNo.setText(pref.getString(getString(R.string.PREF_KEY_CAR_NO), ""));
        meas_textViewAddress.setText(pref.getString(getString(R.string.PREF_KEY_ADDRESS), ""));

        // 測定
        this.statusMessageTextView = this.findViewById(R.id.meas_status_message_text_view_id);
        this.batteryMessageTextView1 = this.findViewById(R.id.message_text_view_id);
        this.batteryMessageTextView2 = this.findViewById(R.id.meas_battery_message_text_view_id2);
        this.progressBar = this.findViewById(R.id.meas_progressBar);

        progress_max = -1;
        this.progressBar.setProgress(0);

        // bactrackAPI
        String firstConnection = pref.getString(getString(R.string.PREF_KEY_FIRST_CONNECTION), "");

        try {
            mAPI = new BACtrackAPI(this, mCallbacks, apiKey);
            this.setStatus(R.string.TEXT_CONNECTING);
            if (firstConnection.isEmpty()) {
                Thread.sleep(3000);
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_FIRST_CONNECTION), "1");
                editor.commit();
            }
            mAPI.connectToNearestBreathalyzer();
        } catch (BluetoothLENotSupportedException e) {
            this.setStatus(R.string.TEXT_ERR_BLE_NOT_SUPPORTED);
        } catch (BluetoothNotEnabledException e) {
            this.setStatus(R.string.TEXT_ERR_BT_NOT_ENABLED);
        } catch (LocationServicesNotEnabledException e) {
            this.setStatus(R.string.TEXT_ERR_LOCATION_NOT_ENABLED);
        } catch (InterruptedException e) {
            Log.e(TAG, "InterruptedException ", e);
            Thread.currentThread().interrupt(); // 割り込みフラグを復元
        }

    }

    /**
     * bactrack切断
     */
    private void disConnect() {
        if (mAPI != null) {
            mAPI.disconnect();
        }
    }

    /**
     * bactrackAPIのステータス更新用
     *
     * @param resourceId ID
     */
    private void setStatus(int resourceId) {
        this.setStatus(this.getResources().getString(resourceId));
    }

    /**
     * bactrackAPIのステータス更新用(メインメッセージ)
     */
    private void setStatus(final String message) {
        runOnUiThread(() -> statusMessageTextView.setText(message));
    }

    /**
     * bactrackAPIのステータス更新用(メインメッセージ)
     */
    private void setBatteryMessage1(final String message) {
        runOnUiThread(() -> batteryMessageTextView1.setText(message));
    }

    private void setBatteryMessage2(final String message) {
        runOnUiThread(() -> batteryMessageTextView2.setText(message));
    }

    private void setBatteryMessageWhiteColor2() {
        runOnUiThread(() -> batteryMessageTextView2.setTextColor(Color.WHITE));
    }

    private void setBatteryMessageOrangeColor2() {
        runOnUiThread(() -> batteryMessageTextView2.setTextColor(Color.rgb(255, 165, 0)));
    }

    private void setBatteryMessageRedColor2() {
        runOnUiThread(() -> batteryMessageTextView2.setTextColor(Color.RED));
    }

    /**
     * エラー
     */
    private void showErrorAlert(final String message) {
        runOnUiThread(() -> new AlertDialog.Builder(InspectionActivity.this)
                .setTitle(getString(R.string.ALERT_TITLE_ERROR))
                .setMessage(message)
                .setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> InspectionActivity.this.finish())
                .setCancelable(false)
                .show());
    }

    /**
     * bactrackAPIのプログレス更新用
     */
    private void setProgressValue(final int progressValue) {
        runOnUiThread(() -> progressBar.setProgress(progressValue));
    }

    /**
     * bactrackAPIの次画面移動用
     */
    private void moveResult(final float resultValue) {
        runOnUiThread(() -> {

            // シリアル取得
            mAPI.getSerialNumber();

            // 使用回数取得
            mAPI.getUseCount();

            // 切断
            disConnect();

            Date dateObj = new Date();
            SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.JAPAN);
            String inspectionTime = format.format(dateObj);

            BigDecimal bi = new BigDecimal(String.valueOf(resultValue));

            double value = bi.setScale(3, RoundingMode.HALF_UP).doubleValue();

            // 値保存
            editor = pref.edit();
            editor.putString(getString(R.string.PREF_KEY_INSPECTION_TIME), inspectionTime);
            editor.putString(getString(R.string.PREF_KEY_MEASUREMENT), String.valueOf(value));
            editor.commit();

            // 移動
            Intent intent = new Intent(this, ResultActivity.class);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK  |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
        });
    }

    /**
     * bactrackAPICallbacks
     */
    private final BACtrackAPICallbacks mCallbacks = new BACtrackAPICallbacks() {
        @Override
        public void BACtrackAPIKeyDeclined(String errorMessage) {
            Log.d(TAG, "bactrackAPIKeyDeclined");
        }

        @Override
        public void BACtrackAPIKeyAuthorized() {
            Log.d(TAG, "bactrackAPIKeyAuthorized");
        }

        @Override
        public void BACtrackConnected(BACTrackDeviceType bacTrackDeviceType) {
            Log.d(TAG, "BACtrackConnected");
            String firstConnection = pref.getString(getString(R.string.PREF_KEY_FIRST_CONNECTION), "");

            if (firstConnection.equals("1")) {
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_FIRST_CONNECTION), "2");
                editor.commit();

                setStatus(R.string.TEXT_CONNECTED);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Log.e(TAG, "スリープ中に割り込みが発生しました", e);
                    Thread.currentThread().interrupt(); // 割り込みフラグを復元
                }

                runOnUiThread(() -> {
                    // シリアル取得
                    mAPI.getSerialNumber();
                    mAPI.getBreathalyzerBatteryVoltage();
                    mAPI.startCountdown();
                });
            }
        }

        @Override
        public void BACtrackDidConnect(String s) {
            Log.d(TAG, "BACtrackDidConnect");
            setStatus(R.string.TEXT_DISCOVERING_SERVICES);

            blnFind = true;
        }

        @Override
        public void BACtrackDisconnected() {
            //setStatus(R.string.TEXT_DISCONNECTED);
            Log.d(TAG, "bactrackDisconnected");
            setStatus(R.string.TEXT_MEAS_DISCONNECT);
        }

        @Override
        public void BACtrackConnectionTimeout() {
            Log.d(TAG, "BACtrackConnectionTimeout");
            setStatus(R.string.TEXT_ERR_CONNECTION_TIMEOUT);
        }

        @Override
        public void BACtrackFoundBreathalyzer(BACtrackAPI.BACtrackDevice bactrackDevice) {
            Log.d(TAG, "BACtrackFoundBreathalyzer");
        }

        @Override
        public void BACtrackCountdown(int currentCountdownCount) {
            Log.d(TAG, "BACtrackCountdown");
            if (progress_max == -1) {
                progress_max = currentCountdownCount;
                progressBar.setMax(progress_max - 1);
            }

            setStatus(getString(R.string.TEXT_MEAS_PREPARATION));

            setProgressValue(progress_max - currentCountdownCount);
        }

        @Override
        public void BACtrackStart() {
            Log.d(TAG, "BACtrackStart");
            runOnUiThread(() -> progressBar.setVisibility(View.VISIBLE));
            mSavePhoto = false;
            mBlowProgress = 0;
            setProgressValue(0);
            runOnUiThread(() -> progressBar.setMax(100));
            setStatus(R.string.TEXT_BLOW_NOW);
        }

        @Override
        public void BACtrackBlow(float breathVolumeRemaining) {

            if (!mSavePhoto)
            {
                mSavePhoto = true;

                cameraHelper.savePhoto(
                        getString(R.string.PREF_GLOBAL),
                        getString(R.string.PREF_KEY_PHOTO)
                );
            }

            int progress = 100 - (int)(100.0 * breathVolumeRemaining);

            if (mBlowProgress < 100) {
                mBlowProgress = Math.min(progress, 100);
            }

            String str = String.format(
                    Locale.JAPAN,
                    "%s　%d ％",
                    getString(R.string.TEXT_KEEP_BLOWING),
                    mBlowProgress
            );

            setStatus(str);
            setProgressValue(mBlowProgress);
        }

        @Override
        public void BACtrackAnalyzing()
        {
            Log.d(TAG, "BACtrackAnalyzing");

            runOnUiThread(() -> progressBar.setVisibility(View.INVISIBLE));
            setStatus(R.string.TEXT_ANALYZING);
        }

        @Override
        public void BACtrackResults(float measuredBac) {
            Log.d(TAG, "BACtrackResults");
            //setStatus(getString(R.string.TEXT_FINISHED) + " " + measuredBac);

            moveResult(measuredBac);
        }

        @Override
        public void BACtrackFirmwareVersion(String version) {
            Log.d(TAG, "FirmwareVersion: " + version);
            //setStatus(getString(R.string.TEXT_FIRMWARE_VERSION) + " " + version);
        }

        @Override
        public void BACtrackSerial(String serialHex) {
            Log.d(TAG, "BACtrackSerial");

            SharedPreferences pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString(getString(R.string.PREF_KEY_BACTRACK_ID), serialHex);
            editor.apply();
        }

        @Override
        public void BACtrackUseCount(int useCount) {
            Log.d(TAG, "BACtrackUseCount");
            SharedPreferences pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString(getString(R.string.PREF_KEY_BACTRACK_USE_COUNT), String.valueOf(useCount));
            editor.apply();
        }

        @Override
        public void BACtrackBatteryVoltage(float voltage) {
            Log.d(TAG, "BACtrackBatteryVoltage");
            Log.d(TAG, "BatteryVoltage: " + voltage);
        }

        @Override
        public void BACtrackBatteryLevel(int level) {
            Log.d(TAG, "BatteryLevel: " + level);

            if (level == 0) {
                setBatteryMessageRedColor2();
                setBatteryMessage1("電池残量：少");
                setBatteryMessage2("充電してください");
            } else if (level < 3) {
                setBatteryMessageOrangeColor2();
                setBatteryMessage1("電池残量：中");
                setBatteryMessage2("");
            } else {
                setBatteryMessageWhiteColor2();
                setBatteryMessage1("電池残量：多");
                setBatteryMessage2("");
            }
        }

        @Override
        public void BACtrackError(int errorCode) {
            // 切断
            disConnect();

            if (errorCode == Errors.ERROR_TIME_OUT) {
                showErrorAlert(getString(R.string.TEXT_ERR_BLOW_ERROR));
            } else if (errorCode == Errors.ERROR_BLOW_ERROR) {
                showErrorAlert(getString(R.string.TEXT_ERR_BLOW_ERROR));
            } else if (errorCode == Errors.ERROR_OUT_OF_TEMPERATURE) {
                showErrorAlert("ERROR_OUT_OF_TEMPERATURE");
            } else if (errorCode == Errors.ERROR_LOW_BATTERY) {
                showErrorAlert("ERROR_LOW_BATTERY");
            } else if (errorCode == Errors.ERROR_CALIBRATION_FAIL) {
                showErrorAlert("ERROR_CALIBRATION_FAIL");
            } else if (errorCode == Errors.ERROR_NOT_CALIBRATED) {
                showErrorAlert("ERROR_NOT_CALIBRATED");
            } else if (errorCode == Errors.ERROR_COM_ERROR) {
                showErrorAlert("ERROR_COM_ERROR");
            } else if (errorCode == Errors.ERROR_INFLOW_ERROR) {
                showErrorAlert("ERROR_INFLOW_ERROR");
            } else if (errorCode == Errors.ERROR_SOLENOID_ERROR) {
                showErrorAlert("ERROR_SOLENOID_ERROR");
            } else {
                showErrorAlert(getString(R.string.TEXT_ERR_EXCEPTION));
            }
        }

        @Override
        public void BACtrackUnits(BACtrackUnit baCtrackUnit) {
            Log.d(TAG, "BACtrackUnits");
        }
    };
}
