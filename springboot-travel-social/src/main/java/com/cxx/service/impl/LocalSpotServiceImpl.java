package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.LocalGuideCert;
import com.cxx.entity.LocalSpot;
import com.cxx.entity.User;
import com.cxx.mapper.LocalGuideCertMapper;
import com.cxx.mapper.LocalSpotMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.service.LocalSpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocalSpotServiceImpl implements LocalSpotService {

    private final LocalSpotMapper     localSpotMapper;
    private final LocalGuideCertMapper localGuideCertMapper;
    private final UserMapper          userMapper;

    // 类别中文映射
    private static final Map<String, String> CATEGORY_LABEL = new HashMap<>();
    static {
        CATEGORY_LABEL.put("natural",  "自然");
        CATEGORY_LABEL.put("culture",  "人文");
        CATEGORY_LABEL.put("food",     "美食");
        CATEGORY_LABEL.put("art",      "艺术");
        CATEGORY_LABEL.put("market",   "市集");
        CATEGORY_LABEL.put("other",    "其他");
    }

    @Override
    public Map<String, Object> search(String city, String keyword, String category,
                                      int limit, boolean featuredOnly) {
        if (limit <= 0 || limit > 20) limit = 5;

        LambdaQueryWrapper<LocalSpot> wrapper = new LambdaQueryWrapper<LocalSpot>()
            .eq(LocalSpot::getIsActive, 1);

        if (city != null && !city.isEmpty()) {
            wrapper.eq(LocalSpot::getCity, city);
        }
        if (featuredOnly) {
            wrapper.eq(LocalSpot::getIsFeatured, 1);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(LocalSpot::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(LocalSpot::getName, keyword)
                .or().like(LocalSpot::getDescription, keyword)
                .or().like(LocalSpot::getTips, keyword));
        }

        wrapper.orderByDesc(LocalSpot::getIsFeatured)
               .orderByDesc(LocalSpot::getQualityScore)
               .orderByDesc(LocalSpot::getViewCount)
               .last("LIMIT " + limit);

        List<LocalSpot> spots = localSpotMapper.selectList(wrapper);

        // 查询总数（不限 limit）
        LambdaQueryWrapper<LocalSpot> countWrapper = new LambdaQueryWrapper<LocalSpot>()
            .eq(LocalSpot::getIsActive, 1);
        if (city != null && !city.isEmpty()) countWrapper.eq(LocalSpot::getCity, city);
        long total = localSpotMapper.selectCount(countWrapper);

        // 组装 items
        List<Map<String, Object>> items = new ArrayList<>();
        StringBuilder aiCtxBuilder = new StringBuilder();
        if (city != null && !city.isEmpty()) {
            aiCtxBuilder.append("以下是本平台本地达人推荐的").append(city).append("小众地点：\n");
        } else {
            aiCtxBuilder.append("以下是本平台本地达人私藏推荐地点：\n");
        }

        int idx = 1;
        for (LocalSpot spot : spots) {
            // 查询推荐达人信息
            Map<String, Object> sourceUser = new LinkedHashMap<>();
            if (spot.getSourceUserId() != null) {
                // 查认证信息
                LocalGuideCert cert = localGuideCertMapper.selectOne(
                    new LambdaQueryWrapper<LocalGuideCert>()
                        .eq(LocalGuideCert::getUserId, spot.getSourceUserId())
                        .eq(LocalGuideCert::getCity, spot.getCity())
                        .eq(LocalGuideCert::getStatus, 1)
                        .last("LIMIT 1")
                );
                boolean isCertified = cert != null;
                try {
                    User u = userMapper.selectById(spot.getSourceUserId());
                    if (u != null) {
                        sourceUser.put("userId", u.getId());
                        sourceUser.put("name", u.getUsername() != null ? u.getUsername() : "本地达人");
                        sourceUser.put("isCertified", isCertified);
                        sourceUser.put("certLevel", isCertified ? cert.getCertLevel() : 0);
                    }
                } catch (Exception ignored) {}
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id",            spot.getId());
            item.put("name",          spot.getName());
            item.put("city",          spot.getCity());
            item.put("address",       spot.getAddress());
            item.put("description",   spot.getDescription());
            item.put("tips",          spot.getTips());
            item.put("bestSeason",    spot.getBestSeason());
            item.put("imageUrl",      spot.getImageUrl() != null ? spot.getImageUrl() : "");
            item.put("category",      spot.getCategory());
            item.put("categoryLabel", CATEGORY_LABEL.getOrDefault(spot.getCategory(), "其他"));
            item.put("qualityScore",  spot.getQualityScore());
            item.put("isVerified",    spot.getIsVerified() == 1);
            item.put("isFeatured",    spot.getIsFeatured() == 1);
            item.put("sourceBlogId",  spot.getSourceBlogId());
            item.put("sourceUser",    sourceUser.isEmpty() ? null : sourceUser);
            items.add(item);

            // 构建 aiContext 文本
            aiCtxBuilder.append(idx++).append(".【").append(spot.getName()).append("】");
            if (spot.getAddress() != null) aiCtxBuilder.append("(").append(spot.getAddress()).append(") ");
            String desc = spot.getDescription();
            if (desc != null && desc.length() > 60) desc = desc.substring(0, 60) + "...";
            aiCtxBuilder.append(desc != null ? desc : "");
            if (spot.getTips() != null) aiCtxBuilder.append(" tips：").append(spot.getTips());
            aiCtxBuilder.append("\n");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total",     total);
        result.put("items",     items);
        result.put("aiContext", aiCtxBuilder.toString().trim());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> applyGuide(Long userId, String city, String intro, List<Long> blogIds) {
        // 检查是否已申请
        LocalGuideCert existing = localGuideCertMapper.selectOne(
            new LambdaQueryWrapper<LocalGuideCert>()
                .eq(LocalGuideCert::getUserId, userId)
                .eq(LocalGuideCert::getCity, city)
        );
        if (existing != null) {
            String statusMsg;
            switch (existing.getStatus()) {
                case 0: statusMsg = "您已提交申请，正在审核中，请耐心等待"; break;
                case 1: statusMsg = "您已是该城市的认证本地向导！"; break;
                default: statusMsg = "您的认证已撤销，如需重新申请请联系客服"; break;
            }
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("alreadyApplied", true);
            r.put("status", existing.getStatus());
            r.put("message", statusMsg);
            return r;
        }

        LocalGuideCert cert = new LocalGuideCert();
        cert.setUserId(userId);
        cert.setCity(city);
        cert.setIntro(intro);
        cert.setCertLevel(1);
        cert.setStatus(0); // 审核中
        cert.setApplyTime(new Date());
        localGuideCertMapper.insert(cert);

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("alreadyApplied", false);
        r.put("status", 0);
        r.put("message", "申请成功！运营团队将在3个工作日内完成审核，结果将通过站内消息通知您");
        r.put("certId", cert.getId());
        return r;
    }

    @Override
    public Map<String, Object> getGuideStatus(Long userId) {
        List<LocalGuideCert> certs = localGuideCertMapper.selectList(
            new LambdaQueryWrapper<LocalGuideCert>()
                .eq(LocalGuideCert::getUserId, userId)
        );
        Map<String, Object> result = new LinkedHashMap<>();
        if (certs == null || certs.isEmpty()) {
            result.put("hasApplied", false);
            result.put("certifications", Collections.emptyList());
            return result;
        }
        result.put("hasApplied", true);
        List<Map<String, Object>> certList = certs.stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("certId",    c.getId());
            m.put("city",      c.getCity());
            m.put("status",    c.getStatus());
            m.put("certLevel", c.getCertLevel());
            m.put("statusLabel", certStatusLabel(c.getStatus()));
            m.put("certLevelLabel", certLevelLabel(c.getCertLevel()));
            m.put("applyTime", c.getApplyTime());
            m.put("certTime",  c.getCertTime());
            return m;
        }).collect(Collectors.toList());
        result.put("certifications", certList);
        return result;
    }

    private String certStatusLabel(int status) {
        switch (status) {
            case 0: return "审核中";
            case 1: return "已认证";
            case 2: return "已撤销";
            default: return "未知";
        }
    }

    private String certLevelLabel(int level) {
        switch (level) {
            case 1: return "本地达人";
            case 2: return "资深向导";
            case 3: return "官方推荐";
            default: return "达人";
        }
    }
}
