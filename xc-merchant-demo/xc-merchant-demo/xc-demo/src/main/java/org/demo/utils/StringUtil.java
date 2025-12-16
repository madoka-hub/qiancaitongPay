package org.demo.utils;

import org.apache.commons.lang3.StringUtils;

public class StringUtil {

    public static String getValue(Object val) {
        return getValue(val, "");
    }

    public static String getValueTrim(String val) {
        if (val == null) {
            return null;
        }
        if (StringUtils.isBlank(val)) {
            return "";
        }
        String _val = val.trim();
        //移除回车符、换行符、制表符
        return _val.replaceAll("\n", "").replaceAll("\t", "").replaceAll("\r", "");
    }

    public static String getValue(Object val, String def) {
        if (val == null) {
            return def;
        }
        if (StringUtils.isBlank(val.toString())) {
            return def;
        }
        if ("null".equals(val.toString())) {
            return def;
        }
        return val.toString();
    }

    public static String getValueTrim(String val, String def) {
        if (val == null) {
            return def;
        }
        val = getValueTrim(val);
        if (StringUtils.isBlank(val)) {
            return def;
        }
        return val;
    }
}