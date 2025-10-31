package engineer.hyper.tweet_master.tools;

import com.google.adk.tools.Annotations.Schema;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NewsTool {

    @Schema(name = "get_latest_news", description = "Gets the latest news summary for a given topic")
    public static Map<String, String> getLatestNews(
            @Schema(name = "topic", description = "The topic to search for recent news about")
            String topic
    ) {
        System.out.println("Gathering news for: " + topic);
        String summary = "Recent reports indicate a significant breakthrough in " + topic + ". " +
                "Experts are excited about the potential implications for the industry.";
        return Map.of("news_summary", summary);
    }
}