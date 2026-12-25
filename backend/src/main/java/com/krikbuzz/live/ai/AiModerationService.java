package com.krikbuzz.live.ai;

import com.krikbuzz.live.exception.ModerationRejectedException;
import org.springframework.stereotype.Service;

@Service
public class AiModerationService {

    private final AiProviderRouter providerRouter;

    public AiModerationService(AiProviderRouter providerRouter) {
        this.providerRouter = providerRouter;
    }

    public void validateOrThrow(String message) {
        AiProvider provider = providerRouter.getActiveProvider();
        AiProvider.ModerationResult result = provider.moderateMessage(message);
        if (!result.allowed()) {
            throw new ModerationRejectedException(result.reason(), result.category());
        }
    }
}
