package com.fitness.service;

import java.util.List;

/** 六餐固定配置（与增肌增重计划一致） */
public final class MealPlanConfig {

    private MealPlanConfig() {}

    public record MealDef(int mealType, String name, String time, String content, int calories) {}

    public static final List<MealDef> MEALS = List.of(
            new MealDef(1, "早餐", "7:30", "2 个鸡蛋 + 包子/面包 2 个 + 全脂牛奶 400ml", 650),
            new MealDef(2, "上午加餐", "10:00", "香蕉 1 根 + 混合坚果 1 小把(25g)", 250),
            new MealDef(3, "午餐", "12:00", "米饭 1.5 碗 + 掌心大的肉 + 蔬菜", 750),
            new MealDef(4, "下午加餐", "15:30", "酸奶 1 杯 + 燕麦饼干/面包 1 份", 300),
            new MealDef(5, "晚餐", "18:30", "米饭/面 1.5 份 + 肉 + 蔬菜(训练前1.5h)", 700),
            new MealDef(6, "练后加餐", "21:30", "增重奶昔: 全脂牛奶300ml+蛋白粉1勺+香蕉1根+花生酱1勺", 450)
    );
}
