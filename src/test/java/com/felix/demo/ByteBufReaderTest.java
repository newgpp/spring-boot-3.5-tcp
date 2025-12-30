package com.felix.demo;

import com.felix.demo.server.util.ByteBufReader;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ByteBufReaderTest {

    String hexString = "6822010000012025102300000100021052312e372e322e3800000000000000000000000003cf";


    @Test
    public void read_bytes_should_success() {
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);

        try {
            byte[] bytes1 = ByteBufReader.readBytes(buf, 1);

            Assertions.assertEquals(ByteBufUtil.hexDump(bytes1), "68");
            Assertions.assertEquals(buf.readerIndex(), 1);
        } finally {
            ReferenceCountUtil.release(buf);
        }
    }

    @Test
    public void read_hex_should_success() {
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);

        try {
            String s = ByteBufReader.readHex(buf, 1);
            Assertions.assertEquals(s, "68");
            Assertions.assertEquals(buf.readerIndex(), 1);
        } finally {
            ReferenceCountUtil.release(buf);
        }
    }

    @Test
    public void read_ascii_should_success() {
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);

        try {
            buf.readerIndex(16);
            String s = ByteBufReader.readAscii(buf, 8);
            Assertions.assertEquals(s, "R1.7.2.8");
            Assertions.assertEquals(buf.readerIndex(), 24);
        } finally {
            ReferenceCountUtil.release(buf);
        }
    }

    @Test
    public void read_bcd_should_success() {
        byte[] bytes = ByteBufUtil.decodeHexDump(hexString);
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);

        try {
            buf.readerIndex(6);
            String s = ByteBufReader.readBCD(buf, 7);
            Assertions.assertEquals(s, "20251023000001");
            Assertions.assertEquals(buf.readerIndex(), 13);
        } finally {
            ReferenceCountUtil.release(buf);
        }
    }

    @Test
    public void index_write_read_should_success() {
        ByteBuf buf = Unpooled.buffer();
        System.out.println("before-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());
        buf.writeByte(0x68);
        System.out.println("write1-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());
        buf.writeByte(0x00);
        buf.writeByte(0x01);
        System.out.println("write2-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());

        byte b = buf.readByte();
        System.out.println("reade1-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());
        byte c = buf.readByte();
        System.out.println("reade2-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());
        byte d = buf.readByte();
        System.out.println("reade3-writerIndex:" + buf.writerIndex() + ", readerIndex:" + buf.readerIndex());

    }

}
