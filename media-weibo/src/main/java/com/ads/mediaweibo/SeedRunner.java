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
        if (repo.count() > 0) return;
        repo.save(new Post("科技大V", "🤖", "刚入了新手机，拍照效果绝了，夜景也清晰 #数码", "📱", 2345, "10分钟前"));
        repo.save(new Post("美食博主", "🍜", "深夜放毒，这碗面太香了，秘诀在汤底 #美食", "🍜", 1980, "32分钟前"));
        repo.save(new Post("健身教练", "💪", "坚持跑步30天，体脂降了3个点，变化看得见 #运动", "🏃", 3210, "1小时前"));
        repo.save(new Post("穿搭达人", "👗", "秋冬卫衣穿搭公式，照着穿不出错 #穿搭", "👕", 1560, "2小时前"));
        repo.save(new Post("影评人", "🎬", "这部新片值得二刷，细节满满 #电影", "🎬", 890, "3小时前"));
        repo.save(new Post("旅行家", "🏔", "周末露营，星空和篝火，快乐就是这么简单 #户外", "⛺", 2780, "5小时前"));
        repo.save(new Post("美妆博主", "💄", "秋冬口红色号推荐，这几支闭眼入 #美妆", "💄", 4320, "昨天"));
        repo.save(new Post("数码控", "🎧", "降噪耳机深度测评，通勤党的福音 #数码", "🎧", 1870, "昨天"));
        repo.save(new Post("美食家", "🍰", "周末烘焙，第一次做戚风蛋糕居然成功了 #烘焙", "🍰", 2450, "2小时前"));
        repo.save(new Post("跑步日记", "🏃", "晨跑第30天，配速终于进了6分钟 #跑步", "🏃", 1560, "4小时前"));
        repo.save(new Post("护肤小白", "🧴", "换季皮肤干到起皮，这瓶乳液救了我 #护肤", "🧴", 980, "昨天"));
        repo.save(new Post("咖啡控", "☕", "手冲入门一个月，终于能拉出稳定的花 #咖啡", "☕", 3210, "3天前"));
        repo.save(new Post("数码达人", "📱", "手机夜景模式实测，暗光环境也能拍出清晰大片 #数码", "📱", 2890, "1小时前"));
        repo.save(new Post("吃货日记", "🍲", "冬天第一顿火锅，毛肚和虾滑必点，蘸料是灵魂 #美食", "🍲", 3450, "40分钟前"));
        repo.save(new Post("跑步俱乐部", "🏃", "晨跑第60天，5公里终于跑进25分钟，坚持真的有回报 #跑步", "🏃", 1980, "3小时前"));
        repo.save(new Post("敏感肌自救", "🧴", "换季皮肤泛红起皮，这套精简护肤流程救了我 #护肤", "🧴", 1210, "5小时前"));
        repo.save(new Post("通勤数码", "🎧", "新入手降噪耳机，地铁里终于能安静听歌了 #数码", "🎧", 2100, "昨天"));
        repo.save(new Post("户外爱好者", "⛰", "周末徒步爬山，山顶的风景值回所有疲惫 #户外", "⛰", 1670, "6小时前"));
    }
}
