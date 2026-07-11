package com.dzf.copilot.oms;

import java.util.List;

public record DemoOrder(
        String orderNo,
        String status,
        String warehouse,
        String fulfillmentStatus,
        String exceptionCode,
        String exceptionMessage,
        List<String> events
) { }
