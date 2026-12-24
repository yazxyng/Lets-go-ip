package com.letsgoip.plan;

import java.util.List;

/** 한 장으로 보여줄 카드 묶음. 묶이지 않았으면 카드가 하나다. */
public record BundleResponse(List<CardResponse> cards) {
}
