package co.jp.dreamteam.bactrackbydreamteam2;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class RealmLocalDataDrivingReport extends RealmObject {
    @PrimaryKey
    private Integer id;
    private String company_code = "";
    private String driver_code = "";
    private String car_number = "";
    private String driving_start_ymd = "";
    private String driving_start_hm = "";
    private String driving_end_ymd = "";
    private String driving_end_hm = "";
    private Double driving_start_km = 0.D;
    private Double driving_end_km = 0.D;
    private String refueling_status = "";
    private String abnormal_report = "";
    private String instruction = "";
    private String free_fld1 = "";
    private String free_fld2 = "";
    private String free_fld3 = "";
    private String free_fld4 = "";
    private String free_fld5 = "";
    private String free_fld6 = "";
    private String free_fld7 = "";
    private String free_fld8 = "";
    private String free_title1 = "";
    private String free_title2 = "";
    private String free_title3 = "";
    private String free_title4 = "";
    private String free_title5 = "";
    private String free_title6 = "";
    private String free_title7 = "";
    private String free_title8 = "";
    private String free_div1 = "0";
    private String free_div2 = "0";
    private String free_div3 = "0";
    private String free_div4 = "0";
    private String free_div5 = "0";
    private String free_div6 = "0";
    private String free_div7 = "0";
    private String free_div8 = "0";
    private String free_req1 = "0";
    private String free_req2 = "0";
    private String free_req3 = "0";
    private String free_req4 = "0";
    private String free_req5 = "0";
    private String free_req6 = "0";
    private String free_req7 = "0";
    private String free_req8 = "0";
    private String send_flg = "0";

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCompany_code() {
        return company_code;
    }

    public void setCompany_code(String company_code) {
        this.company_code = company_code;
    }

    public String getDriver_code() {
        return driver_code;
    }

    public void setDriver_code(String driver_code) {
        this.driver_code = driver_code;
    }

    public String getCar_number() {
        return car_number;
    }

    public void setCar_number(String car_number) {
        this.car_number = car_number;
    }

    public String getDriving_start_ymd() {
        return driving_start_ymd;
    }

    public void setDriving_start_ymd(String driving_start_ymd) {
        this.driving_start_ymd = driving_start_ymd;
    }

    public String getDriving_start_hm() {
        return driving_start_hm;
    }

    public void setDriving_start_hm(String driving_start_hm) {
        this.driving_start_hm = driving_start_hm;
    }

    public String getDriving_end_ymd() {
        return driving_end_ymd;
    }

    public void setDriving_end_ymd(String driving_end_ymd) {
        this.driving_end_ymd = driving_end_ymd;
    }

    public String getDriving_end_hm() {
        return driving_end_hm;
    }

    public void setDriving_end_hm(String driving_end_hm) {
        this.driving_end_hm = driving_end_hm;
    }

    public Double getDriving_start_km() {
        return driving_start_km;
    }

    public void setDriving_start_km(Double driving_start_km) {
        this.driving_start_km = driving_start_km;
    }

    public Double getDriving_end_km() {
        return driving_end_km;
    }

    public void setDriving_end_km(Double driving_end_km) {
        this.driving_end_km = driving_end_km;
    }

    public String getRefueling_status() {
        return refueling_status;
    }

    public void setRefueling_status(String refueling_status) {
        this.refueling_status = refueling_status;
    }

    public String getAbnormal_report() {
        return abnormal_report;
    }

    public void setAbnormal_report(String abnormal_report) {
        this.abnormal_report = abnormal_report;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public String getFree_fld1() {
        return free_fld1;
    }

    public void setFree_fld1(String free_fld1) {
        this.free_fld1 = free_fld1;
    }

    public String getFree_fld2() {
        return free_fld2;
    }

    public void setFree_fld2(String free_fld2) {
        this.free_fld2 = free_fld2;
    }

    public String getFree_fld3() {
        return free_fld3;
    }

    public void setFree_fld3(String free_fld3) {
        this.free_fld3 = free_fld3;
    }

    public String getFree_title1() {
        return free_title1;
    }

    public void setFree_title1(String free_title1) {
        this.free_title1 = free_title1;
    }

    public String getFree_title2() {
        return free_title2;
    }

    public void setFree_title2(String free_title2) {
        this.free_title2 = free_title2;
    }

    public String getFree_title3() {
        return free_title3;
    }

    public void setFree_title3(String free_title3) {
        this.free_title3 = free_title3;
    }

    public String getFree_fld4() {
        return free_fld4;
    }

    public String getFree_fld5() {
        return free_fld5;
    }

    public void setFree_fld5(String free_fld5) {
        this.free_fld5 = free_fld5;
    }

    public String getFree_fld6() {
        return free_fld6;
    }

    public void setFree_fld6(String free_fld6) {
        this.free_fld6 = free_fld6;
    }

    public String getFree_fld7() {
        return free_fld7;
    }

    public void setFree_fld7(String free_fld7) {
        this.free_fld7 = free_fld7;
    }

    public String getFree_fld8() {
        return free_fld8;
    }

    public void setFree_fld8(String free_fld8) {
        this.free_fld8 = free_fld8;
    }

    public String getFree_title4() {
        return free_title4;
    }

    public void setFree_title4(String free_title4) {
        this.free_title4 = free_title4;
    }

    public String getFree_title5() {
        return free_title5;
    }

    public void setFree_title5(String free_title5) {
        this.free_title5 = free_title5;
    }

    public String getFree_title6() {
        return free_title6;
    }

    public void setFree_title6(String free_title6) {
        this.free_title6 = free_title6;
    }

    public String getFree_title7() {
        return free_title7;
    }

    public void setFree_title7(String free_title7) {
        this.free_title7 = free_title7;
    }

    public String getFree_title8() {
        return free_title8;
    }

    public void setFree_title8(String free_title8) {
        this.free_title8 = free_title8;
    }

    public String getFree_div1() {
        return free_div1;
    }

    public void setFree_div1(String free_div1) {
        this.free_div1 = free_div1;
    }

    public String getFree_div2() {
        return free_div2;
    }

    public void setFree_div2(String free_div2) {
        this.free_div2 = free_div2;
    }

    public String getFree_div3() {
        return free_div3;
    }

    public void setFree_div3(String free_div3) {
        this.free_div3 = free_div3;
    }

    public String getFree_div4() {
        return free_div4;
    }

    public void setFree_div4(String free_div4) {
        this.free_div4 = free_div4;
    }

    public String getFree_div5() {
        return free_div5;
    }

    public void setFree_div5(String free_div5) {
        this.free_div5 = free_div5;
    }

    public String getFree_div6() {
        return free_div6;
    }

    public void setFree_div6(String free_div6) {
        this.free_div6 = free_div6;
    }

    public String getFree_div7() {
        return free_div7;
    }

    public void setFree_div7(String free_div7) {
        this.free_div7 = free_div7;
    }

    public String getFree_div8() {
        return free_div8;
    }

    public void setFree_div8(String free_div8) {
        this.free_div8 = free_div8;
    }

    public String getFree_req1() {
        return free_req1;
    }

    public void setFree_req1(String free_req1) {
        this.free_req1 = free_req1;
    }

    public String getFree_req2() {
        return free_req2;
    }

    public void setFree_req2(String free_req2) {
        this.free_req2 = free_req2;
    }

    public String getFree_req3() {
        return free_req3;
    }

    public void setFree_req3(String free_req3) {
        this.free_req3 = free_req3;
    }

    public String getFree_req4() {
        return free_req4;
    }

    public void setFree_req4(String free_req4) {
        this.free_req4 = free_req4;
    }

    public String getFree_req5() {
        return free_req5;
    }

    public void setFree_req5(String free_req5) {
        this.free_req5 = free_req5;
    }

    public String getFree_req6() {
        return free_req6;
    }

    public void setFree_req6(String free_req6) {
        this.free_req6 = free_req6;
    }

    public String getFree_req7() {
        return free_req7;
    }

    public void setFree_req7(String free_req7) {
        this.free_req7 = free_req7;
    }

    public String getFree_req8() {
        return free_req8;
    }

    public void setFree_req8(String free_req8) {
        this.free_req8 = free_req8;
    }

    public void setFree_fld4(String free_fld4) {
        this.free_fld4 = free_fld4;
    }

    public String getSendFlg() {
        return send_flg;
    }

    public void setSendFlg(String send_flg) {
        this.send_flg = send_flg;
    }

}
