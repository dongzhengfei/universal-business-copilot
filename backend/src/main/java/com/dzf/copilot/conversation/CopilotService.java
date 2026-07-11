package com.dzf.copilot.conversation;

import com.dzf.copilot.api.AssistantResponse;
import com.dzf.copilot.api.SendMessageRequest;
import com.dzf.copilot.audit.AuditService;
import com.dzf.copilot.oms.DemoOmsTool;
import com.dzf.copilot.oms.DemoOrder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CopilotService {
    // Chinese text may immediately follow an order number, so do not rely on a word boundary here.
    private static final Pattern ORDER_NO = Pattern.compile("(?<![A-Z0-9])SO[0-9]{8,}(?![A-Z0-9])", Pattern.CASE_INSENSITIVE);
    private static final String ORDER_SOP_ID = "knowledge:shipping-exception-sop:v1";

    private final ConversationRepository conversationRepository;
    private final DemoOmsTool demoOmsTool;
    private final AuditService auditService;

    public CopilotService(ConversationRepository conversationRepository, DemoOmsTool demoOmsTool, AuditService auditService) {
        this.conversationRepository = conversationRepository;
        this.demoOmsTool = demoOmsTool;
        this.auditService = auditService;
    }

    public AssistantResponse reply(String conversationId, SendMessageRequest request) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
        conversation.addMessage("user", request.content());
        String traceId = UUID.randomUUID().toString();
        auditService.record(conversation.tenantId(), conversation.userId(), traceId, "MESSAGE_RECEIVED", "收到用户问题");

        String orderNo = extractOrderNo(request);
        AssistantResponse response = orderNo == null ? helpResponse(traceId) : orderResponse(conversation, traceId, orderNo);
        conversation.addMessage("assistant", response.answer());
        auditService.record(conversation.tenantId(), conversation.userId(), traceId, "MESSAGE_COMPLETED", "已返回带依据的回答");
        return response;
    }

    private AssistantResponse orderResponse(Conversation conversation, String traceId, String orderNo) {
        auditService.record(conversation.tenantId(), conversation.userId(), traceId, "TOOL_INVOKED", "order.getByNo: " + orderNo);
        return demoOmsTool.getByOrderNo(orderNo)
                .map(order -> foundOrderResponse(traceId, order))
                .orElseGet(() -> new AssistantResponse(traceId,
                        "未查询到订单 " + orderNo + "。请确认订单号，或检查你是否拥有该订单的数据权限。",
                        List.of(), List.of(new AssistantResponse.ToolSummary("order.getByNo", "NOT_FOUND", null))));
    }

    private AssistantResponse foundOrderResponse(String traceId, DemoOrder order) {
        String answer = switch (order.exceptionCode()) {
            case "OUT_OF_STOCK" -> "订单 " + order.orderNo() + " 当前未发货的直接原因是缺货：" + order.exceptionMessage()
                    + "。订单已进入缺货暂挂，建议补货或按业务规则改配仓后再释放订单。";
            case "NONE" -> "订单 " + order.orderNo() + " 已下发仓库，当前处于等待拣货状态，尚未发现业务异常。建议关注仓库 SLA。";
            default -> "订单 " + order.orderNo() + " 当前状态为“" + order.status() + "”，原因是：" + order.exceptionMessage() + "。";
        };
        return new AssistantResponse(traceId, answer,
                List.of(new AssistantResponse.Citation("knowledge", ORDER_SOP_ID, "订单发货异常处理 SOP")),
                List.of(new AssistantResponse.ToolSummary("order.getByNo", "SUCCEEDED", order)));
    }

    private AssistantResponse helpResponse(String traceId) {
        return new AssistantResponse(traceId,
                "我是订单运营助手演示版。请提供订单号，例如：SO20260711001 为什么没有发货？",
                List.of(), List.of());
    }

    private String extractOrderNo(SendMessageRequest request) {
        if (request.pageContext() != null && "ORDER".equalsIgnoreCase(request.pageContext().entityType())
                && request.pageContext().entityId() != null) {
            return request.pageContext().entityId().toUpperCase();
        }
        Matcher matcher = ORDER_NO.matcher(request.content());
        return matcher.find() ? matcher.group().toUpperCase() : null;
    }
}
