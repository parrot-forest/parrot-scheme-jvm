package parrot.lang.scheme.actor;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import parrot.lang.scheme.akka.SchemeMessage;
import parrot.lang.scheme.akka.SchemeParrotPort;
import parrot.lang.scheme.akka.TraceParent;

class ActorRuntimeFacadeTest {

  @Test
  void neutralActorFacadeCreatesJsonAndDatumMessagesAndDelegatesToPort() throws Exception {
    SchemeMessage jsonMsg = ActorRuntimeFacade.jsonMessage("bin:demo.Ping#v1", "{\"n\":1}");
    assertEquals("bin:demo.Ping#v1", jsonMsg.typeKey());

    SchemeMessage datumMsg = ActorRuntimeFacade.datumMessage("bin:demo.Ping#v1", "((n . 1))");
    assertEquals("bin:demo.Ping#v1+datum", datumMsg.typeKey());
    assertEquals("((n . 1))", new String(datumMsg.payload(), StandardCharsets.UTF_8));

    SchemeParrotPort port =
        new SchemeParrotPort() {
          @Override
          public CompletionStage<SchemeMessage> ask(
              String path, SchemeMessage msg, Duration timeout, Optional<TraceParent> trace) {
            return CompletableFuture.completedStage(msg);
          }

          @Override
          public CompletionStage<Void> tell(
              String path, SchemeMessage msg, Optional<TraceParent> trace) {
            return CompletableFuture.completedStage(null);
          }

          @Override
          public CompletionStage<Void> deliver(
              String path, SchemeMessage msg, Duration timeout, Optional<TraceParent> trace) {
            return CompletableFuture.completedStage(null);
          }

          @Override
          public java.util.concurrent.Flow.Publisher<parrot.lang.scheme.akka.ReceptionEvent>
              subscribe(String key) {
            return sub -> {};
          }

          @Override
          public void close() {}
        };
    SchemeMessage reply =
        ActorRuntimeFacade.ask(port, "/user/echo", datumMsg, Duration.ofSeconds(2))
            .toCompletableFuture()
            .get(3, TimeUnit.SECONDS);
    assertEquals("bin:demo.Ping#v1+datum", reply.typeKey());
  }
}
