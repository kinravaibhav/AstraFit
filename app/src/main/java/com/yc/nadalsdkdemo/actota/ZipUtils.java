package com.yc.nadalsdkdemo.actota;

import com.yc.nadalsdk.log.LogUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @description: 解压ZIP文件
 */
public class ZipUtils {
    public static final String TAG = "ZipUtils--";

    public ZipUtils() {

    }

    /**
     * 解压zip到指定的路径
     *
     * @param zipFileString ZIP的名称
     * @param outPathString 要解压缩路径
     * @throws Exception
     */
    public static List<File> UnZipFolder(String zipFileString, String outPathString) throws Exception {

        List<File> fileList = new ArrayList<>();

        ZipInputStream inZip = new ZipInputStream(new FileInputStream(zipFileString));
        LogUtils.e(TAG, "inZip =" + inZip);
        ZipEntry zipEntry;
        String szName = "";

        while ((zipEntry = inZip.getNextEntry()) != null) {
            LogUtils.e(TAG, "zipEntry =" + zipEntry);
            szName = zipEntry.getName();
            LogUtils.e(TAG, "szName =" + szName);
            if (zipEntry.isDirectory()) {
                //获取部件的文件夹名
                szName = szName.substring(0, szName.length() - 1);
                File folder = new File(outPathString + File.separator + szName);
                folder.mkdirs();
                LogUtils.e(TAG, "folder =" + folder + "," + folder.exists());
            } else {
                File file = new File(outPathString + File.separator + szName);
                if (!file.exists()) {
                    file.getParentFile().mkdirs();
                    file.createNewFile();
                }
                LogUtils.e(TAG, "file =" + file + "," + file.exists());
                // 获取文件的输出流
                FileOutputStream out = new FileOutputStream(file);
                int len;
                byte[] buffer = new byte[1024];
                // 读取（字节）字节到缓冲区
                while ((len = inZip.read(buffer)) != -1) {
                    // 从缓冲区（0）位置写入（字节）字节
                    out.write(buffer, 0, len);
                    out.flush();
                }
                out.close();
                fileList.add(file);
            }
        }
        inZip.close();

        LogUtils.e(TAG, "fileList =" + fileList);
        return fileList;
    }


    public static String readTextFromSDcard(InputStream is) throws Exception {
        InputStreamReader reader = new InputStreamReader(is);
        BufferedReader bufferedReader = new BufferedReader(reader);
        StringBuffer buffer = new StringBuffer("");
        String str;
        while ((str = bufferedReader.readLine()) != null) {
            buffer.append(str);
            buffer.append("\n");
        }
        return buffer.toString();
    }



}