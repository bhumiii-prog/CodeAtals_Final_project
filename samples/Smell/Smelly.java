
public class Smelly {

    // Expected: no finding
    public void shortOne() {
        int x = 1;
        x++;
        x++;
    }

    // Exactly 30 lines, including signature and closing brace.
    // Expected: no finding
    public void exactly30() {
        int x = 0;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
    }

    // 37 lines total: signature + 35 statements + closing brace.
    // Expected: long-method, value 37
    public void longOne() {
        int x = 0;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
        x++;
    }

    // Expected: deep-nesting, value 5
    public void deep(int a, int b, int c, int d, int e) {
        if (a > 0) {
            if (b > 0) {
                if (c > 0) {
                    if (d > 0) {
                        if (e > 0) {
                            System.out.println("Deep nesting");
                        }
                    }
                }
            }
        }
    }

    // Expected: no finding; else-if chain has depth 1
    public void elseChain(int x) {
        if (x == 1) {
            System.out.println("One");
        } else if (x == 2) {
            System.out.println("Two");
        } else if (x == 3) {
            System.out.println("Three");
        } else {
            System.out.println("Other");
        }
    }

    // Expected: no finding; nesting depth 2
    public void loopsTwo(int n) {
        for (int i = 0; i < n; i++) {
            while (i < n) {
                break;
            }
        }
    }
}
