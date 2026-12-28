package com.ads.medianews;

import com.ads.medianews.entities.Article;
import com.ads.medianews.repos.ArticleRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final ArticleRepo repo;

    public SeedRunner(ArticleRepo repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.save(new Article("人工智能大会今日开幕，多款新品集中亮相", "本届大会聚焦大模型与智能硬件，数十家企业发布最新产品，现场互动体验火爆。", "科技", "张记者", "09:30"));
        repo.save(new Article("全国多地迎来降温，请注意添衣保暖", "受冷空气影响，多地气温下降明显，气象部门提醒公众出行注意防寒。", "天气", "李记者", "08:15"));
        repo.save(new Article("国足世预赛逆转取胜，晋级希望大增", "凭借下半场两粒进球，国足主场逆转对手，积分榜排名上升。", "体育", "王记者", "22:40"));
        repo.save(new Article("新款折叠屏手机发布，定价引热议", "新机搭载新一代铰链与影像系统，起售价公布后网友讨论热烈。", "科技", "张记者", "20:05"));
        repo.save(new Article("央行宣布降准，释放长期资金约万亿元", "此次降准旨在保持流动性合理充裕，支持实体经济发展。", "财经", "赵记者", "18:20"));
        repo.save(new Article("高校食堂推出平价套餐，获学生好评", "多所高校推出两荤一素平价套餐，保障学生就餐需求。", "社会", "陈记者", "12:10"));
        repo.save(new Article("暑期档票房创历史新高，多部影片领跑", "今年暑期档总票房突破纪录，科幻与喜剧题材表现亮眼。", "娱乐", "刘记者", "16:45"));
        repo.save(new Article("新能源车销量持续攀升，渗透率再创新高", "最新数据显示新能源乘用车渗透率过半，市场竞争进一步加剧。", "汽车", "周记者", "11:00"));
    }
}
