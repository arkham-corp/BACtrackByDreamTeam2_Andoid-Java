package co.jp.dreamteam.bactrackbydreamteam2;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.gms.tasks.Task;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;

import io.realm.Realm;
import androidx.annotation.NonNull;

public class MainActivity extends Activity {

    final int REQUEST_CODE_START_UPDATE_FLOW = 1;
    private static final String TAG = "MainActivity";

    SharedPreferences pref;
    SharedPreferences.Editor editor;

    private Button main_btnDecision;

    /**
     * 初期処理
     */
    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Realm realm = Realm.getDefaultInstance();

        TextView textViewAppVer = this.findViewById(R.id.main_textViewAppVer);
        textViewAppVer.setText("appVer：" + getVersionName(this));

        TextView textViewSchemaVer = this.findViewById(R.id.main_textViewSchemaVer);
        textViewSchemaVer.setText("schemaVer：" + realm.getVersion());

        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);

        // 更新確認
        UpdateCheck();

        main_btnDecision = this.findViewById(R.id.main_btnDecision);
        main_btnDecision.setOnClickListener(btnDecisionClicked);

        // ★ 起動時はボタンを無効化（権限確認完了後に有効化）
        main_btnDecision.setEnabled(false);

        // ★ 利用規約確認 → 同意後に権限チェックへ
        String agreement = pref.getString(getString(R.string.PREF_KEY_AGREEMENT), "");
        if (agreement.isEmpty()) {
            showAgreementDialog();
        } else {
            // 同意済み → 権限チェックへ
            checkPermissions();
        }
    }

    /**
     * ★ 利用規約ダイアログ
     */
    private void showAgreementDialog() {
        LayoutInflater inflater = (LayoutInflater) this.getSystemService(LAYOUT_INFLATER_SERVICE);
        final View layout = inflater.inflate(R.layout.dialog_areement,
                findViewById(R.id.layout_root));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("利用規約");
        builder.setView(layout);
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.TEXT_AGREE), (dialog, which) -> {
            // 同意を保存
            editor = pref.edit();
            editor.putString(getString(R.string.PREF_KEY_AGREEMENT), "1");
            editor.commit();
            // ★ 同意後に権限チェックへ
            checkPermissions();
        });
        builder.setNegativeButton(getString(R.string.TEXT_NOT_AGREE),
                (dialog, which) -> MainActivity.this.finish());
        builder.create().show();
    }

    /**
     * ★ 権限チェック
     * 全許可済み → ボタン有効化
     * 未許可あり → 許可ダイアログ表示
     */
    private void checkPermissions() {
        if (PermissionHelper.hasUnGrantedPermissions(this)) {
            PermissionHelper.requestAllPermissions(this);
        } else {
            // 全て許可済み → ボタン有効化
            main_btnDecision.setEnabled(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        PermissionHelper.handlePermissionsResult(
                this,
                requestCode,
                grantResults,
                new PermissionHelper.PermissionResultCallback() {
                    @Override
                    public void onAllGranted() {
                        // ★ 全許可 → ボタン有効化
                        main_btnDecision.setEnabled(true);
                    }

                    @Override
                    public void onDenied() {
                        // 拒否 → handlePermissionsResult内でfinish()済み
                        // ボタンは無効のまま
                    }
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        main_btnDecision.setEnabled(true);
    }

    public String getVersionName(Activity activity) {

        try {
            // Java パッケージ名を取得
            // android.content.Context#getPackageName
            String name = activity.getPackageName();

            // インストールされているアプリケーションパッケージの
            // 情報を取得するためのオブジェクトを取得
            // android.content.Context#getPackageManager
            PackageManager pm = activity.getPackageManager();

            // アプリケーションパッケージの情報を取得
            PackageInfo info = pm.getPackageInfo(name, PackageManager.GET_META_DATA);

            // バージョン番号の文字列を返す
            return info.versionName;

        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    @SuppressWarnings("deprecation")
    public void UpdateCheck() {
        AppUpdateManager appUpdateManager = AppUpdateManagerFactory.create(this);

        // Returns an intent object that you use to check for an update.
        Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();

        // Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    // This example applies an immediate update. To apply a flexible update
                    // instead, pass in AppUpdateType.FLEXIBLE
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                // Request the update.
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            // Pass the intent that is returned by 'getAppUpdateInfo()'.
                            appUpdateInfo,
                            // Or 'AppUpdateType.FLEXIBLE' for flexible updates.
                            AppUpdateType.IMMEDIATE,
                            // The current activity making the update request.
                            this,
                            // Include a request code to later monitor this update request.
                            REQUEST_CODE_START_UPDATE_FLOW);
                } catch (IntentSender.SendIntentException e) {
                    //e.printStackTrace();
                }
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_CODE_START_UPDATE_FLOW) {
            if (resultCode != RESULT_OK) {
                Log.d(TAG, getString(R.string.UPDATE_FILED));
            }
        }
    }

    OnClickListener btnDecisionClicked = new OnClickListener() {
        @Override
        public void onClick(View v) {

            // 保存値クリア
            editor = pref.edit();
            editor.remove(getString(R.string.PREF_KEY_ADDRESS));
            editor.remove(getString(R.string.PREF_KEY_LAT));
            editor.remove(getString(R.string.PREF_KEY_LON));
            editor.remove(getString(R.string.PREF_KEY_MEASUREMENT));
            editor.remove(getString(R.string.PREF_KEY_ALCOHOL_VALUE_DIV));
            editor.remove(getString(R.string.PREF_KEY_PHOTO));
            editor.remove(getString(R.string.PREF_KEY_INSPECTION_TIME));
            editor.remove(getString(R.string.PREF_KEY_BACTRACK_ID));
            editor.commit();

            main_btnDecision.setEnabled(false);
            Intent intent = new Intent(getApplication(), CompanyActivity.class);
            startActivity(intent);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
    }


}
