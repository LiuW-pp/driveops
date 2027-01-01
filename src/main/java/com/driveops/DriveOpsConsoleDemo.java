package com.driveops;

import com.driveops.activity.Activity;

/**
 * v0.1.0 最小控制台演示入口（用于直观观察每步结果和断点调试）。
 */
public class DriveOpsConsoleDemo {

    public static void main(String[] args) {
        Activity miniClass = new Activity("ACT-MINI", "南山店迷你拉花体验（容量 2 演示）", 2);
        String[] users = {"A", "A", "B", "C"};
        for (String user : users) {
            System.out.printf("register(%s) -> %s | count=%d, remaining=%d%n",
                    user, miniClass.register(user),
                    miniClass.getRegisteredCount(), miniClass.getRemainingCapacity());
        }

        Activity nanshanLatteArt = new Activity("ACT-NS-001", "启行南山店咖啡拉花课", 30);
        for (int i = 1; i <= 31; i++) {
            String userId = String.format("U%02d", i);
            var result = nanshanLatteArt.register(userId);
            if (i == 1 || i == 30 || i == 31) {
                System.out.printf("南山拉花课 register(%s) -> %s | count=%d, remaining=%d%n",
                        userId, result,
                        nanshanLatteArt.getRegisteredCount(), nanshanLatteArt.getRemainingCapacity());
            }
        }
    }
}
