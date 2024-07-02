package co.jp.dreamteam.bactrackbydreamteam2;

import android.app.Application;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class MainApplication extends Application {

    public final long realmSchemaVersion = 1L;

    @Override
    public void onCreate() {
        super.onCreate();

        // レルム準備
        Realm.init(this);

        // 整合性チェック
        try {
            // マイグレーション
            RealmConfiguration config = new RealmConfiguration.Builder()
                    .schemaVersion(realmSchemaVersion) // スキーマのバージョンを指定
                    .migration(new RealmLoacalMigration()) // マイグレーションクラスを指定
                    .build();
            // チェック
            Realm.getDefaultInstance();
        }
        catch (Exception ex)
        {
            // 不整合の場合は強制的にDB再作成
            RealmConfiguration config = new RealmConfiguration.Builder()
                    .deleteRealmIfMigrationNeeded()
                    .build();
            Realm.setDefaultConfiguration(config);
            Realm.getDefaultInstance();
        }
    }
}
