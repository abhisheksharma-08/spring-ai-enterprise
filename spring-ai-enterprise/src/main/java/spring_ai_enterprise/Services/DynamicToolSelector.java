package spring_ai_enterprise.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DynamicToolSelector {
    private static final Logger log =
            LoggerFactory.getLogger(DynamicToolSelector.class);
    public List<String> selectTools(String message) {


        String input = message.toLowerCase(Locale.ROOT);

        List<String> selectedTools = new ArrayList<>();

        if (input.contains("balance")
                || input.contains("account")) {
            selectedTools.add("ACCOUNT");
        }

        if (input.contains("refund")) {
            selectedTools.add("REFUND");
        }

        if (input.contains("transaction")
                || input.contains("payment")) {
            selectedTools.add("TRANSACTION");
        }
        log.info("Selected tool groups: {}", selectedTools);

        return selectedTools;
    }
}