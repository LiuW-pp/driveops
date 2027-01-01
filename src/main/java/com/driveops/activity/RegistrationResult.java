package com.driveops.activity;

/**
 * 报名操作的结果枚举。
 */
public enum RegistrationResult {
    /** 报名成功，占用一个有效名额 */
    REGISTERED,
    /** 已经报名过，本次重试不重复占位 */
    ALREADY_REGISTERED,
    /** 活动名额已满，报名被拒绝 */
    FULL
}
