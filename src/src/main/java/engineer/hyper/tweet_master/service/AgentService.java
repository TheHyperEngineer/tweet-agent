package engineer.hyper.tweet_master.service;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.RunConfig;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final InMemoryRunner runner;

    public AgentService(BaseAgent tweetOrchestratorAgent) {
        // The InMemoryRunner is created here, taking our agent as its main entry point.
        this.runner = new InMemoryRunner(tweetOrchestratorAgent);
    }

    public String processTweetRequest(String topic) {
        RunConfig runConfig = RunConfig.builder().build();

        Session session = runner
                .sessionService()
                .createSession(runner.appName(), "user-123")
                .blockingGet();

        Content userMessage = Content.fromParts(Part.fromText("Generate a tweet about the topic: " + topic));

        Flowable<Event> events = runner.runAsync(session.userId(), session.id(), userMessage, runConfig);

        StringBuilder response = new StringBuilder();
        // This logic correctly waits for and captures the final output from the agent stream.
        events.blockingForEach(event -> {
            if (event.finalResponse()) {
                response.append(event.stringifyContent());
            }
        });

        if (response.length() == 0) {
            return "{\"error\": \"Agent did not produce a final response.\"}";
        }

        return response.toString();
    }
}