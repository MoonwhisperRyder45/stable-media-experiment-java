package example;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class MediaExperimentService {
    private final InfraiClient infrai;

    public MediaExperimentService(InfraiClient infrai) {
        this.infrai = infrai;
    }

    public DeliveryPlan plan(String flagKey, String userId, String assetId) throws IOException, InterruptedException {
        String encodedKey = URLEncoder.encode(flagKey, StandardCharsets.UTF_8);
        String encodedUser = URLEncoder.encode(userId, StandardCharsets.UTF_8);
        String assignment = infrai.get("/v1/flags/get_value/" + encodedKey + "?user_id=" + encodedUser);
        String profile = infrai.get("/v1/auth/user/get/" + encodedUser);
        boolean treatment = assignment.contains("\"value\":true") || assignment.contains("\"value\":\"treatment\"");
        return new DeliveryPlan(assetId, userId, treatment ? "adaptive-transcode" : "baseline-transcode", profile);
    }

    public record DeliveryPlan(String assetId, String userId, String processingJob, String creatorProfile) {
        public String summary() {
            return assetId + " -> " + processingJob + " for " + userId;
        }
    }
}
