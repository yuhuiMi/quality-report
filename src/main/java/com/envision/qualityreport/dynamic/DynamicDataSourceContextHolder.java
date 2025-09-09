package com.envision.qualityreport.dynamic;

/**
 * @author hao.luo
 */
public class DynamicDataSourceContextHolder {
    private static final ThreadLocal<String> CURRENT_DS = new ThreadLocal<>();

    /**
     * 清除当前数据源
     */
    public static void clear() {
        CURRENT_DS.remove();
    }

    /**
     * 获取当前使用的数据源
     *
     * @return 当前使用数据源的ID
     */
    public static String get() {
        return CURRENT_DS.get();
    }

    /**
     * 设置当前使用的数据源
     *
     * @param value 需要设置的数据源ID
     */
    public static void set(String value) {
        CURRENT_DS.set(value);
    }
}
