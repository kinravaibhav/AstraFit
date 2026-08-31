package com.yc.nadalsdkdemo.gpx;


import android.os.Build;
import android.text.TextUtils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * @author jc.huang
 * @date 2025/6/12
 * @detail Gpx解析工具
 */
public class UteGpxParserUtils {
    private volatile static UteGpxParserUtils instance = null;

    public static UteGpxParserUtils getInstance() {
        if (instance == null) {
            synchronized (UteGpxParserUtils.class) {
                if (instance == null) {
                    instance = new UteGpxParserUtils();
                }
            }
        }
        return instance;
    }

    private UteGpxParserUtils() {
    }

    /**
     * GPX解析方法,需根据自己的Gpx文件数据格式进行调整
     * @param file
     * @return
     * @throws Exception
     */
    public AppTrackNavigationRecordBean gpxFile2Bean(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();
        AppTrackNavigationRecordBean track = new AppTrackNavigationRecordBean();
        // 解析metadata中的time
        String sportTime = "";
        NodeList metadataList = doc.getElementsByTagName("metadata");
        if (metadataList.getLength() > 0) {
            Element metaElement = (Element) metadataList.item(0);
            NodeList timeList = metaElement.getElementsByTagName("time");
            if (timeList.getLength() > 0) {
                sportTime = timeList.item(0).getTextContent();
            }
        }
        track.setTime(sportTime);
        track.setTimestamp(isoTimeConvertToTimestamp(track.getTime()));
        // 解析tracks
        NodeList trackList = doc.getElementsByTagName("trk");
        if (trackList != null && trackList.getLength() > 0) {
            Element trackElement = (Element) trackList.item(0);
            // 解析track类型
            NodeList typeList = trackElement.getElementsByTagName("type");
            if (typeList.getLength() > 0) {
                track.setType(typeList.item(0).getTextContent());
            }

            // 解析extensions
            NodeList extList = trackElement.getElementsByTagName("extensions");
            if (extList.getLength() > 0) {
                Element extElement = (Element) extList.item(0);
                track.setTotalDistance(parseDoubleTag(extElement, "totalDistance"));
                track.setTotalTime(parseIntTag(extElement, "totalTime"));
                track.setRouteType(parseIntTag(extElement, "routeType"));
            }

            // 解析segments
            NodeList segList = trackElement.getElementsByTagName("trkseg");
            if (segList.getLength() > 0) {
                Element segElement = (Element) segList.item(0);
                NodeList ptList = segElement.getElementsByTagName("trkpt");
                List<AppTrackNavigationRecordBean.PointBean> points = new ArrayList<>();
                for (int k = 0; k < ptList.getLength(); k++) {
                    Element ptElement = (Element) ptList.item(k);
                    AppTrackNavigationRecordBean.PointBean point = new AppTrackNavigationRecordBean.PointBean();

                    // 经纬度
                    point.setLat(Double.parseDouble(ptElement.getAttribute("lat")));
                    point.setLon(Double.parseDouble(ptElement.getAttribute("lon")));

                    // 海拔
                    NodeList eleList = ptElement.getElementsByTagName("ele");
                    if (eleList.getLength() > 0) {
                        point.setEle(Double.parseDouble(eleList.item(0).getTextContent()));
                    }

                    // 时间
                    NodeList timeList = ptElement.getElementsByTagName("time");
                    if (timeList.getLength() > 0) {
                        point.setTime(timeList.item(0).getTextContent());
                        point.setTimestamp(isoTimeConvertToTimestamp(point.getTime()));
                    }

                    // 扩展属性 (心率/步频)
                    NodeList ptExtList = ptElement.getElementsByTagName("extensions");
                    if (ptExtList.getLength() > 0) {
                        Element ptExtElement = (Element) ptExtList.item(0);
                        NodeList extNodes = ptExtElement.getChildNodes();
                        for (int n = 0; n < extNodes.getLength(); n++) {
                            Node extNode = extNodes.item(n);
                            if (extNode.getNodeType() == Node.ELEMENT_NODE) {
                                Element ext = (Element) extNode;
                                NodeList hrList = ext.getElementsByTagName("gpxtpx:hr");
                                if (hrList.getLength() > 0) {
                                    point.setHeartRate(Integer.parseInt(hrList.item(0).getTextContent()));
                                }
                                NodeList cadList = ext.getElementsByTagName("gpxtpx:cad");
                                if (cadList.getLength() > 0) {
                                    point.setCadence(Integer.parseInt(cadList.item(0).getTextContent()));
                                }
                            }
                        }
                    }
                    points.add(point);
                }
                track.setPoints(points);
            }
        }
        return track;
    }

    //解析整型标签
    private int parseIntTag(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return Integer.parseInt(list.item(0).getTextContent());
        }
        return 0;
    }

    //解析浮点型标签
    private double parseDoubleTag(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return Double.parseDouble(list.item(0).getTextContent());
        }
        return 0.0;
    }


    /**
     * @param isoTime "2025-06-10T10:56:36.00Z"
     * @return 返回秒时间戳
     */
    private long isoTimeConvertToTimestamp(String isoTime) {
        if (!isValidIsoTime(isoTime)) {
            return 0L;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Instant instant = Instant.parse(isoTime);
                return instant.getEpochSecond();
            } catch (DateTimeParseException e) {
                e.printStackTrace();
                return 0L;
            }
        } else {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                sdf.setTimeZone(TimeZone.getDefault());
                Date date = sdf.parse(isoTime);
                return date.getTime() / 1000;
            } catch (ParseException e) {
                e.printStackTrace();
                return 0L;
            }
        }
    }

    // 使用线程安全的 SimpleDateFormat
    private final ThreadLocal<SimpleDateFormat> sdf = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            fmt.setLenient(false); // 严格模式
            return fmt;
        }
    };


    /**
     * 严格验证 ISO 8601 时间字符串
     *
     * @param isoTime 要验证的时间字符串
     * @return true 如果格式正确且为有效时间，否则 false
     */
    public boolean isValidIsoTime(String isoTime) {
        if (TextUtils.isEmpty(isoTime)) {
            return false;
        }

        // 基本格式检查
        if (!isoTime.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d{1,3})?Z")) {
            return false;
        }
        try {
            // 分离毫秒部分
            String baseTime = isoTime;
            String millisPart = "000";

            if (isoTime.contains(".")) {
                int dotIndex = isoTime.indexOf('.');
                int zIndex = isoTime.indexOf('Z', dotIndex);

                if (zIndex == -1) {
                    return false; // 确保以Z结尾
                }
                baseTime = isoTime.substring(0, dotIndex) + "Z";
                millisPart = isoTime.substring(dotIndex + 1, zIndex);

                // 补全毫秒位数
                if (millisPart.length() == 1) {
                    millisPart += "00";
                } else if (millisPart.length() == 2) {
                    millisPart += "0";
                } else if (millisPart.length() > 3) {
                    return false; // 超过3位毫秒无效
                }
            }

            // 解析基本时间部分 (不含毫秒)
            Date date = sdf.get().parse(baseTime);

            // 手动验证日期值范围
            if (!validateDateValues(isoTime)) {
                return false;
            }

            // 验证毫秒值 (0-999)
            if (!millisPart.equals("000")) {
                int millis = Integer.parseInt(millisPart);
                if (millis < 0 || millis > 999) {
                    return false;
                }
            }

            return true;
        } catch (ParseException | NumberFormatException e) {
            return false;
        }
    }

    /**
     * 手动验证日期各部分的合理性
     */
    private boolean validateDateValues(String isoTime) {
        try {
            int year = Integer.parseInt(isoTime.substring(0, 4));
            int month = Integer.parseInt(isoTime.substring(5, 7));
            int day = Integer.parseInt(isoTime.substring(8, 10));
            int hour = Integer.parseInt(isoTime.substring(11, 13));
            int minute = Integer.parseInt(isoTime.substring(14, 16));
            int second = Integer.parseInt(isoTime.substring(17, 19));

            // 验证月份
            if (month < 1 || month > 12)
                return false;

            // 验证日期
            if (day < 1 || day > 31)
                return false;

            // 验证特殊月份
            if (month == 2) {
                // 二月
                boolean isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                int isLeapV;
                if (isLeap) {
                    isLeapV = 29;
                } else {
                    isLeapV = 28;
                }
                if (day > isLeapV)
                    return false;
            } else if (month == 4 || month == 6 || month == 9 || month == 11) {
                // 小月 (30天)
                if (day > 30)
                    return false;
            }

            // 验证时间
            if (hour > 23)
                return false;
            if (minute > 59)
                return false;
            if (second > 59)
                return false;

            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
