package co.jp.dreamteam.bactrackbydreamteam2;

import io.realm.DynamicRealm;
import io.realm.FieldAttribute;
import io.realm.RealmMigration;
import io.realm.RealmObjectSchema;
import io.realm.RealmSchema;

public class RealmLocalMigration implements RealmMigration {
    @Override
    public void migrate(DynamicRealm realm, long oldVersion, long newVersion) {
        RealmSchema schema = realm.getSchema();
        RealmObjectSchema obj;

        if (oldVersion == 0)
        {
            if (!schema.contains("RealmLocalDataAlcoholResult"))
            {
                schema.create("RealmLocalDataAlcoholResult");
            }
            obj = schema.get("RealmLocalDataAlcoholResult");
            if (obj != null)
            {
                if (!obj.hasField("id")) {
                    obj.addField("id", long.class, FieldAttribute.PRIMARY_KEY);
                }
                if (!obj.hasField("company_code")) {
                    obj.addField("company_code", String.class);
                }
                if (!obj.hasField("inspection_time")) {
                    obj.addField("inspection_time", String.class);
                }
                if (!obj.hasField("inspection_ymd")) {
                    obj.addField("inspection_ymd", String.class);
                }
                if (!obj.hasField("inspection_hm")) {
                    obj.addField("inspection_hm", String.class);
                }
                if (!obj.hasField("driver_code")) {
                    obj.addField("driver_code", String.class);
                }
                if (!obj.hasField("car_number")) {
                    obj.addField("car_number", String.class);
                }
                if (!obj.hasField("location_name")) {
                    obj.addField("location_name", String.class);
                }
                if (!obj.hasField("location_lat")) {
                    obj.addField("location_lat", String.class);
                }
                if (!obj.hasField("location_long")) {
                    obj.addField("location_long", String.class);
                }
                if (!obj.hasField("driving_div")) {
                    obj.addField("driving_div", String.class);
                }
                if (!obj.hasField("alcohol_value")) {
                    obj.addField("alcohol_value", String.class);
                }
                if (!obj.hasField("blood_alcohol_value")) {
                    obj.addField("blood_alcohol_value", String.class);
                }
                if (!obj.hasField("breath_alcohol_value")) {
                    obj.addField("breath_alcohol_value", String.class);
                }
                if (!obj.hasField("photo_file")) {
                    obj.addField("photo_file", String.class);
                }
                if (!obj.hasField("backtrack_id")) {
                    obj.addField("backtrack_id", String.class);
                }
                if (!obj.hasField("use_number")) {
                    obj.addField("use_number", String.class);
                }
                if (!obj.hasField("send_flg")) {
                    obj.addField("send_flg", String.class);
                }
            }

            if (!schema.contains("RealmLocalDataDrivingReport")) {
                schema.create("RealmLocalDataDrivingReport");
            }
            obj = schema.get("RealmLocalDataDrivingReport");
            if (obj != null) {
                if (!obj.hasField("id")) {
                    obj.addField("id", Integer.class, FieldAttribute.PRIMARY_KEY);
                }
                if (!obj.hasField("company_code")) {
                    obj.addField("company_code", String.class);
                }
                if (!obj.hasField("driver_code")) {
                    obj.addField("driver_code", String.class);
                }
                if (!obj.hasField("car_number")) {
                    obj.addField("car_number", String.class);
                }
                if (!obj.hasField("driving_start_ymd")) {
                    obj.addField("driving_start_ymd", String.class);
                }
                if (!obj.hasField("driving_start_hm")) {
                    obj.addField("driving_start_hm", String.class);
                }
                if (!obj.hasField("driving_end_ymd")) {
                    obj.addField("driving_end_ymd", String.class);
                }
                if (!obj.hasField("driving_end_hm")) {
                    obj.addField("driving_end_hm", String.class);
                }
                if (!obj.hasField("driving_start_km")) {
                    obj.addField("driving_start_km", Double.class);
                }
                if (!obj.hasField("driving_end_km")) {
                    obj.addField("driving_end_km", Double.class);
                }
                if (!obj.hasField("refueling_status")) {
                    obj.addField("refueling_status", String.class);
                }
                if (!obj.hasField("abnormal_report")) {
                    obj.addField("abnormal_report", String.class);
                }
                if (!obj.hasField("instruction")) {
                    obj.addField("instruction", String.class);
                }
                if (!obj.hasField("free_fld1")) {
                    obj.addField("free_fld1", String.class);
                }
                if (!obj.hasField("free_fld2")) {
                    obj.addField("free_fld2", String.class);
                }
                if (!obj.hasField("free_fld3")) {
                    obj.addField("free_fld3", String.class);
                }
                if (!obj.hasField("free_fld4")) {
                    obj.addField("free_fld4", String.class);
                }
                if (!obj.hasField("free_fld5")) {
                    obj.addField("free_fld5", String.class);
                }
                if (!obj.hasField("free_fld6")) {
                    obj.addField("free_fld6", String.class);
                }
                if (!obj.hasField("free_fld7")) {
                    obj.addField("free_fld7", String.class);
                }
                if (!obj.hasField("free_fld8")) {
                    obj.addField("free_fld8", String.class);
                }
                if (!obj.hasField("free_title1")) {
                    obj.addField("free_title1", String.class);
                }
                if (!obj.hasField("free_title2")) {
                    obj.addField("free_title2", String.class);
                }
                if (!obj.hasField("free_title3")) {
                    obj.addField("free_title3", String.class);
                }
                if (!obj.hasField("free_title4")) {
                    obj.addField("free_title4", String.class);
                }
                if (!obj.hasField("free_title5")) {
                    obj.addField("free_title5", String.class);
                }
                if (!obj.hasField("free_title6")) {
                    obj.addField("free_title6", String.class);
                }
                if (!obj.hasField("free_title7")) {
                    obj.addField("free_title7", String.class);
                }
                if (!obj.hasField("free_title8")) {
                    obj.addField("free_title8", String.class);
                }
                if (!obj.hasField("free_div1")) {
                    obj.addField("free_div1", String.class);
                }
                if (!obj.hasField("free_div2")) {
                    obj.addField("free_div2", String.class);
                }
                if (!obj.hasField("free_div3")) {
                    obj.addField("free_div3", String.class);
                }
                if (!obj.hasField("free_div4")) {
                    obj.addField("free_div4", String.class);
                }
                if (!obj.hasField("free_div5")) {
                    obj.addField("free_div5", String.class);
                }
                if (!obj.hasField("free_div6")) {
                    obj.addField("free_div6", String.class);
                }
                if (!obj.hasField("free_div7")) {
                    obj.addField("free_div7", String.class);
                }
                if (!obj.hasField("free_div8")) {
                    obj.addField("free_div8", String.class);
                }
                if (!obj.hasField("free_req1")) {
                    obj.addField("free_req1", String.class);
                }
                if (!obj.hasField("free_req2")) {
                    obj.addField("free_req2", String.class);
                }
                if (!obj.hasField("free_req3")) {
                    obj.addField("free_req3", String.class);
                }
                if (!obj.hasField("free_req4")) {
                    obj.addField("free_req4", String.class);
                }
                if (!obj.hasField("free_req5")) {
                    obj.addField("free_req5", String.class);
                }
                if (!obj.hasField("free_req6")) {
                    obj.addField("free_req6", String.class);
                }
                if (!obj.hasField("free_req7")) {
                    obj.addField("free_req7", String.class);
                }
                if (!obj.hasField("free_req8")) {
                    obj.addField("free_req8", String.class);
                }
                if (!obj.hasField("send_flg")) {
                    obj.addField("send_flg", String.class);
                }
            }

            if (!schema.contains("RealmLocalDataDrivingReportDestination")) {
                schema.create("RealmLocalDataDrivingReportDestination");
            }
            obj = schema.get("RealmLocalDataDrivingReportDestination");
            if (obj != null) {
                if (!obj.hasField("id")) {
                    obj.addField("id", Integer.class, FieldAttribute.PRIMARY_KEY);
                }
                if (!obj.hasField("destination")) {
                    obj.addField("destination", String.class);
                }
                if (!obj.hasField("company_code")) {
                    obj.addField("company_code", String.class);
                }
            }

            if (!schema.contains("RealmLocalDataDrivingReportDetail")) {
                schema.create("RealmLocalDataDrivingReportDetail");
            }
            obj = schema.get("RealmLocalDataDrivingReportDetail");
            if (obj != null) {
                if (!obj.hasField("id")) {
                    obj.addField("id", Integer.class, FieldAttribute.PRIMARY_KEY);
                }
                if (!obj.hasField("driving_report_id")) {
                    obj.addField("driving_report_id", String.class);
                }
                if (!obj.hasField("destination")) {
                    obj.addField("destination", String.class);
                }
                if (!obj.hasField("driving_start_hm")) {
                    obj.addField("driving_start_hm", String.class);
                }
                if (!obj.hasField("driving_start_km")) {
                    obj.addField("driving_start_km", Double.class);
                }
                if (!obj.hasField("driving_end_hm")) {
                    obj.addField("driving_end_hm", String.class);
                }
                if (!obj.hasField("driving_end_km")) {
                    obj.addField("driving_end_km", Double.class);
                }
                if (!obj.hasField("cargo_weight")) {
                    obj.addField("cargo_weight", String.class);
                }
                if (!obj.hasField("cargo_status")) {
                    obj.addField("cargo_status", String.class);
                }
                if (!obj.hasField("note")) {
                    obj.addField("note", String.class);
                }
            }

            oldVersion++;
        }

        if (oldVersion == 1)
        {
            oldVersion++;
        }
    }
}