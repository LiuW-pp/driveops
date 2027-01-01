package com.driveops.activity;

/**
 * 取消报名操作的结果枚举。
 */
public enum CancellationResult {
    /** 取消成功，释放一个有效名额 */
    CANCELLED,
    /** 当前用户不在有效报名名单中，不释放名额 */
    NOT_REGISTERED
}
