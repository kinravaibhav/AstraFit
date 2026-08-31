package com.yc.nadalsdkdemo.utils;

import android.content.Context;

import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;

import java.util.Locale;


public class StringUtil {
    private static StringUtil instance = null;
    private Context mContext;

    public static StringUtil getInstance() {

        if (instance == null) {
            instance = new StringUtil();
        }
        return instance;
    }

    public StringUtil() {
        mContext = MyApplication.getContext();
    }

    public String getStringResources(int id) {
        return mContext.getString(id);
    }


    public String[] getStringArray(int id) {
        return mContext.getResources().getStringArray(id);
    }

    public int[] getColorArray(int id) {
        return mContext.getResources().getIntArray(id);
    }

    public String getPhoneLanguage() {
//       服务器天气所有支持的语言
//       array('zh','zh-cn','cn','zh-hk','hk',
//       'en','de','es','fr','it','ja','ko','ru',
//       'hi','th','ar','pt','bn','ms','nl','el',
//       'la','sv','id','pl','tr','cs','et','vi',
//       'fil','fi','he','is','nb');
        String locale = Locale.getDefault().toString();
        String language = "zh";
        if (locale.contains("zh_CN")) {
            language = "zh";
        } else if (locale.contains("zh_TW") || locale.contains("zh_MO")
                || locale.contains("zh_HK")) {
            language = "hk";
        } else if (locale.contains("ar")) {
            language = "ar";
        } else if (locale.contains("cs")) {
            language = "cs";
        } else if (locale.contains("de")) {
            language = "de";
        } else if (locale.contains("el")) {
            language = "el";
        } else if (locale.contains("es")) {
            language = "es";
        } else if (locale.contains("fr")) {
            language = "fr";
        } else if (locale.contains("hi")) {
            language = "hi";
        } else if (locale.contains("in")) {//特殊
            language = "id";
        } else if (locale.contains("it")) {
            language = "it";
        } else if (locale.contains("ja")) {
            language = "ja";
        } else if (locale.contains("ko")) {
            language = "ko";
        } else if (locale.contains("ms")) {
            language = "ms";
        } else if (locale.contains("pl")) {
            language = "pl";
        } else if (locale.contains("pt")) {
            language = "pt";
        } /*else if (locale.contains("ro")) {//no
            language = "ro";
        } */ else if (locale.contains("ru")) {
            language = "ru";
        } /*else if (locale.contains("sk")) {//no
            language = "sk";
        }*/ else if (locale.contains("th")) {
            language = "th";
        } else if (locale.contains("tr")) {
            language = "tr";
        } /*else if (locale.contains("uk")) {//no
            language = "uk";
        } */ else if (locale.contains("vi")) {
            language = "vi";
        } else {
            language = "en";
        }
        return language;
    }

    public String getStringResourcesPercent(int value) {
        String locale = Locale.getDefault().toString();
        if (locale.contains("ar")) {
            return ("%" + value);
        } else {
            return (value + "%");
        }

    }

}
