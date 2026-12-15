package parrot.lang.scheme.actor;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import parrot.lang.scheme.akka.SchemeMessage;
import parrot.lang.scheme.akka.SchemeParrotPort;
import parrot.lang.scheme.akka.TraceParent;

/**
 * Backend-neutral Actor facade ({@code parrot.lang.scheme.actor}) insulating user code from
 * underlying Actor runtime vendor naming (Akka, Apache Pekko, or future backends) while keeping
 * 100% binary compatibility with {@code parrot.lang.scheme.akka.*}.
 */
public final class ActorRuntimeFacade {
  public static final String DATUM_SUFFIX = "+datum";

  private ActorRuntimeFacade() {}

  public static SchemeMessage jsonMessage(String typeKey, String jsonPayload) {
    Objects.requireNonNull(typeKey, "typeKey");
    Objects.requireNonNull(jsonPayload, "jsonPayload");
    return new SchemeMessage(typeKey, jsonPayload.getBytes(StandardCharsets.UTF_8), Optional.empty());
  }

  public static SchemeMessage datumMessage(String baseTypeKey, String sexpDatumPayload) {
    Objects.requireNonNull(baseTypeKey, "baseTypeKey");
    Objects.requireNonNull(sexpDatumPayload, "sexpDatumPayload");
    String key = baseTypeKey.endsWith(DATUM_SUFFIX) ? baseTypeKey : baseTypeKey + DATUM_SUFFIX;
    return new SchemeMessage(key, sexpDatumPayload.getBytes(StandardCharsets.UTF_8), Optional.empty());
  }

  public static TraceParent traceParent(String traceId, String spanId) {
    return new TraceParent(traceId, spanId);
  }

  public static CompletionStage<SchemeMessage> ask(
      SchemeParrotPort port, String targetPath, SchemeMessage message, Duration timeout) {
    Objects.requireNonNull(port, "port");
    return port.ask(targetPath, message, timeout, message.traceParent());
  }

  public static CompletionStage<Void> tell(
      SchemeParrotPort port, String targetPath, SchemeMessage message) {
    Objects.requireNonNull(port, "port");
    return port.tell(targetPath, message, message.traceParent());
  }
}
