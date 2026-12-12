package spring_ai_enterprise.Adviser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;

import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;

public class ResponseQualityAdvisor implements BaseAdvisor {

    private static final Logger log =
            LoggerFactory.getLogger(ResponseQualityAdvisor.class);

    private final int order;

    public ResponseQualityAdvisor(int order) {
        this.order = order;
    }

    @Override
    public ChatClientRequest before(
            ChatClientRequest request,
            AdvisorChain advisorChain) {

        // No request modification required.
        return request;
    }

    @Override
    public ChatClientResponse after(
            ChatClientResponse response,
            AdvisorChain advisorChain) {

        if (response.chatResponse() == null ||
                response.chatResponse().getResult() == null ||
                response.chatResponse().getResult().getOutput() == null) {

            log.warn("AI response is missing");
            return response;
        }

        String answer = response.chatResponse()
                .getResult()
                .getOutput()
                .getText();

        if (answer == null || answer.isBlank()) {

            log.warn("AI generated an empty response");

        } else {

            log.info(
                    "AI response generated successfully. Length: {}",
                    answer.length()
            );
        }

        // Return original response
        return response;
    }

    @Override
    public int getOrder() {
        return order;
    }
}
