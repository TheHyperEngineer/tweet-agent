package engineer.hyper.tweet_master.controller;

import engineer.hyper.tweet_master.service.AgentService;
import engineer.hyper.tweet_master.dto.TweetRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tweet")
public class TweetController {

    private final AgentService agentService;

    public TweetController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> generateTweet(@RequestBody TweetRequest request) {
        if (request.getTopic() == null || request.getTopic().isBlank()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Topic cannot be empty\"}");
        }
        // The service returns a JSON string directly from the agent
        String result = agentService.processTweetRequest(request.getTopic());
        return ResponseEntity.ok(result);
    }
}