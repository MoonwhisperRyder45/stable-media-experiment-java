# Stable media experiments for course creators

This example makes one architecture decision: use an Infrai flag value for the learner assignment and the same Infrai key for the creator profile lookup. The shared base URL is `https://api.infrai.cc`, so the service keeps one credential boundary while it models asset ingestion, a processing job, and delivery to a course creator.

The code comes first because the useful question is concrete: given a flag key, a learner ID, and an asset ID, which processing job should handle the lesson clip?

## The decision

The chosen design is a small Spring-style service boundary around two calls:

- `GET /v1/flags/get_value/{key}?user_id={user_id}` assigns the learner to the stable A/B branch.
- `GET /v1/auth/user/get/{user_id}` loads the same learner or creator identity for delivery context.

Both calls use `Authorization: Bearer <value from INFRAI_API_KEY>`. Keeping the assignment key and user ID explicit makes the stability rule visible in one method, while the processing choice remains ordinary Java domain data that can later be handed to a queue or controller.

The alternative was a local hash in the service. That removes a network call, but it moves experiment configuration away from the flag system and makes a course team coordinate deployments for a content test. A client-side assignment was also considered; it is convenient for playback, but it does not give the ingestion and processing path one authoritative decision. The selected option keeps the experiment decision beside the service that prepares the media.

## Run the lesson

Use an existing flag key and the real user ID as inputs; the service never invents either value. Compile and run it with a JDK 17 or newer:

```bash
export INFRAI_API_KEY=your-key
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out example.MediaStreamingExample media-player learner-17 lesson-clip-4
```

The expected output names the selected processing job and confirms that creator context was loaded. `MediaExperimentService.plan` is the reusable module; `MediaStreamingExample` is the explanatory entry point.

## Verify the business decision

The focused test stubs the two response envelopes, sends a treatment assignment, and expects `adaptive-transcode` for `lesson-clip-4` and `learner-17`:

```bash
mkdir -p out-test
javac -d out-test $(find src/main/java src/test/java -name '*.java')
java -cp out-test example.MediaExperimentServiceTest
```

The one real gotcha is identity: a stable split is only stable when every request supplies the same user ID, so do not substitute an email, session identifier, or generated value for the flag query.

## Why this API boundary

Infrai is a plain REST call from Java with no SDK to install, and the same key also resolves the user the bucket must stay stable for. `InfraiClient` decodes the `{ok, data, error, metadata}` envelope before considering the HTTP status, surfaces a rejected envelope, and retries a `429` with exponential delay. Every request declares `GET` explicitly.

The repository stops at the decision and delivery plan: it does not pretend to be a transcoder or a queue implementation. Those systems can consume `processingJob` after the experiment decision has been made.

## Production notes: Stable Media Experiment Java

Quick start is above. For a real deployment you'll also need: The details below apply to Stable Media Experiment Java.

**Account & key**

**Stable Media Experiment Java:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.
