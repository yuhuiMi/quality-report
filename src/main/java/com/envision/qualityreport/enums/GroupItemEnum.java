package com.envision.qualityreport.enums;

import lombok.Getter;

/**
 * GroupItemEnum
 *
 * @author yangkang
 * @date 2019/7/22
 */
@Getter
public enum GroupItemEnum {
    DAY("日",
        "strftime('%Y-%m-%d', t1.occur_time) time",
        "DATE_FORMAT(t1.occur_time,'%Y-%m-%d') time",
        "time",
        "time"),
    MONTH("月",
        "strftime('%Y-%m', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y-%m') time",
        "time",
        "time"),
    YEAR("年",
        "strftime('%Y', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y') time",
        "time",
        "time"),
    FAC_NAME("风场",
        "t2.fac_name fac_name,t2.fac_alias orderAlias",
        "t2.fac_name fac_name,t2.fac_alias orderAlias",
        "t2.fac_alias",
        "fac_name"),
    WTG_NAME("风机",
        "t2.fac_name fac_name, t2.wtg_alias wtg_alias, t2.wtg_name wtg_name, t2.wtg_model_name wtg_model_name, t2.wtg_alias orderAlias",
        "t2.fac_name fac_name, t2.wtg_alias wtg_alias, t2.wtg_name wtg_name, t2.wtg_model_name wtg_model_name, t2.wtg_alias orderAlias",
        "t2.wtg_alias",
        "fac_name, wtg_alias, wtg_name, wtg_model_name");

    private String nameCN;
    private String queryCol;
    private String groupCol;
    private String outerQryCol;
    private String mysqlQueryCol;

    GroupItemEnum(String nameCN, String queryCol, String mysqlQueryCol, String groupCol, String outerQryCol) {
        this.nameCN = nameCN;
        this.queryCol = queryCol;
        this.mysqlQueryCol = mysqlQueryCol;
        this.groupCol = groupCol;
        this.outerQryCol = outerQryCol;
    }
}
