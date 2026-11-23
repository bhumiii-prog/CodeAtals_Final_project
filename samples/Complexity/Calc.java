public class Calc {

    // Expected complexity: 1
    public int straight(int x) {
        return x + 1;
    }

    // Expected complexity: 2
    public int oneIf(int x) {
        if (x > 0) {
            return x;
        }
        return 0;
    }

    // Expected complexity: 2
    public int ifElse(int x) {
        if (x > 0) {
            return 1;
        } else {
            return -1;
        }
    }

    // Expected complexity: 3
    public int loopIf(int n) {
        int count = 0;

        for (int i = 0; i < n; i++) {
            if (i % 2 == 0) {
                count++;
            }
        }

        return count;
    }

    // Expected complexity: 4
    public int logic(int a, int b, int c) {
        if (a > 0 && b > 0 || c > 0) {
            return 1;
        }

        return 0;
    }

    // Expected complexity: 4
    public int pick(int x) {
        switch (x) {
            case 1:
                return 10;

            case 2:
                return 20;

            case 3:
                return 30;

            default:
                return -1;
        }
    }

    // Expected complexity: 3
    public int guard(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        } catch (NullPointerException e) {
            return -2;
        }
    }

    // Expected complexity: 2
    public int tern(int x) {
        return x > 0 ? 1 : -1;
    }

    // Expected complexity: 3
    public int loops(int n) {
        int i = 0;

        while (i < n) {
            i++;
        }

        do {
            i--;
        } while (i > 0);

        return i;
    }
}