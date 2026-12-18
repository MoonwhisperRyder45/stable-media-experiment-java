package example;

public final class MediaStreamingExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Set INFRAI_API_KEY before running the example");
        }
        if (args.length != 3) {
            throw new IllegalArgumentException("Usage: MediaStreamingExample <flag-key> <user-id> <asset-id>");
        }
        var plan = new MediaExperimentService(new InfraiClient(key)).plan(args[0], args[1], args[2]);
        System.out.println(plan.summary());
        System.out.println("creator profile loaded: " + !plan.creatorProfile().isBlank());
    }
}
