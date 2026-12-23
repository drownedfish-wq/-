package com.cxx.controller;

import com.cxx.entity.Goods;
import com.cxx.entity.R;
import com.cxx.service.DeepSeekService;
import com.cxx.service.GoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Agent 商城控制器
 * 入口：/api/agent/shop/*
 *
 *   - assistant  商城客服助手（DeepSeek 生成，注入商城规则）
 *   - recommend  商品推荐（注入本地商品数据 → DeepSeek 推荐）
 *
 * 复用 GoodsService（本地商品数据） + DeepSeekService（生成）。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/shop")
@RequiredArgsConstructor
public class AgentShopController {

    private final GoodsService goodsService;
    private final DeepSeekService deepSeekService;

    /** 商城客服助手：POST /api/agent/shop/assistant {userId, message, context?} */
    @PostMapping("/assistant")
    public R assistant(@RequestBody Map<String, Object> req) {
        try {
            String message = strVal(req, "message");
            if (message == null || message.trim().isEmpty()) {
                return R.error("消息不能为空");
            }

            String systemPrompt = "你是「步履不停」小程序的商城客服助手。"
                    + "请用友好、专业的中文回答用户的商城相关咨询（商品、积分兑换、订单、售后等）。"
                    + "如涉及具体商品，请引导用户提供更多信息，不要编造商品价格和库存。";

            String reply = deepSeekService.chat(systemPrompt, message);

            Map<String, Object> data = new HashMap<>();
            data.put("response", reply);
            return R.success(data);
        } catch (Exception e) {
            log.error("商城客服助手失败", e);
            return R.error("客服助手失败：" + e.getMessage());
        }
    }

    /** 商品推荐：POST /api/agent/shop/recommend {userId, message, context?} */
    @PostMapping("/recommend")
    public R recommend(@RequestBody Map<String, Object> req) {
        try {
            String message = strVal(req, "message");
            if (message == null || message.trim().isEmpty()) {
                return R.error("消息不能为空");
            }

            // 注入本地商品数据（最多 20 条，避免 token 过长）
            List<Goods> goods = goodsService.list();
            String goodsContext = goods.stream()
                    .limit(20)
                    .map(g -> "ID=" + g.getId() + " 名称=" + g.getGoodsDesc()
                            + " 类型=" + g.getGoodsType() + " 价格=" + g.getPrice()
                            + (g.getUnit() != null ? g.getUnit() : "") + " 库存=" + g.getStock())
                    .collect(Collectors.joining("\n"));

            String systemPrompt = "你是「步履不停」小程序的商城导购助手。"
                    + "以下是当前可推荐的商品列表（积分商城）：\n" + goodsContext + "\n\n"
                    + "请根据用户需求，从上述商品中推荐合适的，并说明推荐理由（结合价格和库存）。"
                    + "不要编造列表中不存在的商品。用自然的中文回答。";

            String reply = deepSeekService.chat(systemPrompt, message);

            Map<String, Object> data = new HashMap<>();
            data.put("response", reply);
            data.put("goodsCount", goods != null ? goods.size() : 0);
            return R.success(data);
        } catch (Exception e) {
            log.error("商品推荐失败", e);
            return R.error("商品推荐失败：" + e.getMessage());
        }
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }
}
