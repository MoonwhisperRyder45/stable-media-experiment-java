package example;

import java.io.IOException;

public final class MediaExperimentServiceTest {
    public static void main(String[] args) throws Exception {
        MediaExperimentService service = new MediaExperimentService(new StubClient());
        var plan = service.plan("media-player", "student-17", "lesson-clip-4");
        if (!"adaptive-transcode".equals(plan.processingJob())) {
            throw new AssertionError("treatment users must receive adaptive processing");
        }
        if (!"lesson-clip-4".equals(plan.assetId()) || !"student-17".equals(plan.userId())) {
            throw new AssertionError("delivery plan must retain the domain identity");
        }
        System.out.println("stable media assignment test passed");
    }

    private static final class StubClient extends InfraiClient {
        StubClient() { super("test-key"); }

        @Override
        public String get(String path) throws IOException {
            if (path.startsWith("/v1/flags/get_value/")) return "{\"ok\":true,\"data\":{\"value\":true}}";
            return "{\"ok\":true,\"data\":{\"name\":\"course creator\"}}";
        }
    }
}
