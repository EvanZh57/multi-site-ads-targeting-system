package com.ads.common;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 点赞去重的小工具：内容上的点赞用户以逗号分隔的 uid2 字符串存储，
 * 用伪匿名身份 uid2 记录谁点过赞，实现「一人一赞、可取消」。
 */
public final class Likes {

    private Likes() {}

    public static Set<String> parse(String likedUids) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        if (likedUids == null || likedUids.isBlank()) return set;
        for (String u : likedUids.split(",")) {
            if (!u.isBlank()) set.add(u.trim());
        }
        return set;
    }

    public static String join(Set<String> set) {
        return String.join(",", set);
    }

    public static boolean contains(String likedUids, String uid2) {
        return uid2 != null && parse(likedUids).contains(uid2);
    }
}
