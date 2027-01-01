package com.driveops.activity;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 活动领域类（v0.1.0 内存版）。
 * <p>
 * 使用 {@link Set} 维护有效报名用户，保证同一用户最多占用一个名额，
 * 并维持不变式：有效报名人数 + 剩余名额 == 活动容量。
 * 注意：当前版本为单线程内存实现，不支持持久化与并发控制。
 */
public class Activity {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> registeredUserIds = new LinkedHashSet<>();

    public Activity(String id, String title, int capacity) {
        this.id = requireNonBlank(id, "活动 ID 不能为空");
        this.title = requireNonBlank(title, "活动标题不能为空");
        if (capacity <= 0) {
            throw new IllegalArgumentException("活动容量必须大于 0，当前值: " + capacity);
        }
        this.capacity = capacity;
    }

    /**
     * 为指定用户报名。
     * 校验顺序：先判重，再判满，保证已报名用户在满员时重试仍返回 {@link RegistrationResult#ALREADY_REGISTERED}。
     */
    public RegistrationResult register(String userId) {
        String normalizedUserId = requireNonBlank(userId, "用户 ID 不能为空");
        if (registeredUserIds.contains(normalizedUserId)) {
            return RegistrationResult.ALREADY_REGISTERED;
        }
        if (registeredUserIds.size() >= capacity) {
            return RegistrationResult.FULL;
        }
        registeredUserIds.add(normalizedUserId);
        return RegistrationResult.REGISTERED;
    }

    /**
     * 取消指定用户的报名。
     * 若用户未在有效名单中，直接返回 {@link CancellationResult#NOT_REGISTERED}，避免重复释放名额。
     */
    public CancellationResult cancel(String userId) {
        String normalizedUserId = requireNonBlank(userId, "用户 ID 不能为空");
        if (registeredUserIds.remove(normalizedUserId)) {
            return CancellationResult.CANCELLED;
        }
        return CancellationResult.NOT_REGISTERED;
    }

    public boolean isRegistered(String userId) {
        String normalizedUserId = requireNonBlank(userId, "用户 ID 不能为空");
        return registeredUserIds.contains(normalizedUserId);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getRegisteredCount() {
        return registeredUserIds.size();
    }

    public int getRemainingCapacity() {
        return capacity - registeredUserIds.size();
    }

    /**
     * 返回当前有效报名名单的只读快照，防止外部直接修改内部集合破坏名额不变式。
     */
    public Set<String> getRegisteredUserIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(registeredUserIds));
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
