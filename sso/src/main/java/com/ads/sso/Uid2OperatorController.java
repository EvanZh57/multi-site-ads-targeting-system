package com.ads.sso;

import com.ads.common.Contracts;
import com.ads.common.Jwt;
import com.ads.common.Uid2;
import com.ads.common.Uid2Identity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * UID2 算子（服务端到服务端）：把邮箱或手机号换算成跨站一致的 uid2 哈希，
 * 返回一个签名的 uid2_token。消费站点用它来识别同一用户，原始邮箱手机号不出算子。
 */
@RestController
@RequestMapping("/api/uid2")
public class Uid2OperatorController {

    private static final long TTL_SECONDS = 30L * 24 * 3600;

    private final ConsumerIdentityRepo repo;

    public Uid2OperatorController(ConsumerIdentityRepo repo) {
        this.repo = repo;
    }

    @PostMapping("/token")
    public Map<String, Object> token(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                     @RequestBody Map<String, Object> body) {
        if (apiKey == null || !Contracts.SITE_API_KEYS.contains(apiKey)) {
            return Map.of("ok", false, "error", "无效会员密钥");
        }
        Object v = body.get("emailOrPhone");
        String emailOrPhone = v == null ? "" : String.valueOf(v);
        Uid2.Normalized n = Uid2.normalize(emailOrPhone);
        if (n == null) {
            return Map.of("ok", false, "error", "邮箱或手机号格式不正确");
        }
        String uid2 = Uid2.rawUid2(Contracts.UID2_SECRET, n);
        String label = Uid2.maskedDisplay(n.type(), emailOrPhone);
        if (repo.findByUid2(uid2) == null) {
            repo.save(new ConsumerIdentity(uid2, n.type(), label));
        }
        String token = Jwt.sign(new Uid2Identity(uid2, n.type(), label).toClaims(),
                Contracts.UID2_SECRET, TTL_SECONDS);
        return Map.of("ok", true, "uid2Token", token, "uid2", uid2, "label", label);
    }
}
