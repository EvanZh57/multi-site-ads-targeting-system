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
        if (repo.count() > 0) return;
        repo.save(new Video("手机夜景拍照教程，三招拍出大片", "摄影小王", "📱", 123000, "刚刚"));
        repo.save(new Video("30秒学会一道硬菜，好吃到舔盘", "美食老张", "🍳", 89000, "5分钟前"));
        repo.save(new Video("跑步前必做的5个热身动作", "健身教练", "🏃", 156000, "20分钟前"));
        repo.save(new Video("秋季穿搭指南，显瘦又高级", "时尚小美", "🧥", 221000, "1小时前"));
        repo.save(new Video("露营装备开箱，性价比之王", "户外老李", "⛺", 67000, "2小时前"));
        repo.save(new Video("秋冬口红试色合集，黄皮救星", "美妆达人", "💄", 184000, "3小时前"));
        repo.save(new Video("行车记录仪怎么选？记住3个关键点", "汽车老赵", "📹", 32000, "6小时前"));
        repo.save(new Video("耳机降噪实测，地铁里也能安静听歌", "数码评测", "🎧", 98000, "昨天"));
        repo.save(new Video("五分钟快手早餐，上班族也能吃得好", "美食小厨", "🍳", 142000, "30分钟前"));
        repo.save(new Video("新手瑜伽入门，8个动作打开身体", "瑜伽教练", "🧘", 75000, "2小时前"));
        repo.save(new Video("秋冬护肤三件套，锁水不踩雷", "护肤达人", "🧴", 113000, "昨天"));
        repo.save(new Video("手冲咖啡教程，在家做精品咖啡", "咖啡师阿哲", "☕", 56000, "3天前"));
        repo.save(new Video("手机剪辑入门教程，三步剪出高级感", "剪辑老师", "🎬", 87000, "10分钟前"));
        repo.save(new Video("冬季护肤重点，锁水保湿不踩雷", "护肤达人", "🧴", 132000, "25分钟前"));
        repo.save(new Video("家用健身操30分钟，燃脂又解压", "健身教练", "💪", 198000, "1小时前"));
        repo.save(new Video("网红餐厅探店，人均50吃到扶墙", "美食探店", "🍜", 146000, "2小时前"));
        repo.save(new Video("国产旗舰手机横评，哪款更值得买", "数码评测", "📱", 165000, "4小时前"));
        repo.save(new Video("周末露营vlog，和朋友们看星星", "户外博主", "⛺", 94000, "昨天"));
    }
}
