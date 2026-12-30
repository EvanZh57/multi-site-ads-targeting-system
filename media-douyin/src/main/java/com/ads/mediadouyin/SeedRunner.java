package com.ads.mediadouyin;

import com.ads.mediadouyin.entities.Video;
import com.ads.mediadouyin.repos.VideoRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final VideoRepo repo;

    public SeedRunner(VideoRepo repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        // 迁移：为无分区的旧视频补充分区
        java.util.List<Video> all = repo.findAll();
        if (!all.isEmpty() && all.stream().anyMatch(v -> v.category == null || v.category.isBlank())) {
            for (Video v : all) {
                v.category = categoryOf(v.title);
                repo.save(v);
            }
            return;
        }
        if (!all.isEmpty()) return;
        repo.save(new Video("手机夜景拍照教程，三招拍出大片", "摄影小王", "📱", 123000, "刚刚", "影像"));
        repo.save(new Video("30秒学会一道硬菜，好吃到舔盘", "美食老张", "🍳", 89000, "5分钟前", "美食"));
        repo.save(new Video("跑步前必做的5个热身动作", "健身教练", "🏃", 156000, "20分钟前", "健身"));
        repo.save(new Video("秋季穿搭指南，显瘦又高级", "时尚小美", "🧥", 221000, "1小时前", "穿搭"));
        repo.save(new Video("露营装备开箱，性价比之王", "户外老李", "⛺", 67000, "2小时前", "户外"));
        repo.save(new Video("秋冬口红试色合集，黄皮救星", "美妆达人", "💄", 184000, "3小时前", "美妆"));
        repo.save(new Video("行车记录仪怎么选？记住3个关键点", "汽车老赵", "📹", 32000, "6小时前", "数码"));
        repo.save(new Video("耳机降噪实测，地铁里也能安静听歌", "数码评测", "🎧", 98000, "昨天", "数码"));
        repo.save(new Video("五分钟快手早餐，上班族也能吃得好", "美食小厨", "🍳", 142000, "30分钟前", "美食"));
        repo.save(new Video("新手瑜伽入门，8个动作打开身体", "瑜伽教练", "🧘", 75000, "2小时前", "健身"));
        repo.save(new Video("秋冬护肤三件套，锁水不踩雷", "护肤达人", "🧴", 113000, "昨天", "美妆"));
        repo.save(new Video("手冲咖啡教程，在家做精品咖啡", "咖啡师阿哲", "☕", 56000, "3天前", "美食"));
        repo.save(new Video("手机剪辑入门教程，三步剪出高级感", "剪辑老师", "🎬", 87000, "10分钟前", "影像"));
        repo.save(new Video("冬季护肤重点，锁水保湿不踩雷", "护肤达人", "🧴", 132000, "25分钟前", "美妆"));
        repo.save(new Video("家用健身操30分钟，燃脂又解压", "健身教练", "💪", 198000, "1小时前", "健身"));
        repo.save(new Video("网红餐厅探店，人均50吃到扶墙", "美食探店", "🍜", 146000, "2小时前", "美食"));
        repo.save(new Video("国产旗舰手机横评，哪款更值得买", "数码评测", "📱", 165000, "4小时前", "数码"));
        repo.save(new Video("周末露营vlog，和朋友们看星星", "户外博主", "⛺", 94000, "昨天", "户外"));
    }

    /** 根据标题关键词推断视频分区，用于旧数据迁移。 */
    private static String categoryOf(String title) {
        if (title.contains("拍照") || title.contains("摄影") || title.contains("剪辑")) return "影像";
        if (title.contains("菜") || title.contains("早餐") || title.contains("咖啡") || title.contains("餐厅") || title.contains("探店")) return "美食";
        if (title.contains("热身") || title.contains("瑜伽") || title.contains("健身操") || title.contains("跑步")) return "健身";
        if (title.contains("穿搭")) return "穿搭";
        if (title.contains("口红") || title.contains("护肤") || title.contains("锁水") || title.contains("保湿") || title.contains("美妆")) return "美妆";
        if (title.contains("露营") || title.contains("户外")) return "户外";
        if (title.contains("行车") || title.contains("耳机") || title.contains("手机") || title.contains("数码") || title.contains("降噪") || title.contains("旗舰")) return "数码";
        return "其他";
    }
}
