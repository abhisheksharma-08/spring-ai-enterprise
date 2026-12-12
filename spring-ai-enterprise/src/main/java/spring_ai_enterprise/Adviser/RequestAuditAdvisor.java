package spring_ai_enterprise.Adviser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;

import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;

public class RequestAuditAdvisor implements BaseAdvisor {

    private static final Logger log =
            LoggerFactory.getLogger(RequestAuditAdvisor.class);

    private static final String START_TIME =
            RequestAuditAdvisor.class.getName() + ".startTime";

    private final int order;

    public RequestAuditAdvisor(int order) {
        this.order = order;
    }

    @Override
    public ChatClientRequest before(
            ChatClientRequest request,
            AdvisorChain advisorChain) {

        // Store request-specific start time in request context
        long start = System.nanoTime();

        log.info("AI request processing started");

        return request.mutate()
                .context(START_TIME, start)
                .build();
    }

    @Override
    public ChatClientResponse after(
            ChatClientResponse response,
            AdvisorChain advisorChain) {

        Object value = response.context().get(START_TIME);

        if (value instanceof Long start) {

            long duration =
                    (System.nanoTime() - start) / 1_000_000;

            log.info(
                    "AI request processing completed in {} ms",
                    duration
            );
        }

        return response;
    }

    @Override
    public int getOrder() {
        return order;
    }
}
