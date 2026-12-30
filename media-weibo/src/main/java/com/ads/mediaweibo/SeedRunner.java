package com.ads.mediaweibo;

import com.ads.mediaweibo.entities.Post;
import com.ads.mediaweibo.repos.PostRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final PostRepo repo;

    public SeedRunner(PostRepo repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        java.util.List<Post> all = repo.findAll();
        if (!all.isEmpty()) {
            // 旧数据检测：含旧话题标签则重建（话题标签已改版，更贴近生活）
            boolean legacy = all.stream().anyMatch(p -> p.text != null && p.text.contains("#数码"));
            if (!legacy) return;
            repo.deleteAll();
        }
        repo.save(new Post("生活博主", "🤳", "周末去郊外露营，星空和篝火太治愈了 #周末去哪儿", "⛺", 2780, "1小时前"));
        repo.save(new Post("干饭人", "🍚", "每天最纠结的就是中午吃什么，选择困难症又犯了 #今天吃什么", "🍱", 1560, "20分钟前"));
        repo.save(new Post("早八战士", "⏰", "早八人的一天从一杯咖啡开始，续命成功 #早八人", "☕", 2345, "10分钟前"));
        repo.save(new Post("通勤日记", "🚇", "地铁挤成沙丁鱼，通勤一小时是打工人日常 #打工人日常", "🚇", 3210, "8分钟前"));
        repo.save(new Post("城市观察员", "❄️", "今年第一场雪，朋友圈瞬间刷屏了 #初雪", "❄️", 4320, "30分钟前"));
        repo.save(new Post("深夜树洞", "🌙", "深夜突然emo，翻到老照片有点想家 #深夜emo", "🌙", 1980, "2小时前"));
        repo.save(new Post("记录美好", "🌰", "下班路上遇到卖糖炒栗子的，热乎乎的，是今天的小确幸 #小确幸", "🌰", 1210, "40分钟前"));
        repo.save(new Post("铲屎官", "🐱", "我家猫又把纸箱拆了，但看它睡那么香就不忍心骂 #猫咪日常", "🐱", 2890, "1小时前"));
        repo.save(new Post("奶茶星人", "🧋", "冬天的第一杯奶茶，珍珠加满，快乐翻倍 #奶茶续命", "🧋", 2450, "15分钟前"));
        repo.save(new Post("火锅爱好者", "🍲", "降温了，火锅走起，毛肚虾滑必点 #火锅自由", "🍲", 3450, "50分钟前"));
        repo.save(new Post("城市漫游者", "📚", "周末citywalk，发现一家藏在巷子里的书店 #citywalk", "📚", 890, "3小时前"));
        repo.save(new Post("想家的人", "🍖", "周末回家，妈妈做的红烧肉还是小时候的味道 #回家吃饭", "🍖", 3210, "昨天"));
        repo.save(new Post("健身打卡", "🏋", "健身打卡第21天，镜子里的自己终于有了变化 #健身打卡", "💪", 1980, "2小时前"));
        repo.save(new Post("夜跑爱好者", "🏃", "夜跑5公里，出完汗整个人都轻松了 #夜跑", "🏃", 1560, "昨天"));
        repo.save(new Post("考研人", "📖", "图书馆从早到晚，今年一定考研上岸 #考研上岸", "📖", 2780, "4小时前"));
        repo.save(new Post("怕冷星人", "🧥", "突然降温，秋裤终于派上用场了 #降温了", "🧥", 980, "1小时前"));
        repo.save(new Post("晒太阳的人", "☀️", "冬日暖阳下晒太阳，猫咪和我都不想动 #冬日暖阳", "☀️", 1870, "3小时前"));
        repo.save(new Post("耳机依赖", "🎧", "通勤路上耳机循环一首歌，是今天的精神支柱 #通勤路上", "🎧", 2100, "昨天"));
    }
}
