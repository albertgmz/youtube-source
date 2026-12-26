import dev.lavalink.youtube.http.YoutubeAccessTokenTracker;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VisitorIdTest {
    private static class Tracker extends YoutubeAccessTokenTracker {
        int fetched = 0;
        boolean down = false;

        Tracker() {
            super(null);
        }

        @Override
        protected String fetchVisitorId() throws IOException {
            if (down) {
                throw new IOException("no answer");
            }

            return "visitor-" + ++fetched;
        }
    }

    @Test
    public void onlyTheRejectedVisitorIdIsReplaced() {
        Tracker tracker = new Tracker();
        assertEquals("visitor-1", tracker.getVisitorId());
        assertEquals("visitor-1", tracker.getVisitorId());

        tracker.discardVisitorId("visitor-1");
        assertEquals("visitor-2", tracker.getVisitorId());

        // a late 403 for the old id must not drop the new one
        tracker.discardVisitorId("visitor-1");
        tracker.discardVisitorId(null);
        assertEquals("visitor-2", tracker.getVisitorId());
    }

    @Test
    public void theRejectedVisitorIdStaysWhenThereIsNoOther() {
        Tracker tracker = new Tracker();
        assertEquals("visitor-1", tracker.getVisitorId());

        tracker.down = true;
        tracker.discardVisitorId("visitor-1");
        assertEquals("visitor-1", tracker.getVisitorId());
    }
}
