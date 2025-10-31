package engineer.hyper.tweet_master.memory;

import com.google.adk.events.Event;
import com.google.adk.memory.BaseMemoryService;
import com.google.adk.memory.MemoryEntry;
import com.google.adk.memory.SearchMemoryResponse;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class H2MemoryService implements BaseMemoryService {

    private final JdbcTemplate jdbcTemplate;

    public H2MemoryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Completable addSessionToMemory(Session session) {
        return Completable.fromAction(() -> {
            String sql = "INSERT INTO agent_events (session_id, event_id, author, content, event_timestamp) VALUES (?, ?, ?, ?, ?) ON CONFLICT (event_id) DO NOTHING";
            for (Event event : session.events()) {
                if (event.content().isPresent()) {
                    String contentText = event.content().get().text();
                    jdbcTemplate.update(sql, session.id(), event.id(), event.author(), contentText, event.timestamp());
                }
            }
        });
    }

    @Override
    public Single<SearchMemoryResponse> searchMemory(String appName, String userId, String query) {
        return Single.fromCallable(() -> {
            // This is a simplified search. A real app would use a more robust FTS engine.
            String sql = "SELECT author, content, event_timestamp FROM agent_events WHERE content LIKE ? ORDER BY event_timestamp DESC LIMIT 5";
            String searchQuery = "%" + query + "%";

            List<MemoryEntry> memories = jdbcTemplate.query(sql, this::mapRowToMemoryEntry, searchQuery);
            return SearchMemoryResponse.builder().setMemories(memories).build();
        });
    }

    private MemoryEntry mapRowToMemoryEntry(ResultSet rs, int rowNum) throws SQLException {
        return MemoryEntry.builder()
                .author(rs.getString("author"))
                .content(Content.fromJson(rs.getString("content")))
                .timestamp(String.valueOf(rs.getLong("event_timestamp")))
                .build();
    }
}