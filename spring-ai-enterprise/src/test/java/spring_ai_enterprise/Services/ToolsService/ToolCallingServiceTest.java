package spring_ai_enterprise.Services.ToolsService;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ai.chat.client.ChatClient;

import org.springframework.security.authentication
        .UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context
        .SecurityContextHolder;

import spring_ai_enterprise.Entity.Conversation;
import spring_ai_enterprise.Services.ConversationService;
import spring_ai_enterprise.Services.DynamicToolSelector;

import spring_ai_enterprise.Tools.AccountTools;
import spring_ai_enterprise.Tools.RefundTools;
import spring_ai_enterprise.Tools.TransactionTools;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToolCallingServiceTest {

    private ChatClient chatClient;

    private RefundTools refundTools;
    private AccountTools accountTools;
    private TransactionTools transactionTools;

    private ConversationService conversationService;
    private DynamicToolSelector dynamicToolSelector;

    private SimpleMeterRegistry meterRegistry;
    private ToolCallingService service;

    private ChatClient.ChatClientRequestSpec requestSpec;
    private ChatClient.CallResponseSpec responseSpec;

    private static final String CONVERSATION_ID = "CONV101";
    private static final String MESSAGE =
            "Check the balance of ACC101";

    @BeforeEach
    void setUp() {

        chatClient = mock(ChatClient.class);

        refundTools = mock(RefundTools.class);
        accountTools = mock(AccountTools.class);
        transactionTools = mock(TransactionTools.class);

        conversationService = mock(ConversationService.class);
        dynamicToolSelector = mock(DynamicToolSelector.class);

        meterRegistry = new SimpleMeterRegistry();

        service = new ToolCallingService(
                chatClient,
                refundTools,
                accountTools,
                transactionTools,
                conversationService,
                dynamicToolSelector,
                meterRegistry
        );

        // Simulate authenticated user
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                "customer1",
                                null,
                                List.of()
                        )
                );

        // Mock existing conversation
        Conversation conversation = mock(Conversation.class);

        when(conversation.getId())
                .thenReturn(CONVERSATION_ID);

        when(conversationService.getMyConversation(
                CONVERSATION_ID))
                .thenReturn(conversation);

        // Default tool selection
        when(dynamicToolSelector.selectTools(MESSAGE))
                .thenReturn(List.of("ACCOUNT"));

        // Mock ChatClient fluent API
        requestSpec = mock(
                ChatClient.ChatClientRequestSpec.class,
                RETURNS_SELF
        );

        responseSpec = mock(
                ChatClient.CallResponseSpec.class
        );

        when(chatClient.prompt())
                .thenReturn(requestSpec);

        when(requestSpec.call())
                .thenReturn(responseSpec);

        when(responseSpec.content())
                .thenReturn("Balance is 5000.");
    }

    // ==========================================
    // TEST 1: Successful AI request
    // ==========================================

    @Test
    void shouldReturnSuccessfulAIResponse() {

        String result = service.chat(
                CONVERSATION_ID,
                MESSAGE
        );

        assertEquals("Balance is 5000.", result);

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.total").count()
        );

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.success").count()
        );

        assertEquals(
                0.0,
                meterRegistry.counter("ai.requests.failed").count()
        );

        verify(chatClient).prompt();
        verify(responseSpec).content();
    }

    // ==========================================
    // TEST 2: Gemini failure
    // ==========================================

    @Test
    void shouldRecordFailedAIRequest() {

        when(chatClient.prompt())
                .thenThrow(
                        new RuntimeException("Gemini unavailable")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.chat(CONVERSATION_ID, MESSAGE)
        );

        assertEquals(
                "Gemini unavailable",
                exception.getMessage()
        );

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.total").count()
        );

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.failed").count()
        );

        assertEquals(
                0.0,
                meterRegistry.counter("ai.requests.success").count()
        );

        assertEquals(
                1L,
                meterRegistry.timer("ai.requests.duration").count()
        );
    }

    // ==========================================
    // TEST 3: Account tool selection
    // ==========================================

    @Test
    void shouldRegisterAccountTool() {

        service.chat(CONVERSATION_ID, MESSAGE);

        verify(dynamicToolSelector)
                .selectTools(MESSAGE);

        verify(requestSpec)
                .tools(accountTools);

        verify(requestSpec, never())
                .tools(refundTools);

        verify(requestSpec, never())
                .tools(transactionTools);
    }

    // ==========================================
    // TEST 4: Refund tool selection
    // ==========================================

    @Test
    void shouldRegisterRefundTool() {

        String message = "Request a refund";

        when(dynamicToolSelector.selectTools(message))
                .thenReturn(List.of("REFUND"));

        service.chat(CONVERSATION_ID, message);

        verify(dynamicToolSelector)
                .selectTools(message);

        verify(requestSpec)
                .tools(refundTools);
    }

    // ==========================================
    // TEST 5: Transaction tool selection
    // ==========================================

    @Test
    void shouldRegisterTransactionTool() {

        String message = "Show my transactions";

        when(dynamicToolSelector.selectTools(message))
                .thenReturn(List.of("TRANSACTION"));

        service.chat(CONVERSATION_ID, message);

        verify(dynamicToolSelector)
                .selectTools(message);

        verify(requestSpec)
                .tools(transactionTools);
    }

    // ==========================================
    // TEST 6: Multiple tool groups
    // ==========================================

    @Test
    void shouldRegisterMultipleTools() {

        String message =
                "Check balance and show transactions";

        when(dynamicToolSelector.selectTools(message))
                .thenReturn(
                        List.of("ACCOUNT", "TRANSACTION")
                );

        service.chat(CONVERSATION_ID, message);

        verify(requestSpec)
                .tools(accountTools, transactionTools);
    }

    // ==========================================
    // TEST 7: No tool selected
    // ==========================================

    @Test
    void shouldHandleNoSelectedTools() {

        String message = "Hello";

        when(dynamicToolSelector.selectTools(message))
                .thenReturn(List.of());

        String result = service.chat(
                CONVERSATION_ID,
                message
        );

        assertNotNull(result);

        verify(requestSpec)
                .tools(new Object[0]);
    }

    // ==========================================
    // TEST 8: Successful request timer
    // ==========================================

    @Test
    void shouldRecordExecutionDuration() {

        service.chat(CONVERSATION_ID, MESSAGE);

        assertEquals(
                1L,
                meterRegistry.timer("ai.requests.duration").count()
        );

        assertTrue(
                meterRegistry.timer("ai.requests.duration")
                        .totalTime(
                                java.util.concurrent.TimeUnit.MILLISECONDS
                        ) >= 0
        );
    }

    // ==========================================
    // TEST 9: Multiple successful requests
    // ==========================================

    @Test
    void shouldCountMultipleRequests() {

        service.chat(CONVERSATION_ID, MESSAGE);
        service.chat(CONVERSATION_ID, MESSAGE);
        service.chat(CONVERSATION_ID, MESSAGE);

        assertEquals(
                3.0,
                meterRegistry.counter("ai.requests.total").count()
        );

        assertEquals(
                3.0,
                meterRegistry.counter("ai.requests.success").count()
        );

        assertEquals(
                3L,
                meterRegistry.timer("ai.requests.duration").count()
        );
    }

    // ==========================================
    // TEST 10: Conversation access denied
    // ==========================================

    @Test
    void shouldRejectUnauthorizedConversation() {

        when(conversationService.getMyConversation(
                CONVERSATION_ID))
                .thenThrow(
                        new IllegalStateException("Access denied")
                );

        assertThrows(
                IllegalStateException.class,
                () -> service.chat(CONVERSATION_ID, MESSAGE)
        );

        verify(chatClient, never()).prompt();

        verify(dynamicToolSelector, never())
                .selectTools(anyString());
    }

    // ==========================================
    // TEST 11: Failure followed by success
    // ==========================================

    @Test
    void shouldTrackSuccessAndFailureSeparately() {

        when(responseSpec.content())
                .thenThrow(new RuntimeException("AI error"))
                .thenReturn("Balance is 5000.");

        assertThrows(
                RuntimeException.class,
                () -> service.chat(CONVERSATION_ID, MESSAGE)
        );

        String result = service.chat(
                CONVERSATION_ID,
                MESSAGE
        );

        assertEquals("Balance is 5000.", result);

        assertEquals(
                2.0,
                meterRegistry.counter("ai.requests.total").count()
        );

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.success").count()
        );

        assertEquals(
                1.0,
                meterRegistry.counter("ai.requests.failed").count()
        );

        assertEquals(
                2L,
                meterRegistry.timer("ai.requests.duration").count()
        );
    }

    @AfterEach
    void tearDown() {

        SecurityContextHolder.clearContext();
        meterRegistry.close();
    }
}