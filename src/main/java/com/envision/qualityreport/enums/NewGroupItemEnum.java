package com.envision.qualityreport.enums;

import lombok.Getter;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

/**
 * GroupItemEnum
 *
 * @author yangkang
 * @date 2019/7/22
 */
@Getter
public enum NewGroupItemEnum {
    HOUR("日",
            "strftime('%Y-%m-%d %H', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y-%m-%d %H') time",
            "time",
            "time",
            "time"),
    DAY("日",
            "strftime('%Y-%m-%d', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y-%m-%d') time",
            "time",
            "time",
            "time"),
    MONTH("月",
            "strftime('%Y-%m', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y-%m') time",
            "time",
            "time",
            "time"),
    YEAR("年",
            "strftime('%Y', t1.occur_time) time",
            "DATE_FORMAT(t1.occur_time,'%Y') time",
            "time",
            "time",
            "time"),
    TOTAL("总",
            "'集团' as name",
            "'集团' as name",
            null,
            null,
            "name"),
    REGION_NAME("区域",
            "t3.region_name region_name",
            "t3.region_name region_name",
            "t3.region_alias",
            "region_name",
            "region_name"),
    FAC_NAME("风场",
            "t3.region_name region_name,t2.fac_name fac_name",
            "t3.region_name region_name,t2.fac_name fac_name",
            "t1.fac_alias",
            "fac_name",
            "fac_name"),
    WTG_NAME("风机",
            "t4.region_name region_name, t3.fac_name fac_name, t2.bay_name dev_name",
            "t4.region_name region_name, t3.fac_name fac_name, t2.bay_name dev_name",
            "t1.bay_alias",
            "dev_name",
            "dev_name");

    private String nameCN;
    private String queryCol;
    private String groupCol;
    private String orderCol;
    private String mysqlQueryCol;
    private String outerQryCol;

    NewGroupItemEnum(String nameCN, String queryCol, String mysqlQueryCol, String groupCol, String orderCol, String outerQryCol) {
        this.nameCN = nameCN;
        this.queryCol = queryCol;
        this.mysqlQueryCol = mysqlQueryCol;
        this.groupCol = groupCol;
        this.orderCol = orderCol;
        this.outerQryCol = outerQryCol;
    }

    public String getNoIncludeTime(String endTime) {
        switch (this) {
            case HOUR: {
                DateTimeFormatter dtf;
                DateTime end;
                try {
                    dtf = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
                    end = dtf.parseDateTime(endTime).plusHours(1);
                } catch (Exception e) {
                    try {
                        dtf = DateTimeFormat.forPattern("yyyy-MM-dd HH");
                        end = dtf.parseDateTime(endTime).plusHours(1);
                    }catch (Exception e1)
                    {
                        dtf = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm");
                        end = dtf.parseDateTime(endTime).plusHours(1);
                    }
                }
                return dtf.print(end);
            }
            case DAY: {
                DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM-dd");
                DateTime end = dtf.parseDateTime(endTime).plusDays(1);
                return dtf.print(end);
            }
            case MONTH: {
                try {
                    DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM");
                    DateTime end = dtf.parseDateTime(endTime).plusMonths(1);
                    return dtf.print(end);
                } catch (Exception e) {
                    DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM-dd");
                    DateTime end = dtf.parseDateTime(endTime).plusDays(1);
                    return dtf.print(end);
                }
            }
            case YEAR: {
                try {
                    DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy");
                    DateTime end = dtf.parseDateTime(endTime).plusYears(1);
                    return dtf.print(end);
                } catch (Exception e) {
                    DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM-dd");
                    DateTime end = dtf.parseDateTime(endTime).plusDays(1);
                    return dtf.print(end);
                }
            }
        }
        return endTime;
    }

    public boolean isMonthOrYear() {
        return this.equals(MONTH) || this.equals(YEAR);
    }
}
