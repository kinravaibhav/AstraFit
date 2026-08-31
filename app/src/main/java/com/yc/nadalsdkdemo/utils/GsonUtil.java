package com.yc.nadalsdkdemo.utils;

import com.google.gson.Gson;

public class GsonUtil {
    private static GsonUtil instance;

    public static synchronized GsonUtil getInstance() {
        if (instance == null) {
            instance = new GsonUtil();
        }
        return instance;
    }

    private GsonUtil() {
    }

    /**
     * 两个实体类相互转换
     * @param from
     * @param classOfT
     * @param <T>
     * @return
     */
    public <T> T fromJson(Object from, Class<T> classOfT) {
        return new Gson().fromJson(new Gson().toJson(from), classOfT);
    }

//    public <T, F> List<T> fromJsons(List<Class<F>> froms, Class<T> classOfT) {
//        List<T> tos = new ArrayList<>();
//        for (Class<F> from : froms) {
//            T to = GsonUtil.getInstance().fromJson(from, classOfT);
//            tos.add(to);
//        }
//        return tos;
//    }

    public String beanToJson(Object from) {
        return new Gson().toJson(from);
    }
}
