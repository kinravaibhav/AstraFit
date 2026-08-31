package com.yc.nadalsdkdemo.jl;

/**
 * @author jc.huang
 * @date 2023/11/20
 */
public class JLOtaCommandBean {
    private byte[] data;
    private int status = -1;
    private boolean isEnd;

    public JLOtaCommandBean() {
    }

    public JLOtaCommandBean(byte[] data, int status) {
        this.data = data;
        this.status = status;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public boolean getEnd() {
        return isEnd;
    }

    public void setEnd(boolean end) {
        isEnd = end;
    }
}
