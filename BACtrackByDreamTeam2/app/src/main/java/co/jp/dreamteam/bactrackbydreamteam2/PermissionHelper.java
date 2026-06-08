package co.jp.dreamteam.bactrackbydreamteam2;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;

public class PermissionHelper {

    public static final int REQUEST_CODE_ALL_PERMISSIONS = 100;

    // ★ アプリで必要な全権限を定義
    private static String[] getRequiredPermissions() {
        List<String> permissions = new ArrayList<>();

        // カメラ
        permissions.add(Manifest.permission.CAMERA);

        // 位置情報
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);

        // Bluetooth（Android12以上は新しい権限が必要）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN);
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT);
        } else {
            permissions.add(Manifest.permission.BLUETOOTH);
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN);
        }

        return permissions.toArray(new String[0]);
    }

    /**
     * 未許可の権限があるか確認
     * @return true = 未許可の権限あり
     */
    public static boolean hasUnGrantedPermissions(Activity activity) {
        for (String permission : getRequiredPermissions()) {
            if (ActivityCompat.checkSelfPermission(activity, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    /**
     * 全権限をまとめてリクエスト
     * 説明ダイアログを挟んでからリクエストする
     */
    public static void requestAllPermissions(Activity activity) {
        new AlertDialog.Builder(activity)
                .setCancelable(false)
                .setTitle("アプリの使用許可")
                .setMessage(
                        "このアプリは以下の権限を必要とします。\n\n" +
                                "・カメラ：測定のための写真撮影\n" +
                                "・位置情報：測定場所の記録\n" +
                                "・Bluetooth：アルコール測定器との接続\n\n" +
                                "次の画面で「許可」を選択してください。")
                .setPositiveButton(android.R.string.ok, (dialog, which) ->
                        ActivityCompat.requestPermissions(
                                activity,
                                getRequiredPermissions(),
                                REQUEST_CODE_ALL_PERMISSIONS))
                // ★ 拒否時はアプリ終了
                .setNegativeButton("終了", (dialog, which) -> activity.finish())
                .show();
    }

    /**
     * onRequestPermissionsResult から委譲して呼ぶ
     * @param callback 全許可OK / 一部拒否
     */
    public static void handlePermissionsResult(
            Activity activity,
            int requestCode,
            int[] grantResults,
            PermissionResultCallback callback) {

        if (requestCode != REQUEST_CODE_ALL_PERMISSIONS) return;

        // 拒否された権限を収集
        List<String> deniedPermissions = new ArrayList<>();
        String[] required = getRequiredPermissions();
        for (int i = 0; i < grantResults.length; i++) {
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.add(required[i]);
            }
        }

        if (deniedPermissions.isEmpty()) {
            // ★ 全て許可
            callback.onAllGranted();
        } else {
            // ★ 一部拒否 → 拒否された権限を表示してアプリ終了
            String deniedList = buildDeniedMessage(deniedPermissions);
            new AlertDialog.Builder(activity)
                    .setCancelable(false)
                    .setTitle("権限が拒否されました")
                    .setMessage("以下の権限が許可されなかったため、アプリを使用できません。\n\n"
                            + deniedList
                            + "\n\n設定画面から権限を許可してください。")
                    .setPositiveButton("終了", (dialog, which) -> {
                        callback.onDenied();
                        activity.finish();
                    })
                    .show();
        }
    }

    private static String buildDeniedMessage(List<String> deniedPermissions) {
        StringBuilder sb = new StringBuilder();
        for (String p : deniedPermissions) {
            if (p.equals(Manifest.permission.CAMERA)) {
                sb.append("・カメラ\n");
            } else if (p.equals(Manifest.permission.ACCESS_FINE_LOCATION)
                    || p.equals(Manifest.permission.ACCESS_COARSE_LOCATION)) {
                sb.append("・位置情報\n");
            } else if (p.contains("BLUETOOTH")) {
                sb.append("・Bluetooth\n");
            }
        }
        return sb.toString();
    }

    public interface PermissionResultCallback {
        void onAllGranted();
        void onDenied();
    }
}