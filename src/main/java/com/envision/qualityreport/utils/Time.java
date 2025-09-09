package com.envision.qualityreport.utils;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.Days;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.text.SimpleDateFormat;
import java.util.*;

public class Time {
    public final static DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
    private final static List<DateTimeFormatter> LOCAL_DATE_TIME_FORMATTERS;
    private final static List<DateTimeFormatter> ZONED_DATE_TIME_FORMATTERS;

    public final static List<String> RELATIVE_TIME_UNITS;

    static {
        LOCAL_DATE_TIME_FORMATTERS = Lists.newArrayList();
        LOCAL_DATE_TIME_FORMATTERS.add(DATE_TIME_FORMATTER);                     // 2011-12-03 10:15:30
        LOCAL_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd"));
        LOCAL_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.S"));
        LOCAL_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.SS"));
        LOCAL_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.SSS"));
        LOCAL_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));


        ZONED_DATE_TIME_FORMATTERS = Lists.newArrayList();
        ZONED_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ssZ"));  // 2011-12-03T10:15:30+01:00
        ZONED_DATE_TIME_FORMATTERS.add(DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));  // 2011-12-03T10:15:30+0100

        RELATIVE_TIME_UNITS = new ArrayList<>(Arrays.asList("y", "M", "d", "h", "m", "s", "年", "月", "日", "时", "分", "秒"));
    }

    public static Date getUtcBeginTime() {
        return new Date(-28800000);
    }

    public static Date getLocalDate(int timestamp) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.add(Calendar.MILLISECOND, TimeZone.getDefault().getRawOffset());
        calendar.add(Calendar.SECOND, timestamp);
        return calendar.getTime();
    }


    public static String getTimeFormatString(Date currentTime) {
        return getTimeFormatString(currentTime, "yyyy-MM-dd HH:mm:ss");
    }

    public static String getTimeFormatString(LocalDateTime currentTime) {
        return currentTime.toDateTime().toString(DATE_TIME_FORMATTER);
    }

    public static String getTimeFormatString(LocalDateTime currentTime, String dateTimeZoneId, DateTimeFormatter dateTimeFormatter) {
        return currentTime.toDateTime(DateTimeZone.forID(dateTimeZoneId)).toString(dateTimeFormatter);
    }


    public static String getTimeFormatString(Date currentTime, String format) {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(currentTime);
    }

    public static Date parseDate(String string) {
        Date dateTime;
        try {
            dateTime = parseLocalDateTime(string, DateTimeZone.getDefault().getID()).toDate();
        } catch (Exception ex) {
            throw new RuntimeException("Invalid date: " + string);
        }
        return dateTime;
    }

    public static boolean isToday(LocalDateTime localDateTime) {
        if (null == localDateTime)
            return false;
        LocalDateTime now = new LocalDateTime();
        LocalDateTime nowStart = getStartTimeByUnit(now, "d");
        LocalDateTime nowEnd = getEndTimeByUnit(now, "d");

        return (!localDateTime.isBefore(nowStart)) && localDateTime.isBefore(nowEnd);

    }

    public static LocalDateTime parseLocalDateTime(String string, String defaultTimezoneId) {
        if (string != null && string.length() >= 10) {
            switch (string.length()) {
                case 10:
                    try {
                        LocalDateTime localDateTime = parseBeginTime(string);
                        if (localDateTime != null) {
                            return localDateTime;
                        }
                    } catch (Exception e) {
                        // do noting.
                    }
                    break;

                case 19:
                case 21:
                case 22:
                case 23:
                case 26:
                    for (DateTimeFormatter dateTimeFormatter : LOCAL_DATE_TIME_FORMATTERS) {
                        try {
                            if (DateTimeZone.getDefault().getID().equals(defaultTimezoneId)) {
                                return LocalDateTime.parse(string, dateTimeFormatter);
                            } else {
                                return LocalDateTime.parse(string, dateTimeFormatter).toDateTime(DateTimeZone.forID(defaultTimezoneId)).toLocalDateTime();
//                                return LocalDateTime.parse(string, dateTimeFormatter)
//                                        .atZone(ZoneId.of(defaultTimezoneId))
//                                        .withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                            }
                        } catch (Exception e) {
                            // do noting.
                        }
                    }
                    break;

                default:
                    for (DateTimeFormatter dateTimeFormatter : ZONED_DATE_TIME_FORMATTERS) {
                        try {
                            return LocalDateTime.parse(string, dateTimeFormatter).toDateTime(DateTimeZone.forID(defaultTimezoneId)).toLocalDateTime();
                        } catch (Exception e) {
                            // do noting.
                        }
                    }
                    break;
            }
        }

        throw new RuntimeException("error dateTime format: " + string);
    }

    public static LocalDateTime parseLocalDateTime(String string) {
        return parseLocalDateTime(string, DateTimeZone.getDefault().getID());
    }

    public static LocalDateTime parseBeginTime(String string) {
        if (StringUtils.isEmpty(string)) return null;
        try {
            if (!string.contains(":")) string = string + " 00:00:00";
            return LocalDateTime.parse(string, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDateTime getStartTimeByUnit(Date dateTime, String unit) {
        return getStartTimeByUnit(parseLocalDateTime(getTimeFormatString(dateTime), DateTimeZone.getDefault().getID()), unit, false);
    }

    public static LocalDateTime getStartTimeByUnit(LocalDateTime dateTime, String unit) {
        return getStartTimeByUnit(dateTime, unit, false);
    }

    public static LocalDateTime getStartTimeByUnit(LocalDateTime dateTime, String unit, boolean isForRealTimeTag) {
        LocalDateTime startTime;
        switch (unit) {
            case "y":
            case "年":
//                startTime = LocalDateTime.of(dateTime.getYear(), 1, 1, 0, 0, 0);
                startTime = new DateTime(dateTime.getYear(), 1, 1, 0, 0, 0).toLocalDateTime();
                if (isForRealTimeTag) {
                    startTime = startTime.plusYears(1);
                }
                break;
            case "M":
            case "月":
                startTime = new DateTime(dateTime.getYear(), dateTime.getMonthOfYear(), 1, 0, 0, 0).toLocalDateTime();

//                startTime = LocalDateTime.of(dateTime.getYear(), dateTime.getMonthValue(), 1, 0, 0, 0);
                if (isForRealTimeTag) {
                    startTime = startTime.plusMonths(1);
                }
                break;
            default:
                startTime = new DateTime(dateTime.getYear(), dateTime.getMonthOfYear(), dateTime.getDayOfMonth(), 0, 0, 0).toLocalDateTime();
//                startTime = LocalDateTime.of(dateTime.getYear(), dateTime.getMonthValue(), dateTime.getDayOfMonth(), 0, 0, 0);
                if (isForRealTimeTag) {
                    startTime = startTime.plusDays(1);
                }
                break;
        }
        return startTime;
    }

    public static LocalDateTime getEndTimeByUnit(LocalDateTime dateTime, String unit) {
        return getEndTimeByUnit(dateTime, unit, false);
    }

    public static LocalDateTime getEndTimeByUnit(LocalDateTime dateTime, String unit, boolean isForRealTimeTag) {
        LocalDateTime localDateTime = getStartTimeByUnit(dateTime, unit, isForRealTimeTag);
        switch (unit) {
            case "y":
            case "年":
                return localDateTime.plusYears(isForRealTimeTag ? -1 : 1);

            case "M":
            case "月":
                return localDateTime.plusMonths(isForRealTimeTag ? -1 : 1);

            default:
                return localDateTime.plusDays(isForRealTimeTag ? -1 : 1);
        }
    }


    //LocalDateTime -> Date
    public static Date asDate(LocalDateTime localDateTime) {
        return localDateTime.toDate();
    }

    /**
     * 计算两个时间相差多少天
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static Integer diffDay(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return null;
        }
        DateTime dt1 = new DateTime(startDate);
        DateTime dt2 = new DateTime(endDate);
        int day = Days.daysBetween(dt1, dt2).getDays();
        return Math.abs(day);
    }

    /**
     * 计算两个时间相差多少ms
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static long diffMills(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return endDate.toDateTime().getMillis() - startDate.toDateTime().getMillis();
    }
}
