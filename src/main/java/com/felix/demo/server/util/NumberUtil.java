package com.felix.demo.server.util;

import java.math.BigDecimal;

public class NumberUtil {

    private static double mulCommon(BigDecimal b1, double v2) {
        BigDecimal b2 = BigDecimal.valueOf(v2);
        return b1.multiply(b2).doubleValue();
    }

    public static double mul(short v1, double v2){
        return mulCommon(BigDecimal.valueOf(v1), v2);
    }

    public static double mul(int v1, double v2){
        return mulCommon(BigDecimal.valueOf(v1), v2);
    }

    public static double mul(long v1, double v2){
        return mulCommon(BigDecimal.valueOf(v1), v2);
    }
}
