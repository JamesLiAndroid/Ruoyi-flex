package com.ruoyi.inspection.domain.vo;

import lombok.Data;

/**
 * 二维码内容视图对象
 * <p>扫码后可通过cardId快速定位巡检点位
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
public class QrcodeContentVo {

    /**
     * 类型：inspection_point
     */
    private String type;

    /**
     * 点位ID
     */
    private Long pointId;

    /**
     * 卡ID（8-16位十六进制，用于NFC签到）
     */
    private String cardId;

    /**
     * 校验和（MD5前8位）
     */
    private String checksum;
}
