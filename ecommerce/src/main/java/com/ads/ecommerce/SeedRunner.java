package com.ads.ecommerce;

import com.ads.common.Categories;
import com.ads.ecommerce.entities.Merchant;
import com.ads.ecommerce.entities.Product;
import com.ads.ecommerce.repos.MerchantRepo;
import com.ads.ecommerce.repos.ProductRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final ProductRepo productRepo;
    private final MerchantRepo merchantRepo;

    public SeedRunner(ProductRepo productRepo, MerchantRepo merchantRepo) {
        this.productRepo = productRepo;
        this.merchantRepo = merchantRepo;
    }

    @Override
    public void run(String... args) {
        if (merchantRepo.count() == 0) {
            merchantRepo.save(new Merchant("merchant1", "优选百货旗舰店"));
        }
        if (productRepo.count() == 0) {
            seed("手机数码");
            seed("服装鞋包");
            seed("食品生鲜");
            seed("图书文娱");
            seed("美妆个护");
            seed("家用电器");
            seed("运动户外");
            seed("汽车用品");
            Categories.Category c1 = Categories.byId(1L);
            productRepo.save(new Product("智能手表 Pro", c1.id(), c1.name(), 1299, "血氧监测 运动记录 两周续航", "⌚", 1200));
            Categories.Category c5 = Categories.byId(5L);
            productRepo.save(new Product("氨基酸洗面奶", c5.id(), c5.name(), 59, "温和清洁 敏感肌可用", "🧴", 2900));
            Categories.Category c7 = Categories.byId(7L);
            productRepo.save(new Product("加厚防滑瑜伽垫", c7.id(), c7.name(), 89, "加厚防滑 静音减震", "🧘", 800));
            Categories.Category c6 = Categories.byId(6L);
            productRepo.save(new Product("智能空气炸锅", c6.id(), c6.name(), 399, "无油低脂 一键烹饪", "🍟", 1500));
        }
    }

    private void seed(String catName) {
        Categories.Category c = Categories.ALL.stream().filter(x -> x.name().equals(catName)).findFirst().orElse(Categories.ALL.get(0));
        String[][] items = switch (catName) {
            case "手机数码" -> new String[][]{{"X20 智能手机", "2999", "128G 大内存 拍照旗舰 骁龙芯片", "📱", "5000"},
                    {"无线降噪耳机", "699", "主动降噪 30小时续航 蓝牙5.3", "🎧", "3200"}};
            case "服装鞋包" -> new String[][]{{"纯棉连帽卫衣", "199", "百搭宽松 加绒保暖", "👕", "2100"},
                    {"复古帆布鞋", "259", "经典百搭 透气舒适", "👟", "1800"}};
            case "食品生鲜" -> new String[][]{{"云南精品咖啡豆", "89", "现磨醇香 中度烘焙 500g", "☕", "900"},
                    {"每日坚果礼盒", "129", "30袋装 营养早餐", "🥜", "2600"}};
            case "图书文娱" -> new String[][]{{"Java 核心技术 第12版", "128", "经典编程教材 入门到进阶", "📚", "1500"},
                    {"机械键盘 87键", "399", "青轴 热插拔 全键无冲", "⌨️", "700"}};
            case "美妆个护" -> new String[][]{{"玻尿酸补水面膜", "79", "深层补水 20片装", "💧", "4800"},
                    {"丝绒哑光口红", "159", "持久显色 不沾杯", "💄", "3600"}};
            case "家用电器" -> new String[][]{{"变频空调 1.5匹", "3299", "一级能效 静音节能", "❄️", "800"},
                    {"智能电饭煲", "499", "预约精煮 24小时保温", "🍚", "1900"}};
            case "运动户外" -> new String[][]{{"专业跑步鞋", "599", "缓震回弹 轻量透气", "🏃", "2300"},
                    {"便携露营帐篷", "399", "双层防雨 3-4人", "⛺", "600"}};
            default -> new String[][]{{"4K 行车记录仪", "459", "夜视高清 循环录制", "📹", "1100"},
                    {"记忆棉汽车坐垫", "199", "透气护腰 四季通用", "🚗", "1400"}};
        };
        for (String[] it : items) {
            productRepo.save(new Product(it[0], c.id(), c.name(), Double.parseDouble(it[1]), it[2], it[3], Long.parseLong(it[4])));
        }
    }
}
