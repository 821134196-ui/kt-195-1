package com.lab.chem.common.util;

import cn.hutool.core.util.IdUtil;

public final class BarcodeUtil {

    private BarcodeUtil() {
    }

    public static String generateBatchBarcode() {
        return "BATCH-" + IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateMovementBarcode() {
        return "MV-" + IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateRequisitionBarcode() {
        return "REQ-" + IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateWasteBarcode() {
        return "WST-" + IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateMaterialBarcode() {
        return "MAT-" + IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateDisposalBarcode() {
        return "DSP-" + IdUtil.getSnowflakeNextIdStr();
    }
}
