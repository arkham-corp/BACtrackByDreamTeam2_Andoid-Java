package co.jp.dreamteam.bactrackbydreamteam2;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;

import org.json.JSONException;
import org.json.JSONObject;

public class DriverActivity extends Activity {
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    String company_code;
    EditText editTextDriver;
    Button driver_btnDecision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver);

        this.editTextDriver = this.findViewById(R.id.driver_editTextDriver);

        driver_btnDecision = this.findViewById(R.id.driver_btnDecision);
        driver_btnDecision.setOnClickListener(btnDecisionClicked);

        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);

        editTextDriver.setText(pref.getString(getString(R.string.PREF_KEY_DRIVER), ""));

        company_code = pref.getString(getString(R.string.PREF_KEY_COMPANY), "");
    }

    OnClickListener btnDecisionClicked = v -> exec_post();

    @Override
    protected void onStart() {
        super.onStart();
        driver_btnDecision.setEnabled(true);
    }

    /**
     * 運転手エラー
     */
    private void errorDriverNotFound() {
        runOnUiThread(() -> {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriverActivity.this);

            // ダイアログの設定
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
            alertDialog.setMessage(getString(R.string.TEXT_ERR_DRIVER_NOT_FOUND));

            // OK(肯定的な)ボタンの設定
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_STATUS), "1");
                editor.commit();
                driver_btnDecision.setEnabled(true);
            });

            alertDialog.show();
        });
    }

    /**
     * HTTPコネクションエラー
     */
    private void errorHttp() {
        runOnUiThread(() -> {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriverActivity.this);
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

    // POST通信を実行（AsyncTaskによる非同期処理を使うバージョン）
    private void exec_post() {
        driver_btnDecision.setEnabled(false);

        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
        String status = pref.getString(getString(R.string.PREF_KEY_STATUS), "0");
        if (status.equals("1")) {

            // 接続先
            String strHttpUrl = pref.getString(getString(R.string.PREF_KEY_HTTP_URL), "");
            String strVerifyHostname = pref.getString(getString(R.string.PREF_KEY_VERIFY_HOSTNAME), "");
            // 非同期タスクを定義
            @SuppressLint("HandlerLeak") HttpPostTask task = new HttpPostTask(
                    this,
                    strHttpUrl + getString(R.string.HTTP_GET_DRIVER),

                    // タスク完了時に呼ばれるUIのハンドラ
                    new HttpPostHandler() {

                        @Override
                        public void onPostCompleted(String response) {
                            try {
                                JSONObject json = new JSONObject(response);

                                // 受信結果をUIに表示
                                if (json.getString("status").equals("true")) {

                                    editor = pref.edit();
                                    editor.putString(getString(R.string.PREF_KEY_DRIVER), editTextDriver.getText().toString());
                                    editor.commit();

                                    Intent intent = new Intent(getApplication(), CarNoActivity.class);
                                    startActivity(intent);

                                } else {
                                    errorDriverNotFound();
                                }

                            } catch (JSONException e) {
                                errorHttp();
                            }
                        }
                        @Override
                        public void onPostFailed(String response) {
                            errorHttp();
                        }
                    }
            );

            // パラメータセット
            task.setVerify_hostname(strVerifyHostname);
            task.addPostParam(getString(R.string.HTTP_PARAM_COMPANY_CODE), company_code);
            task.addPostParam(getString(R.string.HTTP_PARAM_DRIVER_CODE), editTextDriver.getText().toString());

            // タスクを開始
            //noinspection deprecation
            task.execute();

        } else {
            if(editTextDriver.getText().toString().isEmpty())
            {
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriverActivity.this);
                alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));
                alertDialog.setMessage(getString(R.string.TEXT_ERROR_DRIVER_CODE));
                alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> driver_btnDecision.setEnabled(true));
                alertDialog.show();
            } else {
                editor = pref.edit();
                editor.putString(getString(R.string.PREF_KEY_DRIVER), editTextDriver.getText().toString());
                editor.commit();

                Intent intent = new Intent(getApplication(), CarNoActivity.class);
                startActivity(intent);
            }
        }
    }
}
