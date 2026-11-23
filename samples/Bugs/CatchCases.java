
import java.io.IOException;

class CatchCases {
    void ignored() {
        try {
            int x = 1;
        } catch (Exception e) {
        }
    }

    void logged() {
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    void commented() {
        try {
            int x = 1;
        } catch (Exception e) {
            // Intentionally ignored
        }
    }

    void twoCatches() {
        try {
            int x = 1;
        } catch (IllegalArgumentException e) {
        } catch (Exception e) {
        }
    }

    void multi() {
        try {
            int x = 1;
        } catch (IOException | RuntimeException e) {
        }
    }

    void noTry() {
        int x = 1;
    }
}
