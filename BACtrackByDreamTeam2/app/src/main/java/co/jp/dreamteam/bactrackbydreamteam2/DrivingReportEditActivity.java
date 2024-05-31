package co.jp.dreamteam.bactrackbydreamteam2;

import static android.text.InputType.TYPE_NULL;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;

public class DrivingReportEditActivity extends FragmentActivity {

    private SharedPreferences pref;

    private Realm realm;

    int driving_report_id;

    EditText driving_report_edit_txtDriverCode;
    EditText driving_report_edit_txtCarNumber;

    EditText driving_report_edit_txtDrivingStartYmd;
    EditText driving_report_edit_txtDrivingStartHm;
    EditText driving_report_edit_txtDrivingEndYmd;
    EditText driving_report_edit_txtDrivingEndHm;
    EditText driving_report_edit_txtDrivingStartKm;
    EditText driving_report_edit_txtDrivingEndKm;
    EditText driving_report_edit_txtRefuelingStatus;
    EditText driving_report_edit_txtAbnormalReport;
    EditText driving_report_edit_txtInstruction;
    TextView driving_report_edit_lblFreeTitle1;
    TextView driving_report_edit_lblFreeTitle2;
    TextView driving_report_edit_lblFreeTitle3;
//202404 start
    TextView driving_report_edit_lblFreeTitle4;
    TextView driving_report_edit_lblFreeTitle5;
    TextView driving_report_edit_lblFreeTitle6;
    TextView driving_report_edit_lblFreeTitle7;
    TextView driving_report_edit_lblFreeTitle8;
//202404 finish
    EditText driving_report_edit_txtFreeFld1;
    EditText driving_report_edit_txtFreeFld2;
    EditText driving_report_edit_txtFreeFld3;
//202404 start
    EditText driving_report_edit_txtFreeFld4;
    EditText driving_report_edit_txtFreeFld5;
    EditText driving_report_edit_txtFreeFld6;
    EditText driving_report_edit_txtFreeFld7;
    EditText driving_report_edit_txtFreeFld8;
    CheckBox driving_report_edit_chkFreeFld1;
    CheckBox driving_report_edit_chkFreeFld2;
    CheckBox driving_report_edit_chkFreeFld3;
    CheckBox driving_report_edit_chkFreeFld4;
    CheckBox driving_report_edit_chkFreeFld5;
    CheckBox driving_report_edit_chkFreeFld6;
    CheckBox driving_report_edit_chkFreeFld7;
    CheckBox driving_report_edit_chkFreeFld8;
//202404 finish

    ImageButton driving_report_edit_btnDrivingStartYmd;
    ImageButton driving_report_edit_btnDrivingStartHm;
    ImageButton driving_report_edit_btnDrivingEndYmd;
    ImageButton driving_report_edit_btnDrivingEndHm;

    Button driving_report_edit_btnSave;
    Button driving_report_edit_btnDetail;
    Button driving_report_edit_btnSend;
    Button driving_report_edit_btnDelete;

    int errorCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driving_report_edit);

        pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);

        realm = Realm.getDefaultInstance();

        driving_report_id = getIntent().getIntExtra("id", 0);

        // 運転手
        driving_report_edit_txtDriverCode = this.findViewById(R.id.driving_report_edit_txtDriverCode);

        // 車番
        driving_report_edit_txtCarNumber = this.findViewById(R.id.driving_report_edit_txtCarNumber);

        // 開始日付ピッカー
        driving_report_edit_txtDrivingStartYmd = this.findViewById(R.id.driving_report_edit_txtDrivingStartYmd);

        // 開始時刻ピッカー
        driving_report_edit_txtDrivingStartHm = this.findViewById(R.id.driving_report_edit_txtDrivingStartHm);

        // 終了日付ピッカー
        driving_report_edit_txtDrivingEndYmd = this.findViewById(R.id.driving_report_edit_txtDrivingEndYmd);

        // 終了時刻ピッカー
        driving_report_edit_txtDrivingEndHm = this.findViewById(R.id.driving_report_edit_txtDrivingEndHm);

        // 乗務開始メーター
        driving_report_edit_txtDrivingStartKm = this.findViewById(R.id.driving_report_edit_txtDrivingStartKm);

        // 乗務終了メーター
        driving_report_edit_txtDrivingEndKm = this.findViewById(R.id.driving_report_edit_txtDrivingEndKm);

        // 給油状況
        driving_report_edit_txtRefuelingStatus = this.findViewById(R.id.driving_report_edit_txtRefuelingStatus);

        // 異常報告
        driving_report_edit_txtAbnormalReport = this.findViewById(R.id.driving_report_edit_txtAbnormalReport);

        // 連絡事項
        driving_report_edit_txtInstruction = this.findViewById(R.id.driving_report_edit_txtInstruction);
        driving_report_edit_lblFreeTitle1 = this.findViewById(R.id.driving_report_edit_lblFreeTitle1);
        driving_report_edit_lblFreeTitle2 = this.findViewById(R.id.driving_report_edit_lblFreeTitle2);
        driving_report_edit_lblFreeTitle3 = this.findViewById(R.id.driving_report_edit_lblFreeTitle3);
//202404 start
        driving_report_edit_lblFreeTitle4 = this.findViewById(R.id.driving_report_edit_lblFreeTitle4);
        driving_report_edit_lblFreeTitle5 = this.findViewById(R.id.driving_report_edit_lblFreeTitle5);
        driving_report_edit_lblFreeTitle6 = this.findViewById(R.id.driving_report_edit_lblFreeTitle6);
        driving_report_edit_lblFreeTitle7 = this.findViewById(R.id.driving_report_edit_lblFreeTitle7);
        driving_report_edit_lblFreeTitle8 = this.findViewById(R.id.driving_report_edit_lblFreeTitle8);
//202404 finish
        driving_report_edit_txtFreeFld1 = this.findViewById(R.id.driving_report_edit_txtFreeFld1);
        driving_report_edit_txtFreeFld2 = this.findViewById(R.id.driving_report_edit_txtFreeFld2);
        driving_report_edit_txtFreeFld3 = this.findViewById(R.id.driving_report_edit_txtFreeFld3);
//202404 start
        driving_report_edit_txtFreeFld4 = this.findViewById(R.id.driving_report_edit_txtFreeFld4);
        driving_report_edit_txtFreeFld5 = this.findViewById(R.id.driving_report_edit_txtFreeFld5);
        driving_report_edit_txtFreeFld6 = this.findViewById(R.id.driving_report_edit_txtFreeFld6);
        driving_report_edit_txtFreeFld7 = this.findViewById(R.id.driving_report_edit_txtFreeFld7);
        driving_report_edit_txtFreeFld8 = this.findViewById(R.id.driving_report_edit_txtFreeFld8);

        driving_report_edit_chkFreeFld1 = this.findViewById(R.id.driving_report_edit_chkFreeFld1);
        driving_report_edit_chkFreeFld2 = this.findViewById(R.id.driving_report_edit_chkFreeFld2);
        driving_report_edit_chkFreeFld3 = this.findViewById(R.id.driving_report_edit_chkFreeFld3);
        driving_report_edit_chkFreeFld4 = this.findViewById(R.id.driving_report_edit_chkFreeFld4);
        driving_report_edit_chkFreeFld5 = this.findViewById(R.id.driving_report_edit_chkFreeFld5);
        driving_report_edit_chkFreeFld6 = this.findViewById(R.id.driving_report_edit_chkFreeFld6);
        driving_report_edit_chkFreeFld7 = this.findViewById(R.id.driving_report_edit_chkFreeFld7);
        driving_report_edit_chkFreeFld8 = this.findViewById(R.id.driving_report_edit_chkFreeFld8);
//202404 finish

        // クリアボタン
        driving_report_edit_btnDrivingStartYmd = this.findViewById(R.id.driving_report_edit_btnDrivingStartYmd);

        driving_report_edit_btnDrivingStartHm = this.findViewById(R.id.driving_report_edit_btnDrivingStartHm);

        driving_report_edit_btnDrivingEndYmd = this.findViewById(R.id.driving_report_edit_btnDrivingEndYmd);

        driving_report_edit_btnDrivingEndHm = this.findViewById(R.id.driving_report_edit_btnDrivingEndHm);

        // 保存ボタン
        driving_report_edit_btnSave = this.findViewById(R.id.driving_report_edit_btnSave);
        driving_report_edit_btnSave.setOnClickListener(btnSaveClicked);

        // 明細ボタン
        driving_report_edit_btnDetail = this.findViewById(R.id.driving_report_edit_btnDetail);
        driving_report_edit_btnDetail.setOnClickListener(btnDetailClicked);

        // 送信ボタン
        driving_report_edit_btnSend = this.findViewById(R.id.driving_report_edit_btnSend);
        driving_report_edit_btnSend.setOnClickListener(btnSendClicked);

        // 削除ボタン
        driving_report_edit_btnDelete = this.findViewById(R.id.driving_report_edit_btnDelete);
        driving_report_edit_btnDelete.setOnClickListener(btnDeleteClicked);

        // 値取得
        RealmLocalDataDrivingReport drivingReport = readRecord();

        if (drivingReport == null) {
            // 設定ファイル取得
            pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
            driving_report_edit_txtDriverCode.setText(pref.getString(getString(R.string.PREF_KEY_DRIVER), ""));
            driving_report_edit_txtCarNumber.setText(pref.getString(getString(R.string.PREF_KEY_CAR_NO), ""));
            driving_report_edit_lblFreeTitle1.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE1), ""));
            driving_report_edit_lblFreeTitle2.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE2), ""));
            driving_report_edit_lblFreeTitle3.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE3), ""));
//202404 start
            driving_report_edit_lblFreeTitle4.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE4), ""));
            driving_report_edit_lblFreeTitle5.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE5), ""));
            driving_report_edit_lblFreeTitle6.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE6), ""));
            driving_report_edit_lblFreeTitle7.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE7), ""));
            driving_report_edit_lblFreeTitle8.setText(pref.getString(getString(R.string.PREF_KEY_FREE_TITLE8), ""));

            String division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION1), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld1.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld1.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION2), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld2.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld2.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION3), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld3.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld3.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION4), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld4.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld4.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION5), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld5.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld5.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION6), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld6.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld6.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION7), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld7.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld7.setVisibility(View.INVISIBLE);
            }
            division = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION8), "0");
            if (division.equals("0")) {
                driving_report_edit_chkFreeFld8.setVisibility(View.INVISIBLE);
            } else {
                driving_report_edit_txtFreeFld8.setVisibility(View.INVISIBLE);
            }

            LocalDateTime nowDate = LocalDateTime.now();
            DateTimeFormatter dtf1 =
                    DateTimeFormatter.ofPattern("yyyy/MM/dd");
            DateTimeFormatter dtf2 =
                    DateTimeFormatter.ofPattern("HH:mm");

            String strDate = dtf1.format(nowDate);
            driving_report_edit_txtDrivingStartYmd.setText(strDate);
            String strTime = dtf2.format(nowDate);
            driving_report_edit_txtDrivingStartHm.setText(strTime);

//202404 finish
            // ピッカーイベントセット
            driving_report_edit_txtDrivingStartYmd.setOnClickListener(txtDrivingStartYmdClicked);
            driving_report_edit_txtDrivingStartHm.setOnClickListener(txtDrivingStartHmClicked);
            driving_report_edit_txtDrivingEndYmd.setOnClickListener(txtDrivingEndYmdClicked);
            driving_report_edit_txtDrivingEndHm.setOnClickListener(txtDrivingEndHmClicked);
            // クリアボタンイベント
            driving_report_edit_btnDrivingStartYmd.setOnClickListener(btnDrivingStartYmdClearClicked);
            driving_report_edit_btnDrivingStartHm.setOnClickListener(btnDrivingStartHmClearClicked);
            driving_report_edit_btnDrivingEndYmd.setOnClickListener(btnDrivingEndYmdClearClicked);
            driving_report_edit_btnDrivingEndHm.setOnClickListener(btnDrivingEndHmClearClicked);

            driving_report_edit_btnDelete.setEnabled(false);

        } else {
            // 値セット
            driving_report_edit_txtDriverCode.setText(drivingReport.getDriver_code());
            driving_report_edit_txtCarNumber.setText(drivingReport.getCar_number());
            if (!drivingReport.getDriving_start_ymd().equals("")) {
                String strDate = drivingReport.getDriving_start_ymd().substring(0, 4) +
                        "/" + drivingReport.getDriving_start_ymd().substring(4, 6) +
                        "/" + drivingReport.getDriving_start_ymd().substring(6, 8);
                driving_report_edit_txtDrivingStartYmd.setText(strDate);
            }
            if (!drivingReport.getDriving_start_hm().equals("")) {
                String strTime = drivingReport.getDriving_start_hm().substring(0, 2) +
                        ":" + drivingReport.getDriving_start_hm().substring(2, 4);
                driving_report_edit_txtDrivingStartHm.setText(strTime);
            }
            if (!drivingReport.getDriving_end_ymd().equals("")) {
                String strDate = drivingReport.getDriving_end_ymd().substring(0, 4) +
                        "/" + drivingReport.getDriving_end_ymd().substring(4, 6) +
                        "/" + drivingReport.getDriving_end_ymd().substring(6, 8);
                driving_report_edit_txtDrivingEndYmd.setText(strDate);
            }
            if (!drivingReport.getDriving_end_hm().equals("")) {
                String strTime = drivingReport.getDriving_end_hm().substring(0, 2) +
                        ":" + drivingReport.getDriving_end_hm().substring(2, 4);
                driving_report_edit_txtDrivingEndHm.setText(strTime);
            }
            driving_report_edit_txtDrivingStartKm.setText(String.format(Locale.JAPAN, "%.0f", drivingReport.getDriving_start_km()));
            driving_report_edit_txtDrivingEndKm.setText(String.format(Locale.JAPAN, "%.0f", drivingReport.getDriving_end_km()));
            driving_report_edit_txtRefuelingStatus.setText(drivingReport.getRefueling_status());
            driving_report_edit_txtAbnormalReport.setText(drivingReport.getAbnormal_report());
            driving_report_edit_txtInstruction.setText(drivingReport.getInstruction());

            driving_report_edit_lblFreeTitle1.setText(drivingReport.getFree_title1());
            driving_report_edit_lblFreeTitle2.setText(drivingReport.getFree_title2());
            driving_report_edit_lblFreeTitle3.setText(drivingReport.getFree_title3());
//202404 start
            driving_report_edit_lblFreeTitle4.setText(drivingReport.getFree_title4());
            driving_report_edit_lblFreeTitle5.setText(drivingReport.getFree_title5());
            driving_report_edit_lblFreeTitle6.setText(drivingReport.getFree_title6());
            driving_report_edit_lblFreeTitle7.setText(drivingReport.getFree_title7());
            driving_report_edit_lblFreeTitle8.setText(drivingReport.getFree_title8());

            String division = drivingReport.getFree_div1();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld1.setText(drivingReport.getFree_fld1());
                driving_report_edit_chkFreeFld1.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld1().equals("1")) {
                    driving_report_edit_chkFreeFld1.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld1.setChecked(false);
                }
                driving_report_edit_txtFreeFld1.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div2();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld2.setText(drivingReport.getFree_fld2());
                driving_report_edit_chkFreeFld2.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld2().equals("1")) {
                    driving_report_edit_chkFreeFld2.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld2.setChecked(false);
                }
                driving_report_edit_txtFreeFld2.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div3();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld3.setText(drivingReport.getFree_fld3());
                driving_report_edit_chkFreeFld3.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld3().equals("1")) {
                    driving_report_edit_chkFreeFld3.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld3.setChecked(false);
                }
                driving_report_edit_txtFreeFld3.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div4();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld4.setText(drivingReport.getFree_fld4());
                driving_report_edit_chkFreeFld4.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld4().equals("1")) {
                    driving_report_edit_chkFreeFld4.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld4.setChecked(false);
                }
                driving_report_edit_txtFreeFld4.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div5();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld5.setText(drivingReport.getFree_fld5());
                driving_report_edit_chkFreeFld5.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld5().equals("1")) {
                    driving_report_edit_chkFreeFld5.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld5.setChecked(false);
                }
                driving_report_edit_txtFreeFld5.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div6();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld6.setText(drivingReport.getFree_fld6());
                driving_report_edit_chkFreeFld6.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld6().equals("1")) {
                    driving_report_edit_chkFreeFld6.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld6.setChecked(false);
                }
                driving_report_edit_txtFreeFld6.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div7();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld7.setText(drivingReport.getFree_fld7());
                driving_report_edit_chkFreeFld7.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld7().equals("1")) {
                    driving_report_edit_chkFreeFld7.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld7.setChecked(false);
                }
                driving_report_edit_txtFreeFld7.setVisibility(View.INVISIBLE);
            }
            division = drivingReport.getFree_div8();
            if(division.equals("0")) {
                driving_report_edit_txtFreeFld8.setText(drivingReport.getFree_fld8());
                driving_report_edit_chkFreeFld8.setVisibility(View.INVISIBLE);
            } else {
                if(drivingReport.getFree_fld8().equals("1")) {
                    driving_report_edit_chkFreeFld8.setChecked(true);
                } else {
                    driving_report_edit_chkFreeFld8.setChecked(false);
                }
                driving_report_edit_txtFreeFld8.setVisibility(View.INVISIBLE);
            }
//202404 finish
            if (String.valueOf(drivingReport.getSendFlg()).equals("1")) {
                SetReadOnly(driving_report_edit_txtDriverCode);
                SetReadOnly(driving_report_edit_txtCarNumber);
                SetReadOnly(driving_report_edit_txtDrivingStartYmd);
                SetReadOnly(driving_report_edit_txtDrivingStartHm);
                SetReadOnly(driving_report_edit_txtDrivingEndYmd);
                SetReadOnly(driving_report_edit_txtDrivingEndHm);
                SetReadOnly(driving_report_edit_txtDrivingStartKm);
                SetReadOnly(driving_report_edit_txtDrivingEndKm);
                SetReadOnly(driving_report_edit_txtRefuelingStatus);
                SetReadOnly(driving_report_edit_txtAbnormalReport);
                SetReadOnly(driving_report_edit_txtInstruction);
                SetReadOnly(driving_report_edit_txtFreeFld1);
                SetReadOnly(driving_report_edit_txtFreeFld2);
                SetReadOnly(driving_report_edit_txtFreeFld3);
//202404 start
                SetReadOnly(driving_report_edit_txtFreeFld4);
                SetReadOnly(driving_report_edit_txtFreeFld5);
                SetReadOnly(driving_report_edit_txtFreeFld6);
                SetReadOnly(driving_report_edit_txtFreeFld7);
                SetReadOnly(driving_report_edit_txtFreeFld8);
//202404 finish
                SetReadOnly(driving_report_edit_chkFreeFld1);
                SetReadOnly(driving_report_edit_chkFreeFld2);
                SetReadOnly(driving_report_edit_chkFreeFld3);
//202404 start
                SetReadOnly(driving_report_edit_chkFreeFld4);
                SetReadOnly(driving_report_edit_chkFreeFld5);
                SetReadOnly(driving_report_edit_chkFreeFld6);
                SetReadOnly(driving_report_edit_chkFreeFld7);
                SetReadOnly(driving_report_edit_chkFreeFld8);
//202404 finish
                driving_report_edit_btnDrivingStartYmd.setEnabled(false);
                driving_report_edit_btnDrivingStartHm.setEnabled(false);
                driving_report_edit_btnDrivingEndYmd.setEnabled(false);
                driving_report_edit_btnDrivingEndHm.setEnabled(false);

                driving_report_edit_btnSave.setEnabled(false);
                driving_report_edit_btnSend.setEnabled(false);
                driving_report_edit_btnDelete.setEnabled(false);

            } else {
                // ピッカーイベントセット
                driving_report_edit_txtDrivingStartYmd.setOnClickListener(txtDrivingStartYmdClicked);
                driving_report_edit_txtDrivingStartHm.setOnClickListener(txtDrivingStartHmClicked);
                driving_report_edit_txtDrivingEndYmd.setOnClickListener(txtDrivingEndYmdClicked);
                driving_report_edit_txtDrivingEndHm.setOnClickListener(txtDrivingEndHmClicked);
                // クリアボタンイベント
                driving_report_edit_btnDrivingStartYmd.setOnClickListener(btnDrivingStartYmdClearClicked);
                driving_report_edit_btnDrivingStartHm.setOnClickListener(btnDrivingStartHmClearClicked);
                driving_report_edit_btnDrivingEndYmd.setOnClickListener(btnDrivingEndYmdClearClicked);
                driving_report_edit_btnDrivingEndHm.setOnClickListener(btnDrivingEndHmClearClicked);
            }
        }
//202404 start
        if(driving_report_edit_lblFreeTitle1.getText().equals("")) {
            driving_report_edit_lblFreeTitle1.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld1.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld1.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle2.getText().equals("")) {
            driving_report_edit_lblFreeTitle2.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld2.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld2.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle3.getText().equals("")) {
            driving_report_edit_lblFreeTitle3.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld3.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld3.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle4.getText().equals("")) {
            driving_report_edit_lblFreeTitle4.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld4.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld4.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle5.getText().equals("")) {
            driving_report_edit_lblFreeTitle5.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld5.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld5.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle6.getText().equals("")) {
            driving_report_edit_lblFreeTitle6.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld6.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld6.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle7.getText().equals("")) {
            driving_report_edit_lblFreeTitle7.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld7.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld7.setVisibility(View.GONE);
        }
        if(driving_report_edit_lblFreeTitle8.getText().equals("")) {
            driving_report_edit_lblFreeTitle8.setVisibility(View.GONE);
            driving_report_edit_txtFreeFld8.setVisibility(View.GONE);
            driving_report_edit_chkFreeFld8.setVisibility(View.GONE);
        }
//202404 finish

    }

    private void SetReadOnly(EditText control) {
        control.setFocusable(false);
        control.setFocusableInTouchMode(false);
        control.setInputType(TYPE_NULL);
    }
    private void SetReadOnly(CheckBox control) {
        control.setFocusable(false);
        control.setFocusableInTouchMode(false);
        control.setInputType(TYPE_NULL);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
    }

    View.OnClickListener txtDrivingStartYmdClicked = v -> showDatePickerDialogStartYmd(
            "DrivingStartYmd", String.valueOf(driving_report_edit_txtDrivingStartYmd.getText()));
    View.OnClickListener txtDrivingStartHmClicked = v -> showTimePickerDialogStartHm(
            "DrivingStartHm", String.valueOf(driving_report_edit_txtDrivingStartHm.getText()));
    View.OnClickListener txtDrivingEndYmdClicked = v -> showDatePickerDialogEndYmd(
            "DrivingEndYmd", String.valueOf(driving_report_edit_txtDrivingEndYmd.getText()));
    View.OnClickListener txtDrivingEndHmClicked = v -> showTimePickerDialogEndHm(
            "DrivingEndHm", String.valueOf(driving_report_edit_txtDrivingEndHm.getText()));

    View.OnClickListener btnDrivingStartYmdClearClicked = v -> driving_report_edit_txtDrivingStartYmd.setText("");

    View.OnClickListener btnDrivingStartHmClearClicked = v -> driving_report_edit_txtDrivingStartHm.setText("");

    View.OnClickListener btnDrivingEndYmdClearClicked = v -> driving_report_edit_txtDrivingEndYmd.setText("");

    View.OnClickListener btnDrivingEndHmClearClicked = v -> driving_report_edit_txtDrivingEndHm.setText("");

    public void showDatePickerDialogStartYmd(String tag, String defaultValue) {
        DatePickerDialog.OnDateSetListener listener = (datePicker, year, month, day) -> {
            String ymd = String.format(Locale.JAPAN, "%04d", year)
                    + "/" + String.format(Locale.JAPAN, "%02d", month)
                    + "/" + String.format(Locale.JAPAN, "%02d", day);
            driving_report_edit_txtDrivingStartYmd.setText(ymd);
        };
        DatePickerFragment newFragment = new DatePickerFragment(listener);
        Bundle args = new Bundle();
        args.putString("default", defaultValue);
        newFragment.setArguments(args);
        newFragment.show(getSupportFragmentManager(), tag);
    }

    public void showTimePickerDialogStartHm(String tag, String defaultValue) {
        TimePickerDialog.OnTimeSetListener listener = (view, hourOfDay, minute) -> {
            String hm = String.format(Locale.JAPAN, "%02d", hourOfDay) + ":" + String.format(Locale.JAPAN, "%02d", minute);
            driving_report_edit_txtDrivingStartHm.setText(hm);
        };
        TimePickerFragment newFragment = new TimePickerFragment(listener);
        Bundle args = new Bundle();
        args.putString("default", defaultValue);
        newFragment.setArguments(args);
        newFragment.show(getSupportFragmentManager(), tag);

    }

    public void showDatePickerDialogEndYmd(String tag, String defaultValue) {
        DatePickerDialog.OnDateSetListener listener = (datePicker, year, month, day) -> {
            String ymd = String.format(Locale.JAPAN, "%04d", year)
                    + "/" + String.format(Locale.JAPAN, "%02d", month)
                    + "/" + String.format(Locale.JAPAN, "%02d", day);
            driving_report_edit_txtDrivingEndYmd.setText(ymd);
        };
        DatePickerFragment newFragment = new DatePickerFragment(listener);
        Bundle args = new Bundle();
        args.putString("default", defaultValue);
        newFragment.setArguments(args);
        newFragment.show(getSupportFragmentManager(), tag);
    }

    public void showTimePickerDialogEndHm(String tag, String defaultValue) {
        TimePickerDialog.OnTimeSetListener listener = (view, hourOfDay, minute) -> {
            String hm = String.format(Locale.JAPAN, "%02d", hourOfDay) + ":" + String.format(Locale.JAPAN, "%02d", minute);
            driving_report_edit_txtDrivingEndHm.setText(hm);
        };
        DialogFragment newFragment = new TimePickerFragment(listener);
        Bundle args = new Bundle();
        args.putString("default", defaultValue);
        newFragment.setArguments(args);
        newFragment.show(getSupportFragmentManager(), tag);
    }

    public RealmLocalDataDrivingReport readRecord() {

        long recordCount = realm.where(RealmLocalDataDrivingReport.class)
                .equalTo("id", driving_report_id)
                .count();

        if (recordCount == 0) {
            return null;
        } else {
            return realm.where(RealmLocalDataDrivingReport.class)
                    .equalTo("id", driving_report_id)
                    .findFirst();
        }
    }

    public RealmResults<RealmLocalDataDrivingReportDetail> readDetail(Integer driving_report_id) {
        return realm.where(RealmLocalDataDrivingReportDetail.class)
                .equalTo("driving_report_id", driving_report_id)
                .findAll()
                .sort("driving_start_hm", Sort.ASCENDING)
                .sort("driving_end_hm", Sort.ASCENDING);
    }

    View.OnClickListener btnSaveClicked = v -> {

        if (SaveData()) {
            finish();
        }
    };

    View.OnClickListener btnDetailClicked = v -> {

        RealmLocalDataDrivingReport drivingReport = readRecord();
        if (drivingReport == null)
        {
            if (!SaveData()) {
                return;
            }
        }
        else
        {
            if (!drivingReport.getSendFlg().equals("1")) {
                if (!SaveData()) {
                    return;
                }
            }
        }

        Intent intent = new Intent(getApplication(), DrivingReportDetailActivity.class);
        intent.putExtra("id", driving_report_id);
        startActivity(intent);
    };

    View.OnClickListener btnSendClicked = v -> {

        RealmLocalDataDrivingReport drivingReport = readRecord();
        if (CheckData(true,drivingReport))
        {
            if (SaveData()) {
                errorCount = 0;
                exec_post();
            }
        }

    };

    /**
     * HTTPコネクションエラー
     */
    private void errorHttp() {
        runOnUiThread(() -> {
            errorCount += 1;

            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DrivingReportEditActivity.this);
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));

            if (errorCount < 3) {
                // ダイアログの設定
                alertDialog.setMessage(getString(R.string.TEXT_SEND_ERROR));

                // OK(肯定的な)ボタンの設定
                alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                    // OKボタン押下時の処理
                    exec_post();
                });
            } else {
                // ダイアログの設定
                alertDialog.setMessage(getString(R.string.TEXT_SEND_FINISH_ERROR));

                // OK(肯定的な)ボタンの設定
                alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                    // OKボタン押下時の処理
                });
            }

            alertDialog.show();
        });
    }

    // POST通信を実行（AsyncTaskによる非同期処理を使うバージョン）
    public void exec_post() {
        // 接続先
        String strHttpUrl = pref.getString(getString(R.string.PREF_KEY_HTTP_URL), "");
        String strVerifyHostname = pref.getString(getString(R.string.PREF_KEY_VERIFY_HOSTNAME), "");
        // 非同期タスクを定義
        @SuppressLint("HandlerLeak") HttpPostTask task = new HttpPostTask(this,
                strHttpUrl + getString(R.string.HTTP_WRITE_DRIVING_REPORT),

                // タスク完了時に呼ばれるUIのハンドラ
                new HttpPostHandler() {

                    @Override
                    public void onPostCompleted(String jsonResponse) {
                        // 受信結果
                        try {
                            JSONObject jsonObject = new JSONObject(jsonResponse);

                            String status = jsonObject.getString("status");

                            if ("true".equals(status)) {
                                // 成功の場合の処理
                                // dataObject から必要なデータを取得
                                JSONObject dataObject = jsonObject.getJSONObject("data");
                                JSONArray drivingReportIds = dataObject.getJSONArray("driving_report_id");

                                realm.beginTransaction();
                                for (int i = 0; i < drivingReportIds.length(); i++) {
                                    int update_driving_report_id = drivingReportIds.getInt(i);

                                    long recordCount = realm.where(RealmLocalDataDrivingReport.class)
                                            .equalTo("id", update_driving_report_id)
                                            .count();

                                    if (recordCount != 0) {
                                        RealmLocalDataDrivingReport drivingReport = realm.where(RealmLocalDataDrivingReport.class)
                                                .equalTo("id", update_driving_report_id)
                                                .findFirst();

                                        if (drivingReport != null) {
                                            drivingReport.setSendFlg("1");
                                            realm.insertOrUpdate(drivingReport);
                                        }
                                    }
                                }
                                realm.commitTransaction();

                                finish();

                            } else {
                                // エラーの場合の処理
                                // error を処理
                                String error = jsonObject.getString("error");
                                JSONObject errorObject = new JSONObject(error);
                                String message = errorObject.getString("message");

                                AlertDialog.Builder alertDialog = new AlertDialog.Builder(DrivingReportEditActivity.this);
                                alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));

                                // ダイアログの設定
                                alertDialog.setMessage(message);

                                // OK(肯定的な)ボタンの設定
                                alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                                    // OKボタン押下時の処理
                                });

                                alertDialog.show();
                            }
                        } catch (JSONException e) {
                            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DrivingReportEditActivity.this);
                            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));

                            // ダイアログの設定
                            alertDialog.setMessage(e.getMessage());

                            // OK(肯定的な)ボタンの設定
                            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                                // OKボタン押下時の処理
                            });

                            alertDialog.show();
                        }
                    }

                    @Override
                    public void onPostFailed(String response) {
                        errorHttp();
                    }
                });

        // パラメータセット
        task.setVerify_hostname(strVerifyHostname);
        task.setHttp_multipart(true);

        RealmLocalDataDrivingReport drivingReport = readRecord();

        if(drivingReport != null) {
            JSONObject jsonData = new JSONObject();

            try {
                // ヘッダをJSONに変換
                JSONObject headerJson = new JSONObject();
                headerJson.put("id", drivingReport.getId());
                headerJson.put("driver_code", drivingReport.getDriver_code());
                headerJson.put("car_number", drivingReport.getCar_number());
                headerJson.put("driving_start_ymd", drivingReport.getDriving_start_ymd());
                headerJson.put("driving_start_hm", drivingReport.getDriving_start_hm());
                headerJson.put("driving_end_ymd", drivingReport.getDriving_end_ymd());
                headerJson.put("driving_end_hm", drivingReport.getDriving_end_hm());
                headerJson.put("driving_start_km", drivingReport.getDriving_start_km());
                headerJson.put("driving_end_km", drivingReport.getDriving_end_km());
                headerJson.put("refueling_status", drivingReport.getRefueling_status());
                headerJson.put("abnormal_report", drivingReport.getAbnormal_report());
                headerJson.put("instruction", drivingReport.getInstruction());
                headerJson.put("free_title1", drivingReport.getFree_title1());
                headerJson.put("free_title2", drivingReport.getFree_title2());
                headerJson.put("free_title3", drivingReport.getFree_title3());
//202404 start
                headerJson.put("free_title4", drivingReport.getFree_title4());
                headerJson.put("free_title5", drivingReport.getFree_title5());
                headerJson.put("free_title6", drivingReport.getFree_title6());
                headerJson.put("free_title7", drivingReport.getFree_title7());
                headerJson.put("free_title8", drivingReport.getFree_title8());
//202404 finish
                headerJson.put("free_fld1", drivingReport.getFree_fld1());
                headerJson.put("free_fld2", drivingReport.getFree_fld2());
                headerJson.put("free_fld3", drivingReport.getFree_fld3());
//202404 start
                headerJson.put("free_fld4", drivingReport.getFree_fld4());
                headerJson.put("free_fld5", drivingReport.getFree_fld5());
                headerJson.put("free_fld6", drivingReport.getFree_fld6());
                headerJson.put("free_fld7", drivingReport.getFree_fld7());
                headerJson.put("free_fld8", drivingReport.getFree_fld8());

                headerJson.put("free_div1", drivingReport.getFree_div1());
                headerJson.put("free_div2", drivingReport.getFree_div2());
                headerJson.put("free_div3", drivingReport.getFree_div3());
                headerJson.put("free_div4", drivingReport.getFree_div4());
                headerJson.put("free_div5", drivingReport.getFree_div5());
                headerJson.put("free_div6", drivingReport.getFree_div6());
                headerJson.put("free_div7", drivingReport.getFree_div7());
                headerJson.put("free_div8", drivingReport.getFree_div8());

                headerJson.put("free_req1", drivingReport.getFree_req1());
                headerJson.put("free_req2", drivingReport.getFree_req2());
                headerJson.put("free_req3", drivingReport.getFree_req3());
                headerJson.put("free_req4", drivingReport.getFree_req4());
                headerJson.put("free_req5", drivingReport.getFree_req5());
                headerJson.put("free_req6", drivingReport.getFree_req6());
                headerJson.put("free_req7", drivingReport.getFree_req7());
                headerJson.put("free_req8", drivingReport.getFree_req8());
//202404 finish
                headerJson.put("send_flg", drivingReport.getSendFlg());

                RealmResults<RealmLocalDataDrivingReportDetail> drivingReportDetailList = readDetail(drivingReport.getId());

                // 明細をJSONに変換
                JSONArray detailsJsonArray = new JSONArray();
                for (RealmLocalDataDrivingReportDetail detail : drivingReportDetailList) {
                    JSONObject detailJson = new JSONObject();
                    detailJson.put("id", detail.getId());
                    detailJson.put("driving_report_id", detail.getDriving_report_id());
                    detailJson.put("destination", detail.getDestination());
                    detailJson.put("driving_start_hm", detail.getDriving_start_hm());
                    detailJson.put("driving_start_km", detail.getDriving_start_km());
                    detailJson.put("driving_end_hm", detail.getDriving_end_hm());
                    detailJson.put("driving_end_km", detail.getDriving_end_km());
                    detailJson.put("cargo_weight", detail.getCargo_weight());
                    detailJson.put("cargo_status", detail.getCargo_status());
                    detailJson.put("note", detail.getNote());
                    detailsJsonArray.put(detailJson);
                }

                headerJson.put("detail", detailsJsonArray);

                jsonData.put("0", headerJson);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            task.addPostParam(getString(R.string.HTTP_PARAM_JSON_DATA), jsonData.toString());

            // タスクを開始
            task.execute();
        }
    }

    View.OnClickListener btnDeleteClicked = v -> {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(DrivingReportEditActivity.this);

        // ダイアログの設定
        alertDialog.setTitle(getString(R.string.ALERT_TITLE_CONFIRM));
        alertDialog.setMessage(getString(R.string.TEXT_QUESTION_DELETE));

        // OK(肯定的な)ボタンの設定
        alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
            // OKボタン押下時の処理
            if (DeleteData()) {
                finish();
            }
        });

        alertDialog.setNegativeButton(getString(R.string.ALERT_BTN_CANCEL), null);

        alertDialog.show();
    };

    private int getByteCount(String str) {
        if (str == null || str.isEmpty()) {
            return 0;
        }
        // 文字列をUTF-8でエンコードしてバイト数を取得
        byte[] utf8Bytes = str.getBytes(StandardCharsets.UTF_8);
        return utf8Bytes.length;
    }

    private boolean isValidDate(String inputDate) {
        // 日付として有効かどうか確認するためにパースを試みる
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.JAPAN);
            sdf.parse(inputDate);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidTime(String inputTime) {
        // 日付として有効かどうか確認するためにパースを試みる
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.JAPAN);
            sdf.parse(inputTime);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isNumeric(String inputValue) {
        // 日付として有効かどうか確認するためにパースを試みる
        try {
            Integer.parseInt(inputValue);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean CheckData(Boolean CheckControl, RealmLocalDataDrivingReport drivingReport)
    {
        String errorMessage = "";

        if (String.valueOf(driving_report_edit_txtDriverCode.getText()).equals(""))
        {
            errorMessage = getString(R.string.TEXT_ERROR_DRIVER_CODE);
        }
        else if (String.valueOf(driving_report_edit_txtCarNumber.getText()).equals(""))
        {
            errorMessage = getString(R.string.TEXT_ERROR_CAR_NUMBER);
        }
        else if (String.valueOf(driving_report_edit_txtDrivingStartYmd.getText()).equals(""))
        {
            errorMessage = getString(R.string.TEXT_ERROR_START_YMD);
        }
        else if (String.valueOf(driving_report_edit_txtDrivingStartHm.getText()).equals(""))
        {
            errorMessage = getString(R.string.TEXT_ERROR_START_HM);
        }

        if(CheckControl) {
            if (getByteCount(String.valueOf(driving_report_edit_txtDriverCode.getText())) > 50) {
                errorMessage = getString(R.string.TEXT_ERROR_DRIVER_CODE_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtCarNumber.getText())) > 50) {
                errorMessage = getString(R.string.TEXT_ERROR_CAR_NUMBER_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtRefuelingStatus.getText())) > 100) {
                errorMessage = getString(R.string.TEXT_ERROR_REFUELINGSTATUS_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtAbnormalReport.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_ABNORMALREPORT_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtInstruction.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_INSTRUCTION_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld1.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT1_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld2.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT2_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld3.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT3_MAX_LENGTH);
            }
//202404 start
            else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld4.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT4_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld5.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT5_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld6.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT6_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld7.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT7_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtFreeFld8.getText())) > 255) {
                errorMessage = getString(R.string.TEXT_ERROR_FREETEXT8_MAX_LENGTH);
            }
//202404 finish
            else if (getByteCount(String.valueOf(driving_report_edit_txtDrivingStartKm.getText())) > 8) {
                errorMessage = getString(R.string.TEXT_ERROR_START_KM_MAX_LENGTH);
            } else if (getByteCount(String.valueOf(driving_report_edit_txtDrivingEndKm.getText())) > 8) {
                errorMessage = getString(R.string.TEXT_ERROR_END_KM_MAX_LENGTH);
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingStartYmd.getText()).equals("")) {
                    if (!isValidDate(String.valueOf(driving_report_edit_txtDrivingStartYmd.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_START_YMD_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingStartHm.getText()).equals("")) {
                    if (!isValidTime(String.valueOf(driving_report_edit_txtDrivingStartHm.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_START_HM_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingEndYmd.getText()).equals("")) {
                    if (!isValidDate(String.valueOf(driving_report_edit_txtDrivingEndYmd.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_END_YMD_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingEndHm.getText()).equals("")) {
                    if (!isValidTime(String.valueOf(driving_report_edit_txtDrivingEndHm.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_END_HM_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingStartKm.getText()).equals("")) {
                    if (!isNumeric(String.valueOf(driving_report_edit_txtDrivingStartKm.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_START_KM_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!String.valueOf(driving_report_edit_txtDrivingEndKm.getText()).equals("")) {
                    if (!isNumeric(String.valueOf(driving_report_edit_txtDrivingEndKm.getText()))) {
                        errorMessage = getString(R.string.TEXT_ERROR_END_KM_INVALID);
                    }
                }
            }

            String st = String.valueOf(driving_report_edit_txtDrivingStartYmd.getText());
            String ed = String.valueOf(driving_report_edit_txtDrivingEndYmd.getText());
            if (!st.equals("") && !ed.equals("")) {
                st = st.replace(" ", "0");
                st = st.replace("/", "");
                ed = ed.replace(" ", "0");
                ed = ed.replace("/", "");
                if (errorMessage.equals("")) {
                    if (Integer.parseInt(ed) < Integer.parseInt(st)) {
                        errorMessage = getString(R.string.TEXT_ERROR_YMD_INVALID);
                    }
                }
            }

            if (errorMessage.equals("")) {
                if (!st.equals("") && !ed.equals("")) {
                    if (Integer.parseInt(ed) == Integer.parseInt(st)) {
                        st = String.valueOf(driving_report_edit_txtDrivingStartHm.getText());
                        ed = String.valueOf(driving_report_edit_txtDrivingEndHm.getText());
                        if (!st.equals("") && !ed.equals("")) {
                            st = st.replace(" ", "0");
                            st = st.replace(":", "");
                            ed = ed.replace(" ", "0");
                            ed = ed.replace(":", "");
                            if (Integer.parseInt(ed) < Integer.parseInt(st)) {
                                errorMessage = getString(R.string.TEXT_ERROR_HM_INVALID);
                            }
                        }
                    }
                }
            }

            if (errorMessage.equals("")) {
                st = String.valueOf(driving_report_edit_txtDrivingStartKm.getText());
                ed = String.valueOf(driving_report_edit_txtDrivingEndKm.getText());
                if (!st.equals("") && !ed.equals("")) {
                    if (Integer.parseInt(ed) < Integer.parseInt(st)) {
                        errorMessage = getString(R.string.TEXT_ERROR_KM_INVALID);
                    }
                }
            }
//2020404 start
            String title = "";
            String req = "";
            String div = "";
            if (drivingReport == null) {
                title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE1), "");
                req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE1), "0");
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION1), "0");
            } else {
                title = drivingReport.getFree_title1();
                req = drivingReport.getFree_req1();
                div = drivingReport.getFree_div1();
            }
            if (errorMessage.equals("")) {
                if (!title.equals("") && req.equals("1") ) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld1.getText())) == 0) ||
                        (div.equals("1") && !driving_report_edit_chkFreeFld1.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE1), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE2), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE2), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION2), "0");
                } else {
                    title = drivingReport.getFree_title2();
                    req = drivingReport.getFree_req2();
                    div = drivingReport.getFree_div2();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld2.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld2.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE2), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE3), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE3), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION3), "0");
                } else {
                    title = drivingReport.getFree_title3();
                    req = drivingReport.getFree_req3();
                    div = drivingReport.getFree_div3();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld3.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld3.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE3), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE4), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE4), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION4), "0");
                } else {
                    title = drivingReport.getFree_title4();
                    req = drivingReport.getFree_req4();
                    div = drivingReport.getFree_div4();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld4.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld4.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE4), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE5), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE5), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION5), "0");
                } else {
                    title = drivingReport.getFree_title5();
                    req = drivingReport.getFree_req5();
                    div = drivingReport.getFree_div5();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld5.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld5.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE5), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE6), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE6), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION6), "0");
                } else {
                    title = drivingReport.getFree_title6();
                    req = drivingReport.getFree_req6();
                    div = drivingReport.getFree_div6();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld6.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld6.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE6), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE7), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE7), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION7), "0");
                } else {
                    title = drivingReport.getFree_title7();
                    req = drivingReport.getFree_req7();
                    div = drivingReport.getFree_div7();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld7.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld7.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE7), "") + "を入力してください";
                    }
                }
            }
            if (errorMessage.equals("")) {
                if (drivingReport == null) {
                    title = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE8), "");
                    req = pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE8), "0");
                    div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION8), "0");
                } else {
                    title = drivingReport.getFree_title8();
                    req = drivingReport.getFree_req8();
                    div = drivingReport.getFree_div8();
                }
                if (!title.equals("") && req.equals("1")) {
                    if ((div.equals("0") && getByteCount(String.valueOf(driving_report_edit_txtFreeFld8.getText())) == 0) ||
                            (div.equals("1") && !driving_report_edit_chkFreeFld8.isChecked()))
                    {
                        errorMessage = pref.getString(getString(R.string.PREF_KEY_FREE_TITLE8), "") + "を入力してください";
                    }
                }
            }
        }
//2020404 finish

        if (!errorMessage.equals("")) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DrivingReportEditActivity.this);
            alertDialog.setTitle(getString(R.string.ALERT_TITLE_ERROR));

            // ダイアログの設定
            alertDialog.setMessage(errorMessage);

            // OK(肯定的な)ボタンの設定
            alertDialog.setPositiveButton(getString(R.string.ALERT_BTN_OK), (dialog, which) -> {
                // OKボタン押下時の処理
            });

            alertDialog.show();

            return false;
        }
        else {
            return true;
        }
    }

    private boolean SaveData() {

        RealmLocalDataDrivingReport drivingReport = readRecord();

        if (!CheckData(false,drivingReport))
        {
            return  false;
        }

        realm.beginTransaction();
        try {

            boolean newrecord = false; //新規フラグ
            if (drivingReport == null) {
                // 初期化
                newrecord = true;
                int nextId = 1;
                // userIdの最大値を取得
                Number maxId = realm.where(RealmLocalDataDrivingReport.class).max("id");
                // 1度もデータが作成されていない場合はNULLが返ってくるため、NULLチェックをする
                if (maxId != null) {
                    nextId = maxId.intValue() + 1;
                }
                driving_report_id = nextId;
                drivingReport = realm.createObject(RealmLocalDataDrivingReport.class, driving_report_id);
            }

            // 値セット
            pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
            drivingReport.setCompany_code(pref.getString(getString(R.string.PREF_KEY_COMPANY), ""));
            drivingReport.setDriver_code(String.valueOf(driving_report_edit_txtDriverCode.getText()));
            drivingReport.setCar_number(String.valueOf(driving_report_edit_txtCarNumber.getText()));
            String strDrivingStartYmd = String.valueOf(driving_report_edit_txtDrivingStartYmd.getText()).replaceAll("/", "");
            drivingReport.setDriving_start_ymd(strDrivingStartYmd);
            String strDrivingStartHm = String.valueOf(driving_report_edit_txtDrivingStartHm.getText()).replaceAll(":", "");
            drivingReport.setDriving_start_hm(strDrivingStartHm);
            String strDrivingEndYmd = String.valueOf(driving_report_edit_txtDrivingEndYmd.getText()).replaceAll("/", "");
            drivingReport.setDriving_end_ymd(strDrivingEndYmd);
            String strDrivingEndHm = String.valueOf(driving_report_edit_txtDrivingEndHm.getText()).replaceAll(":", "");
            drivingReport.setDriving_end_hm(strDrivingEndHm);
            String strDrivingStartKm = String.valueOf(driving_report_edit_txtDrivingStartKm.getText()).replaceAll(",", "");
            if (strDrivingStartKm.isEmpty()) {
                drivingReport.setDriving_start_km(0D);
            } else {
                drivingReport.setDriving_start_km(Double.valueOf(strDrivingStartKm));
            }
            String strDrivingEndKm = String.valueOf(driving_report_edit_txtDrivingEndKm.getText()).replaceAll(",", "");
            if (strDrivingEndKm.isEmpty()) {
                drivingReport.setDriving_end_km(0D);
            } else {
                drivingReport.setDriving_end_km(Double.valueOf(strDrivingEndKm));
            }
            drivingReport.setRefueling_status(String.valueOf(driving_report_edit_txtRefuelingStatus.getText()));
            drivingReport.setAbnormal_report(String.valueOf(driving_report_edit_txtAbnormalReport.getText()));
            drivingReport.setInstruction(String.valueOf(driving_report_edit_txtInstruction.getText()));
            drivingReport.setSendFlg("0");
            drivingReport.setFree_title1(String.valueOf(driving_report_edit_lblFreeTitle1.getText()));
            drivingReport.setFree_title2(String.valueOf(driving_report_edit_lblFreeTitle2.getText()));
            drivingReport.setFree_title3(String.valueOf(driving_report_edit_lblFreeTitle3.getText()));

//202404 start
            drivingReport.setFree_title4(String.valueOf(driving_report_edit_lblFreeTitle4.getText()));
            drivingReport.setFree_title5(String.valueOf(driving_report_edit_lblFreeTitle5.getText()));
            drivingReport.setFree_title6(String.valueOf(driving_report_edit_lblFreeTitle6.getText()));
            drivingReport.setFree_title7(String.valueOf(driving_report_edit_lblFreeTitle7.getText()));
            drivingReport.setFree_title8(String.valueOf(driving_report_edit_lblFreeTitle8.getText()));

            String div = "";
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION1), "0");
            } else {
                div = drivingReport.getFree_div1();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld1(String.valueOf(driving_report_edit_txtFreeFld1.getText()));
            } else {
                if (driving_report_edit_chkFreeFld1.isChecked()) {
                    drivingReport.setFree_fld1("1");
                } else {
                    drivingReport.setFree_fld1("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION2), "0");
            } else {
                div = drivingReport.getFree_div2();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld2(String.valueOf(driving_report_edit_txtFreeFld2.getText()));
            } else {
                if (driving_report_edit_chkFreeFld2.isChecked()) {
                    drivingReport.setFree_fld2("1");
                } else {
                    drivingReport.setFree_fld2("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION3), "0");
            } else {
                div = drivingReport.getFree_div3();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld3(String.valueOf(driving_report_edit_txtFreeFld3.getText()));
            } else {
                if (driving_report_edit_chkFreeFld3.isChecked()) {
                    drivingReport.setFree_fld3("1");
                } else {
                    drivingReport.setFree_fld3("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION4), "0");
            } else {
                div = drivingReport.getFree_div4();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld4(String.valueOf(driving_report_edit_txtFreeFld4.getText()));
            } else {
                if (driving_report_edit_chkFreeFld4.isChecked()) {
                    drivingReport.setFree_fld4("1");
                } else {
                    drivingReport.setFree_fld4("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION5), "0");
            } else {
                div = drivingReport.getFree_div5();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld5(String.valueOf(driving_report_edit_txtFreeFld5.getText()));
            } else {
                if (driving_report_edit_chkFreeFld5.isChecked()) {
                    drivingReport.setFree_fld5("1");
                } else {
                    drivingReport.setFree_fld5("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION6), "0");
            } else {
                div = drivingReport.getFree_div6();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld6(String.valueOf(driving_report_edit_txtFreeFld6.getText()));
            } else {
                if (driving_report_edit_chkFreeFld6.isChecked()) {
                    drivingReport.setFree_fld6("1");
                } else {
                    drivingReport.setFree_fld6("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION7), "0");
            } else {
                div = drivingReport.getFree_div7();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld7(String.valueOf(driving_report_edit_txtFreeFld7.getText()));
            } else {
                if (driving_report_edit_chkFreeFld7.isChecked()) {
                    drivingReport.setFree_fld7("1");
                } else {
                    drivingReport.setFree_fld7("0");
                }
            }
            if (newrecord) {
                div = pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION8), "0");
            } else {
                div = drivingReport.getFree_div8();
            }
            if (div.equals("0")) {
                drivingReport.setFree_fld8(String.valueOf(driving_report_edit_txtFreeFld8.getText()));
            } else {
                if (driving_report_edit_chkFreeFld8.isChecked()) {
                    drivingReport.setFree_fld8("1");
                } else {
                    drivingReport.setFree_fld8("0");
                }
            }

            if (newrecord) {
                pref = getSharedPreferences(getString(R.string.PREF_GLOBAL), Activity.MODE_PRIVATE);
                drivingReport.setFree_div1(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION1), "0"));
                drivingReport.setFree_div2(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION2), "0"));
                drivingReport.setFree_div3(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION3), "0"));
                drivingReport.setFree_div4(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION4), "0"));
                drivingReport.setFree_div5(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION5), "0"));
                drivingReport.setFree_div6(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION6), "0"));
                drivingReport.setFree_div7(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION7), "0"));
                drivingReport.setFree_div8(pref.getString(getString(R.string.PREF_KEY_FREE_DIVISION8), "0"));

                drivingReport.setFree_req1(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE1), "0"));
                drivingReport.setFree_req2(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE2), "0"));
                drivingReport.setFree_req3(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE3), "0"));
                drivingReport.setFree_req4(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE4), "0"));
                drivingReport.setFree_req5(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE5), "0"));
                drivingReport.setFree_req6(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE6), "0"));
                drivingReport.setFree_req7(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE7), "0"));
                drivingReport.setFree_req8(pref.getString(getString(R.string.PREF_KEY_FREE_REQUIRE8), "0"));
            } else {

            }
//202404 finish
            realm.insertOrUpdate(drivingReport);
            realm.commitTransaction();
        } catch(Exception exc) {
            realm.cancelTransaction();
        }
        return true;
    }

    private boolean DeleteData() {
        realm.beginTransaction();
        RealmLocalDataDrivingReport drivingReport = readRecord();

        RealmResults<RealmLocalDataDrivingReportDetail> list = realm.where(RealmLocalDataDrivingReportDetail.class)
                .equalTo("driving_report_id", drivingReport.getId())
                .findAll();
        list.deleteAllFromRealm();

        drivingReport.deleteFromRealm();
        realm.commitTransaction();
        return true;
    }
}