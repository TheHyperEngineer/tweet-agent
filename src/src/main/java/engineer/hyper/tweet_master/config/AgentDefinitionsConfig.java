package engineer.hyper.tweet_master.config;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.models.Gemini;
import com.google.adk.tools.AgentTool;
import com.google.adk.tools.GoogleSearchTool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentDefinitionsConfig {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    // This bean provides the configured Gemini model to our agent factory.
    @Bean
    public Gemini geminiModel() {
        if (geminiApiKey == null || geminiApiKey.equals("YOUR_GEMINI_API_KEY") || geminiApiKey.isBlank()) {
            throw new IllegalArgumentException("API key is not configured. Please set 'gemini.api.key' in your application.properties file.");
        }
        return Gemini.builder()
                // Use a model confirmed to support advanced tool use.
                .modelName("gemini-2.5-flash")
                .apiKey(geminiApiKey)
                .build();
    }

    // This is now the ONLY agent bean. It builds the entire hierarchy internally.
    @Bean
    public BaseAgent tweetOrchestratorAgent(Gemini geminiModel) {
        // Sub-agent 1: Defined as a local variable.
        LlmAgent newsGathererAgent = LlmAgent.builder()
                .name("NewsGathererAgent")
                .description("Gathers recent news and information about a topic using Google Search.")
                .instruction("You are a news researcher. Use the Google Search Tool to find 3-4 recent, relevant facts or headlines about the user's topic. Synthesize them into a brief summary.")
                .model(geminiModel)
                .tools(new GoogleSearchTool())
                .build();

        // Sub-agent 2: Defined as a local variable.
        LlmAgent tweetWriterAgent = LlmAgent.builder()
                .name("TweetWriterAgent")
                .description("Writes an engaging tweet based on a given news summary.")
                .instruction("You are a professional social media marketer. Based on the information provided, write a compelling and engaging tweet. Use relevant hashtags.")
                .model(geminiModel)
                .build();

        // Sub-agent 3: Defined as a local variable.
        LlmAgent reviewerAgent = LlmAgent.builder()
                .name("ReviewerAgent")
                .description("Reviews a draft tweet for quality and safety.")
                .instruction("You are a content safety expert. Review the draft tweet for foul language, misleading information, or sensitive topics. " +
                        "If the tweet is good, respond ONLY with the JSON: `{\"review_passed\": true}`. " +
                        "If it has issues, respond ONLY with JSON like: `{\"review_passed\": false, \"comments\": \"Your feedback for improvement.\"}`.")
                .model(geminiModel)
                .build();

        // The Main Orchestrator Agent
        return LlmAgent.builder()
                .name("TweetOrchestratorAgent")
                .description("Orchestrates the entire process of news gathering, tweet writing, and reviewing.")
                .instruction("""
                        You are a master orchestrator. Your goal is to produce a high-quality tweet.
                        You must follow this exact plan:
                        1. Use the `NewsGathererAgent` tool to get information on the user's topic.
                        2. Pass the gathered information to the `TweetWriterAgent` tool to generate a draft tweet.
                        3. Pass the draft tweet to the `ReviewerAgent` tool for a quality check.
                        4. Analyze the JSON response from the reviewer. If `review_passed` is true, the process is complete.
                        5. If `review_passed` is false, go back to step 2. Give the `TweetWriterAgent` the original information AND the reviewer's 'comments' to improve the tweet.
                        6. You are only allowed to repeat the write-review loop a maximum of 3 times. If it still fails after the third review, use the last generated tweet.
                        7. Your final output to the user MUST be a single, well-formatted JSON object containing three keys: "tweet" (the final tweet string), "plan" (a brief, step-by-step log of your actions), and "review_comments" (the final JSON result from the reviewer).
                        """)
                .model(geminiModel)
                // This is the correct pattern from your examples for making agents callable.
                .tools(
                        AgentTool.create(newsGathererAgent),
                        AgentTool.create(tweetWriterAgent),
                        AgentTool.create(reviewerAgent)
                )
                .build();
    }
}