package com.example.shop.order.domain;

public enum Grade {
    VIP(10),
    GOLD(5),
    SILVER(2),
    BASIC(0);

    private final int discountPercent;

    Grade(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int discountPercent() {
        return discountPercent;
    }

    /** 모르는 등급은 할인 없는 BASIC으로 취급한다(등급 할인의 "그 외"). */
    public static Grade from(String name) {
        for (Grade grade : values()) {
            if (grade.name().equals(name)) {
                return grade;
            }
        }
        return BASIC;
    }
}
