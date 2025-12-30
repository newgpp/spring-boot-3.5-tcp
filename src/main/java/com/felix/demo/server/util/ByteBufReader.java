package com.felix.demo.server.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

import java.nio.charset.StandardCharsets;

public class ByteBufReader {

    /**
     * BIN
     * 读取字节
     * 手动移动ByteBuf读指针位置（ByteBufUtil.getBytes不会操作移动读指针位置）
     */
    public static byte[] readBytes(ByteBuf buf, int length) {
        int start = buf.readerIndex();
        byte[] bytes = ByteBufUtil.getBytes(buf, start, length);
        buf.readerIndex(start + length);
        return bytes;
    }

    /**
     * BIN -> HEX
     * 读取十六进制字符串
     * 手动移动ByteBuf读指针位置（ByteBufUtil.hexDump不会操作移动读指针位置）
     */
    public static String readHex(ByteBuf buf, int length) {
        int start = buf.readerIndex();
        String hex = ByteBufUtil.hexDump(buf, start, length);
        buf.readerIndex(start + length);
        return hex;
    }

    /**
     * ASCII → string
     * 按照ASCII编码读取字节
     */
    public static String readAscii(ByteBuf buf, int length) {
        return buf.readCharSequence(length, StandardCharsets.US_ASCII).toString();
    }

    // BCD → decimal string
    public static String readBCD(ByteBuf buf, int length) {
        byte[] bytes = new byte[length];
        buf.readBytes(bytes);

        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append((b & 0xF0) >> 4);
            sb.append(b & 0x0F);
        }
        return sb.toString();
    }
}
