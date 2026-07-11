package com.dzf.copilot.oms;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** A deterministic demo adapter. A real OMS adapter must enforce data scope at its own boundary. */
@Component
public class DemoOmsTool {
    private final Map<String, DemoOrder> orders = Map.of(
            "SO20260711001", new DemoOrder(
                    "SO20260711001", "待发货", "华北一仓", "BLOCKED", "OUT_OF_STOCK",
                    "SKU-RED-42 可售库存不足", List.of("10:02 审单通过", "10:03 库存预占失败", "10:05 订单进入缺货暂挂")),
            "SO20260711002", new DemoOrder(
                    "SO20260711002", "待发货", "华东二仓", "PENDING", "NONE",
                    "等待仓库拣货", List.of("09:32 审单通过", "09:35 已下发 WMS", "09:48 等待拣货")),
            "SO20260711003", new DemoOrder(
                    "SO20260711003", "已取消", "华北一仓", "CLOSED", "CUSTOMER_CANCELLED",
                    "客户付款后取消", List.of("08:11 创建订单", "08:18 客户取消", "08:19 释放库存"))
    );

    public Optional<DemoOrder> getByOrderNo(String orderNo) {
        return Optional.ofNullable(orders.get(orderNo));
    }
}
