package com.delivery.yunyun.domain;

public enum MatchingStatus {
    MATCHED,    // 배달원 매칭 완료
    ACCEPTED,   // 배달원 수락
    REJECTED,   // 배달원 거절
    CANCELED,   // 매칭 취소
    COMPLETED   // 배달 완료
}
