package com.cxx.service;

import java.util.Map;

public interface BudgetService {

    /**
     * 估算旅行预算
     * @param city    目的地城市
     * @param days    行程天数
     * @param persons 出行人数
     * @param theme   旅行主题（backpacker/couple/family/luxury），默认 couple
     * @return 预算明细 Map（含 breakdown / total / totalPerPerson / aiSummary / savingTips）
     */
    Map<String, Object> estimate(String city, int days, int persons, String theme);
}
