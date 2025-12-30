package com.felix.demo;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ByteBufDirectTest {


    @Test
    public void direct_has_no_array() {
        ByteBuf heapBuf = Unpooled.buffer();
        ByteBuf directBuf = Unpooled.directBuffer();

        try {
            Assertions.assertTrue(heapBuf.hasArray());
            Assertions.assertFalse(directBuf.hasArray());
        } finally {
            ReferenceCountUtil.release(heapBuf);
            ReferenceCountUtil.release(directBuf);
        }
    }

    @Test
    public void array_access_should_success() {
        ByteBuf heapBuf = Unpooled.buffer();
        ByteBuf directBuf = Unpooled.directBuffer();

        try {
            heapBuf.writeBytes("abc".getBytes());
            byte[] arr = heapBuf.array();
            Assertions.assertEquals('a', arr[0]);

            directBuf.writeBytes("abc".getBytes());
            Assertions.assertThrows(UnsupportedOperationException.class, directBuf::array);
        } finally {
            ReferenceCountUtil.release(heapBuf);
            ReferenceCountUtil.release(directBuf);
        }
    }

    @Test
    public void nio_buffer_compare() {
        ByteBuf heapBuf = Unpooled.buffer();
        ByteBuf directBuf = Unpooled.directBuffer();

        try {
            heapBuf.writeBytes("Hi".getBytes());

            directBuf.writeBytes("Hi".getBytes());

            // heap：返回的 ByteBuffer 拷贝自 heap 数组
            Assertions.assertFalse(heapBuf.nioBuffer().isDirect());
            // direct：真实底层就是 direct bytebuffer，零拷贝
            Assertions.assertTrue(directBuf.nioBuffer().isDirect());
        } finally {
            ReferenceCountUtil.release(heapBuf);
            ReferenceCountUtil.release(directBuf);
        }
    }


    @Test
    public void allocation_cost_compare() {

        long t1 = System.currentTimeMillis();
        ByteBuf heapBuf = Unpooled.buffer(1024 * 1024);
        //发生真实分配
        heapBuf.writeBytes(new byte[1024]);
        long heapTime = System.currentTimeMillis() - t1;

        long t2 = System.currentTimeMillis();
        ByteBuf directBuf = Unpooled.directBuffer(1024 * 1024);
        directBuf.writeBytes(new byte[1024]);

        try {
            long directTime = System.currentTimeMillis() - t2;

            System.out.println("heap: " + heapTime);
            System.out.println("direct: " + directTime);

            Assertions.assertTrue(directTime > heapTime);
        } finally {
            ReferenceCountUtil.release(heapBuf);
            ReferenceCountUtil.release(directBuf);
        }
    }

    @Test
    public void pooled_direct_compare() {
        ByteBuf byteBuf = Unpooled.directBuffer(32);
        try {
            System.out.println(byteBuf.capacity());
            System.out.println(byteBuf.getClass().getName() + ", is direct: " + byteBuf.isDirect());
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }
    }


}
