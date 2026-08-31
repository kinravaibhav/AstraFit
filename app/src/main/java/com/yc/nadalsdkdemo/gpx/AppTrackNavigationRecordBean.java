package com.yc.nadalsdkdemo.gpx;

import java.util.ArrayList;
import java.util.List;

/**
 * @author jc.huang
 * @date 2025/6/12
 * @detail Gpx文件解析的数据模型，可能需根据Gpx数据格式变化
 */
public class  AppTrackNavigationRecordBean {
    /**
     * 开始运动时间，格式：2025-06-10T10:58:26.00Z
     */
    private String time;
    /**
     * 开始运动时间的时间戳,单位秒
     */
    private long timestamp;
    /**
     * 记录名
     */
    private String type;
    /**
     * 距离,单位：米
     */
    private double totalDistance;
    /**
     * 运动时间，单位秒
     */
    private int totalTime;
    private int routeType;
    /**
     * 轨迹点
     */
    private List<PointBean> points = new ArrayList<>();

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }

    public int getRouteType() {
        return routeType;
    }

    public void setRouteType(int routeType) {
        this.routeType = routeType;
    }

    public List<PointBean> getPoints() {
        return points;
    }

    public void setPoints(List<PointBean> points) {
        this.points = points;
    }

    public static class PointBean {
        /**
         * WGS84纬度值
         */
        private double lat;
        /**
         * WGS84经度值
         */
        private double lon;
        /**
         * 海拔
         */
        private double ele;
        /**
         * 时间，格式：2025-06-10T10:58:26.00Z
         */
        private String time;
        /**
         * 时间戳，单位秒
         */
        private long timestamp;
        /**
         * 心率
         */
        private int heartRate;
        /**
         * 步频
         */
        private int cadence;

        public double getLat() {
            return lat;
        }

        public void setLat(double lat) {
            this.lat = lat;
        }

        public double getLon() {
            return lon;
        }

        public void setLon(double lon) {
            this.lon = lon;
        }

        public double getEle() {
            return ele;
        }

        public void setEle(double ele) {
            this.ele = ele;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        public int getHeartRate() {
            return heartRate;
        }

        public void setHeartRate(int heartRate) {
            this.heartRate = heartRate;
        }

        public int getCadence() {
            return cadence;
        }

        public void setCadence(int cadence) {
            this.cadence = cadence;
        }
    }
}