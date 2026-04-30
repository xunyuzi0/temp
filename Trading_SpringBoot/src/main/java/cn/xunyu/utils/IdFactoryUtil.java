package cn.xunyu.utils;

import java.util.UUID;

/**
 * @author xunyu
 */
public class IdFactoryUtil {
    public static String getFileId() {
        return UUID.randomUUID().toString().substring(1, 8);
    }
}
