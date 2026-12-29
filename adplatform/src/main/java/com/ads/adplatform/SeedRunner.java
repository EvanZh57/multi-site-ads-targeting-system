package com.ads.adplatform;

import com.ads.adplatform.entities.Ad;
import com.ads.adplatform.entities.Member;
import com.ads.adplatform.entities.Operator;
import com.ads.adplatform.entities.Slot;
import com.ads.adplatform.repos.AdRepo;
import com.ads.adplatform.repos.MemberRepo;
import com.ads.adplatform.repos.OperatorRepo;
import com.ads.adplatform.repos.SlotRepo;
import com.ads.common.Contracts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final MemberRepo memberRepo;
    private final OperatorRepo operatorRepo;
    private final SlotRepo slotRepo;
    private final AdRepo adRepo;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomUrl;
    @Value("${app.news.base-url:http://localhost:8083}")
    private String newsUrl;
    @Value("${app.weibo.base-url:http://localhost:8084}")
    private String weiboUrl;
    @Value("${app.douyin.base-url:http://localhost:8085}")
    private String douyinUrl;

    public SeedRunner(MemberRepo memberRepo, OperatorRepo operatorRepo, SlotRepo slotRepo, AdRepo adRepo) {
        this.memberRepo = memberRepo;
        this.operatorRepo = operatorRepo;
        this.slotRepo = slotRepo;
        this.adRepo = adRepo;
    }

    @Override
    public void run(String... args) {
        if (memberRepo.count() == 0) {
            memberRepo.save(new Member("电商商城", Contracts.MEMBER_ECOMMERCE, ecomUrl, "ecom-api-key-2026", true));
            memberRepo.save(new Member("新闻网站", Contracts.MEMBER_MEDIA, newsUrl, "media-news-key-2026", true));
            memberRepo.save(new Member("微博图文", Contracts.MEMBER_MEDIA, weiboUrl, "media-weibo-key-2026", true));
            memberRepo.save(new Member("抖音视频", Contracts.MEMBER_MEDIA, douyinUrl, "media-douyin-key-2026", true));
        }
        if (operatorRepo.count() == 0) {
            Member ecom = memberRepo.findByApiKey("ecom-api-key-2026");
            Member news = memberRepo.findByApiKey("media-news-key-2026");
            Member weibo = memberRepo.findByApiKey("media-weibo-key-2026");
            Member douyin = memberRepo.findByApiKey("media-douyin-key-2026");
            operatorRepo.save(new Operator("admin", Contracts.ROLE_ADMIN, null, "系统管理员"));
            operatorRepo.save(new Operator("merchant1", Contracts.ROLE_ADVERTISER, ecom.id, "电商商家·广告投放商"));
            operatorRepo.save(new Operator("media_news", Contracts.ROLE_SLOT_PROVIDER, news.id, "新闻站·广告位提供者"));
            operatorRepo.save(new Operator("media_weibo", Contracts.ROLE_SLOT_PROVIDER, weibo.id, "微博站·广告位提供者"));
            operatorRepo.save(new Operator("media_douyin", Contracts.ROLE_SLOT_PROVIDER, douyin.id, "抖音站·广告位提供者"));
        }
        if (slotRepo.count() == 0) {
            Member news = memberRepo.findByApiKey("media-news-key-2026");
            Member weibo = memberRepo.findByApiKey("media-weibo-key-2026");
            Member douyin = memberRepo.findByApiKey("media-douyin-key-2026");
            // 广告位 id 依次为 1、2、3、4、5、6（各媒体站 application.yml 里对应配置 slot.ids）
            // 每个媒体站两个位置，位置类型各不相同，体现「位置多样性」。
            slotRepo.save(new Slot(news.id, news.name, "新闻-首页横幅", "首页顶部", "1200x90", 0.01, 0.50));
            slotRepo.save(new Slot(weibo.id, weibo.name, "微博-信息流第3位", "信息流内插", "640x400", 0.02, 0.60));
            slotRepo.save(new Slot(douyin.id, douyin.name, "抖音-视频间插", "视频之间", "375x667", 0.015, 0.55));
            slotRepo.save(new Slot(news.id, news.name, "新闻-列表内插", "文章列表中部", "720x90", 0.008, 0.40));
            slotRepo.save(new Slot(weibo.id, weibo.name, "微博-信息流第8位", "信息流内插", "640x200", 0.012, 0.45));
            slotRepo.save(new Slot(douyin.id, douyin.name, "抖音-开屏", "启动开屏", "375x812", 0.03, 0.80));
        }
        if (adRepo.count() == 0) {
            // 预置多条已通过审核的广告，覆盖电商平台全部 8 个商品类目，方便直接演示「精准」；
            // 也可自行用 merchant1 创建并走审核流程。
            Member ecom = memberRepo.findByApiKey("ecom-api-key-2026");
            Ad a1 = new Ad(ecom.id, "merchant1", "X20 智能手机", "X20 手机 限时直降", "X20 智能手机 128G 大内存 拍照旗舰 限时秒杀", "📱", 1L, "手机数码", 1000, 2.0);
            a1.status = Contracts.AD_APPROVED;
            Ad a2 = new Ad(ecom.id, "merchant1", "玻尿酸补水面膜", "玻尿酸面膜 补水神器", "玻尿酸补水面膜 深层补水 20片装 限时特惠", "💧", 5L, "美妆个护", 800, 1.5);
            a2.status = Contracts.AD_APPROVED;
            Ad a3 = new Ad(ecom.id, "merchant1", "专业跑步鞋", "专业跑步鞋 缓震透气", "专业跑步鞋 缓震回弹 轻量透气 跑步健身", "🏃", 7L, "运动户外", 600, 1.2);
            a3.status = Contracts.AD_APPROVED;
            Ad a4 = new Ad(ecom.id, "merchant1", "纯棉连帽卫衣", "纯棉卫衣 加绒保暖", "纯棉连帽卫衣 百搭宽松 加绒保暖 秋冬必备", "👕", 2L, "服装鞋包", 500, 0.9);
            a4.status = Contracts.AD_APPROVED;
            Ad a5 = new Ad(ecom.id, "merchant1", "每日坚果礼盒", "每日坚果 营养早餐", "每日坚果礼盒 30袋装 营养早餐 健康零食", "🥜", 3L, "食品生鲜", 600, 1.0);
            a5.status = Contracts.AD_APPROVED;
            Ad a6 = new Ad(ecom.id, "merchant1", "机械键盘 87键", "机械键盘 青轴手感", "机械键盘 87键 青轴 热插拔 全键无冲", "⌨️", 4L, "图书文娱", 400, 1.1);
            a6.status = Contracts.AD_APPROVED;
            Ad a7 = new Ad(ecom.id, "merchant1", "智能空气炸锅", "空气炸锅 无油低脂", "智能空气炸锅 无油低脂 一键烹饪 健康美味", "🍟", 6L, "家用电器", 900, 1.8);
            a7.status = Contracts.AD_APPROVED;
            Ad a8 = new Ad(ecom.id, "merchant1", "4K 行车记录仪", "行车记录仪 夜视高清", "4K 行车记录仪 夜视高清 循环录制 出行安心", "📹", 8L, "汽车用品", 500, 0.8);
            a8.status = Contracts.AD_APPROVED;
            adRepo.saveAll(java.util.List.of(a1, a2, a3, a4, a5, a6, a7, a8));
        }
    }
}
