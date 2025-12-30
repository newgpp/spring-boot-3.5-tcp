package com.felix.demo.server.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

public class HexUtil {

    public static byte[] decodeHex(String hexStr) {
        if (hexStr == null || hexStr.isEmpty()) {
            return null;
        }
        char[] hexData = hexStr.strip().toCharArray();
        int len = hexData.length;
        if ((len & 1) != 0) {
            throw new RuntimeException("Odd number of characters.");
        } else {
            byte[] out = new byte[len >> 1];
            int i = 0;

            for (int j = 0; j < len; ++i) {
                int f = toDigit(hexData[j], j) << 4;
                ++j;
                f |= toDigit(hexData[j], j);
                ++j;
                out[i] = (byte) (f & 255);
            }

            return out;
        }
    }

    private static int toDigit(char ch, int index) {
        int digit = Character.digit(ch, 16);
        if (digit == -1) {
            throw new RuntimeException("Illegal hexadecimal character " + ch + " at index " + index);
        } else {
            return digit;
        }
    }

    /**
     * 去除需要校验的数据为
     *
     * @param buf        bug
     * @param dataLength 数据长度
     * @return 取值数据
     */
    public static byte[] byteBufToBytes(ByteBuf buf, Integer dataLength) {
        // 创建字节数组
        byte[] b = ByteBufUtil.getBytes(buf);
        return subBytes(b, 2, dataLength);
    }

    public static byte[] subBytes(byte[] src, int begin, int count) {
        byte[] bs = new byte[count];
        for (int i = begin; i < begin + count; i++) {
            bs[i - begin] = src[i];
        }
        return bs;
    }

    /**
     * 处理 电表总起值
     * 处理 电表总止值
     */
    public static double processBytes(byte[] bytes) {
        // 进行大小端互换
        byte[] swappedBytes = new byte[5];
        for (int i = 0; i < bytes.length; i++) {
            swappedBytes[i] = bytes[bytes.length - 1 - i]; // 反转字节顺序
        }

        // 将字节数组转换为十进制数
        long decimalValue = 0;
        for (byte swappedByte : swappedBytes) {
            decimalValue = (decimalValue << 8) | (swappedByte & 0xFF); // 大端字节序
        }

        // 除以 10000
        return NumberUtil.mul(decimalValue, 0.0001);
    }


}
