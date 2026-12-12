package spring_ai_enterprise.Adviser;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;


public class CustomerContextAdvisor implements BaseAdvisor {

    private final int order;

    public CustomerContextAdvisor(int order) {
        this.order = order;
    }

    @Override
    public ChatClientRequest before(
            ChatClientRequest request,
            AdvisorChain advisorChain) {

        // 1. Read the original user message
        String originalMessage = request.prompt()
                .getUserMessage()
                .getText();

        // 2. Prepare trusted business context
        String businessContext = """
                You are a banking customer support assistant.

                Follow these company policies:

                1. Never promise an unverified refund.
                2. Never expose another customer's data.
                3. Do not invent transaction status.
                4. Explain that refund eligibility must be
                   verified by the banking system.
                5. Respond professionally.

                """;

        // 3. Combine context and original question
        String updatedMessage = businessContext
                + "\nCustomer question:\n"
                + originalMessage;

        // 4. Create modified request
        return request.mutate()
                .prompt(
                        request.prompt()
                                .augmentUserMessage(updatedMessage)
                )
                .build();
    }

    @Override
    public ChatClientResponse after(
            ChatClientResponse response,
            AdvisorChain advisorChain) {

        // No response modification required here.
        return response;
    }

    @Override
    public int getOrder() {
        return order;
    }
}