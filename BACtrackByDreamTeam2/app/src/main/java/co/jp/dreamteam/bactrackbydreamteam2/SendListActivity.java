package co.jp.dreamteam.bactrackbydreamteam2;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;

public class SendListActivity extends Activity {

    private Realm realm;

    RecyclerView send_list_recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_list);
        send_list_recyclerView = this.findViewById(R.id.send_list_recyclerView);
        realm = Realm.getDefaultInstance();

        // 過去データ削除
        deleteData();

        // 一覧取得
        SharedPreferences pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
        RealmResults<RealmLocalDataAlcoholResult> alcoholResult = realm.where(RealmLocalDataAlcoholResult.class)
                .equalTo("company_code", pref.getString(getString(R.string.PREF_KEY_COMPANY), ""))
                .findAll()
                .sort("inspection_time", Sort.DESCENDING);

        // クリック時の画面移動
        SendListAdapter adapter = new SendListAdapter(this, alcoholResult
                , item -> {
            // クリック時の処理
            // 画面移動
            Intent intent = new Intent(getApplication(), TransmissionContentActivity.class);
            intent.putExtra("id", item.getId());
            startActivity(intent);
        }, true);

        send_list_recyclerView.setHasFixedSize(true);
        send_list_recyclerView.setLayoutManager(new LinearLayoutManager(this));
        send_list_recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
    }
    private void deleteData() {

        // 過去データ削除
        realm.beginTransaction();
        RealmResults<RealmLocalDataAlcoholResult> resultList = realm.where(RealmLocalDataAlcoholResult.class)
                .findAll();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE,-7); // 7日減算
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.JAPAN);
        String deleteDate = sdf.format(cal.getTime());

        for (RealmLocalDataAlcoholResult result:resultList) {
            String start_ymd = result.getInspection_ymd();
            if (start_ymd.compareTo(deleteDate) <= 0) {
                result.deleteFromRealm();
            }
        }
        realm.commitTransaction();
    }

}