package com.yc.nadalsdkdemo.watchface;

import android.graphics.Bitmap;

import java.io.File;

/**
 * 手表端已同步的相册表盘背景，在App端是否存在
 * 不存在的话需要从设备端同步到APP端
 *
 */
public class LocalImageWatchFaceInfo {
    private int index = 0;
    private String name;
    private boolean isExists = false;
    private File file;
    private Bitmap bitmap;
    private boolean isCurrentBg =false;

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean getExists() {
        return isExists;
    }

    public void setExists(boolean exists) {
        isExists = exists;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public boolean getCurrentBg() {
        return isCurrentBg;
    }

    public void setCurrentBg(boolean currentBg) {
        isCurrentBg = currentBg;
    }
}
