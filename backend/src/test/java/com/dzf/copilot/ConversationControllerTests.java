package com.dzf.copilot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConversationControllerTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void shouldAnswerOrderExceptionWithToolDataAndCitation() throws Exception {
        String created = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantId\":\"demo-oms\",\"userId\":\"operator-1\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String conversationId = objectMapper.readTree(created).get("id").asText();

        String response = mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"SO20260711001 为什么没有发货？\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        JsonNode body = objectMapper.readTree(response);
        assertThat(body.get("answer").asText()).contains("缺货");
        assertThat(body.get("citations").get(0).get("sourceId").asText()).contains("shipping-exception-sop");
        assertThat(body.get("tools").get(0).get("name").asText()).isEqualTo("order.getByNo");
    }
}
