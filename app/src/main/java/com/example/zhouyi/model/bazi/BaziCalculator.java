package com.example.zhouyi.model.bazi;

import com.beihang.zhouyi.model.util.CalendarUtils;
import com.beihang.zhouyi.model.util.LunarUtils;
import com.alibaba.fastjson.JSONObject;

/**
 * 八字排盘核心算法（匹配PRD“精准排盘”要求）
 */
public class BaziCalculator {
    /**
     * 生成八字结果
     * @param birthJson 出生信息（日期、时间、是否农历、经纬度）
     * @return 八字排盘结果
     */
    public BaziResult calculateBazi(String birthJson) {
        JSONObject birthData = JSONObject.parseObject(birthJson);

        // 1. 公农历切换（PRD用户交互设计）
        String inputDate = birthData.getString("date");
        boolean isLunar = birthData.getBooleanValue("isLunar");
        String solarDate = isLunar ? LunarUtils.lunarToSolar(inputDate) : inputDate;

        // 2. 真太阳时校正（PRD后台算法流程）
        String inputTime = birthData.getString("time");
        double latitude = birthData.getDoubleValue("latitude");
        double longitude = birthData.getDoubleValue("longitude");
        String trueSolarTime = CalendarUtils.correctTrueSolarTime(solarDate, inputTime, latitude, longitude);

        // 3. 排四柱（年、月、日、时干支）
        String yearGanZhi = CalendarUtils.getYearGanZhi(solarDate);
        String monthGanZhi = CalendarUtils.getMonthGanZhi(solarDate, trueSolarTime);
        String dayGanZhi = CalendarUtils.getDayGanZhi(solarDate);
        String hourGanZhi = CalendarUtils.getHourGanZhi(trueSolarTime);

        // 4. 计算五行旺衰、十神（PRD结果可视化优先级）
        FiveElements fiveElements = calculateFiveElements(yearGanZhi, monthGanZhi, dayGanZhi, hourGanZhi);
        TenGod tenGod = calculateTenGod(dayGanZhi, yearGanZhi, monthGanZhi, hourGanZhi);

        // 5. 计算大运流年
        DaYun daYun = CalendarUtils.calculateDaYun(solarDate, trueSolarTime);

        // 6. 封装结果
        BaziResult result = new BaziResult();
        result.setSiZhu(yearGanZhi + " " + monthGanZhi + " " + dayGanZhi + " " + hourGanZhi);
        result.setFiveElements(fiveElements);
        result.setTenGod(tenGod);
        result.setDaYun(daYun);

        return result;
    }

    /**
     * 五行旺衰计算
     */
    private FiveElements calculateFiveElements(String... ganZhiList) {
        FiveElements elements = new FiveElements();
        for (String ganZhi : ganZhiList) {
            String wuxing = GanZhiDict.getWuxing(ganZhi);
            switch (wuxing) {
                case "木": elements.setWood(elements.getWood() + 1); break;
                case "火": elements.setFire(elements.getFire() + 1); break;
                case "土": elements.setEarth(elements.getEarth() + 1); break;
                case "金": elements.setMetal(elements.getMetal() + 1); break;
                case "水": elements.setWater(elements.getWater() + 1); break;
            }
        }
        // 判断旺衰（按命理规则）
        elements.setStatus(analyzeWuxingStatus(elements));
        return elements;
    }

    /**
     * 十神计算（以日柱天干为日主）
     */
    private TenGod calculateTenGod(String dayGanZhi, String... otherGanZhi) {
        TenGod tenGod = new TenGod();
        String dayTianGan = dayGanZhi.substring(0, 1);
        for (String ganZhi : otherGanZhi) {
            String tianGan = ganZhi.substring(0, 1);
            String godName = GanZhiDict.getTenGod(dayTianGan, tianGan);
            tenGod.addGodCount(godName);
        }
        return tenGod;
    }

    /**
     * 分析五行旺衰状态
     */
    private String analyzeWuxingStatus(FiveElements elements) {
        int max = Math.max(Math.max(elements.getWood(), elements.getFire()),
                Math.max(elements.getEarth(), Math.max(elements.getMetal(), elements.getWater())));
        if (max == elements.getWood()) return "木旺，需金克、土耗、火泄";
        if (max == elements.getFire()) return "火旺，需水克、金耗、土泄";
        if (max == elements.getEarth()) return "土旺，需木克、水耗、金泄";
        if (max == elements.getMetal()) return "金旺，需火克、木耗、水泄";
        if (max == elements.getWater()) return "水旺，需土克、火耗、木泄";
        return "五行均衡";
    }
}