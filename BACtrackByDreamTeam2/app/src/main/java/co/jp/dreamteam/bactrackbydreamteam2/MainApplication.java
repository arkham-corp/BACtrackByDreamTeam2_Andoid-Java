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
            RealmConfiguration config = new RealmConfiguration.Builder()
                    .schemaVersion(realmSchemaVersion) // 新しいスキーマバージョン番号
                    .migration(new RealmLocalMigration()) // Migrationクラスのインスタンス
                    .build();
            Realm.setDefaultConfiguration(config);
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
