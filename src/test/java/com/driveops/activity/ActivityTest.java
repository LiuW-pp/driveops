package com.driveops.activity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityTest {

    @Test
    @DisplayName("容量为 2 时，依次报名 A、A、B、C，应返回成功、已报名、成功、已满")
    void registerSequenceWithCapacityTwo() {
        Activity activity = new Activity("ACT-MINI", "迷你体验课", 2);

        assertEquals(RegistrationResult.REGISTERED, activity.register("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());

        assertEquals(RegistrationResult.ALREADY_REGISTERED, activity.register("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());

        assertEquals(RegistrationResult.REGISTERED, activity.register("B"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());

        assertEquals(RegistrationResult.FULL, activity.register("C"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());
        assertEquals(Set.of("A", "B"), activity.getRegisteredUserIds());
    }

    @Test
    @DisplayName("南山店咖啡拉花课：30 人报名成功，第 31 人被拒")
    void thirtyUsersSucceedAndThirtyFirstIsRejected() {
        Activity latteArt = new Activity("ACT-NS-001", "启行南山店咖啡拉花课", 30);

        for (int i = 1; i <= 30; i++) {
            String userId = String.format("U%02d", i);
            assertEquals(RegistrationResult.REGISTERED, latteArt.register(userId));
        }

        assertEquals(30, latteArt.getRegisteredCount());
        assertEquals(0, latteArt.getRemainingCapacity());
        assertEquals(RegistrationResult.FULL, latteArt.register("U31"));
        assertEquals(30, latteArt.getRegisteredCount());
        assertEquals(0, latteArt.getRemainingCapacity());
        assertFalse(latteArt.isRegistered("U31"));
    }

    @Test
    @DisplayName("满员后已报名用户再次报名，应返回已报名而不是已满")
    void alreadyRegisteredUserRetryingWhenFullStillReturnsAlreadyRegistered() {
        Activity activity = new Activity("ACT-NS-002", "满员重试测试", 2);
        assertEquals(RegistrationResult.REGISTERED, activity.register("A"));
        assertEquals(RegistrationResult.REGISTERED, activity.register("B"));

        assertEquals(RegistrationResult.ALREADY_REGISTERED, activity.register("A"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());
    }

    @Test
    @DisplayName("同一用户取消两次只释放一次名额，未报名用户取消不改变名额")
    void cancelTwiceOnlyReleasesOnce() {
        Activity activity = new Activity("ACT-NS-003", "重复取消测试", 2);
        activity.register("A");
        activity.register("B");

        assertEquals(CancellationResult.CANCELLED, activity.cancel("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());
        assertFalse(activity.isRegistered("A"));

        assertEquals(CancellationResult.NOT_REGISTERED, activity.cancel("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());

        assertEquals(CancellationResult.NOT_REGISTERED, activity.cancel("Z"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());
    }

    @Test
    @DisplayName("用户取消后可以重新报名并再次占用名额")
    void userCanReRegisterAfterCancelling() {
        Activity activity = new Activity("ACT-NS-004", "取消重报测试", 2);
        activity.register("A");
        activity.register("B");

        assertEquals(CancellationResult.CANCELLED, activity.cancel("A"));
        assertEquals(RegistrationResult.REGISTERED, activity.register("A"));
        assertTrue(activity.isRegistered("A"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());
    }

    @Test
    @DisplayName("用户 ID 会自动去除首尾空格，避免同一用户绕过判重")
    void userIdIsTrimmedBeforeDeduplication() {
        Activity activity = new Activity("ACT-NS-005", "空格归一化测试", 2);

        assertEquals(RegistrationResult.REGISTERED, activity.register("  U01  "));
        assertEquals(RegistrationResult.ALREADY_REGISTERED, activity.register("U01"));
        assertTrue(activity.isRegistered(" U01"));
        assertEquals(CancellationResult.CANCELLED, activity.cancel("U01 "));
        assertEquals(0, activity.getRegisteredCount());
    }

    @Test
    @DisplayName("非法活动参数或空用户 ID 会抛出 IllegalArgumentException")
    void invalidArgumentsThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Activity("", "标题", 1));
        assertThrows(IllegalArgumentException.class, () -> new Activity("ACT-1", "   ", 1));
        assertThrows(IllegalArgumentException.class, () -> new Activity("ACT-1", "标题", 0));
        assertThrows(IllegalArgumentException.class, () -> new Activity("ACT-1", "标题", -5));

        Activity activity = new Activity("ACT-1", "合法活动", 2);
        assertThrows(IllegalArgumentException.class, () -> activity.register(null));
        assertThrows(IllegalArgumentException.class, () -> activity.register("   "));
        assertThrows(IllegalArgumentException.class, () -> activity.cancel(""));
        assertThrows(IllegalArgumentException.class, () -> activity.isRegistered("  "));
    }

    @Test
    @DisplayName("查询返回的报名集合为只读快照，外部修改不影响内部状态")
    void returnedRegisteredUserSetIsUnmodifiable() {
        Activity activity = new Activity("ACT-NS-006", "只读集合测试", 2);
        activity.register("A");

        Set<String> snapshot = activity.getRegisteredUserIds();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("B"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());
    }

    @Test
    @DisplayName("活动满员后取消报名，第三人可补报且不影响其他用户")
    void thirdUserCanRegisterAfterCancellation() {
        Activity activity = new Activity("ACT-NS-007", "补报场景测试", 2);

        assertEquals(RegistrationResult.REGISTERED, activity.register("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());
        assertTrue(activity.isRegistered("A"));

        assertEquals(RegistrationResult.REGISTERED, activity.register("B"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());
        assertTrue(activity.isRegistered("B"));

        assertEquals(CancellationResult.CANCELLED, activity.cancel("A"));
        assertEquals(1, activity.getRegisteredCount());
        assertEquals(1, activity.getRemainingCapacity());
        assertFalse(activity.isRegistered("A"));

        assertEquals(RegistrationResult.REGISTERED, activity.register("C"));
        assertEquals(2, activity.getRegisteredCount());
        assertEquals(0, activity.getRemainingCapacity());
        assertFalse(activity.isRegistered("A"));
        assertTrue(activity.isRegistered("B"));
        assertTrue(activity.isRegistered("C"));

        assertEquals(Set.of("B", "C"), activity.getRegisteredUserIds());
    }
}
