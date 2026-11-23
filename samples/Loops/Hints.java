
import java.util.Collections;
import java.util.List;

public class Hints {

    public void none() {
        int x = 0;
        x++;
    }

    public void one(int n) {
        for (int i = 0; i < n; i++) {
            System.out.println(i);
        }
    }

    public void two(int n) {
        for (int i = 0; i < n; i++) {
            int j = 0;
            while (j < n) {
                j++;
            }
        }
    }

    public void three(int n) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) {
                    System.out.println(k);
                }
            }
        }
    }

    public void twoSeparate(int n) {
        for (int i = 0; i < n; i++) {
            System.out.println(i);
        }

        for (int j = 0; j < n; j++) {
            System.out.println(j);
        }
    }

    public void loopIfLoop(int n) {
        for (int i = 0; i < n; i++) {
            if (i % 2 == 0) {
                for (int j = 0; j < n; j++) {
                    System.out.println(j);
                }
            }
        }
    }

    public int fact(int n) {
        if (n <= 1) {
            return 1;
        }

        return n * fact(n - 1);
    }

    public void sorted(List<Integer> list) {
        Collections.sort(list);
    }
}
