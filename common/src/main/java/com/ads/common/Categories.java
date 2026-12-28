package com.ads.common;

import java.util.List;

/** 全站共享的商品类目字典（参考数据，非用户数据）。 */
public final class Categories {

    public record Category(long id, String name, String keywords) {}

    public static final List<Category> ALL = List.of(
            new Category(1, "手机数码", "手机 数码 电脑 相机 耳机 平板 笔记本"),
            new Category(2, "服装鞋包", "服装 鞋 包 服饰 穿搭 卫衣 牛仔裤"),
            new Category(3, "食品生鲜", "食品 零食 生鲜 水果 饮料 咖啡 坚果"),
            new Category(4, "图书文娱", "图书 书籍 音乐 电影 文具 小说 漫画"),
            new Category(5, "美妆个护", "美妆 护肤 口红 面膜 洗护 香水 精华"),
            new Category(6, "家用电器", "家电 冰箱 洗衣机 空调 电视 吸尘器 电饭煲"),
            new Category(7, "运动户外", "运动 健身 跑步 户外 瑜伽 篮球 帐篷"),
            new Category(8, "汽车用品", "汽车 车载 轮胎 配件 行车记录仪 坐垫")
    );

    private Categories() {}

    public static Category byId(long id) {
        return ALL.stream().filter(c -> c.id() == id).findFirst().orElse(ALL.get(0));
    }

    public static String name(long id) {
        return byId(id).name();
    }
}
