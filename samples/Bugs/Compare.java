
class Compare {
    // Expected: 1 finding
    void lit(String name) {
        if (name == "admin") {
            System.out.println("Admin");
        }
    }
    // Expected: 1 finding
    void litLeft(String name) {
        if ("admin" == name) {
            System.out.println("Admin");
        }
    }
    // Expected: 1 finding
    void notEq(String name) {
        if (name != "admin") {
            System.out.println("Not admin");
        }
    }
    // Expected: 0 findings
    void nullCheck(String name) {
        if (name == null) {
            System.out.println("Null");
        }
    }
    // Expected: 0 findings
    void ints(int number) {
        if (number == 5) {
            System.out.println("Five");
        }
    }
    // Expected: 0 findings
    void equalsOk(String name) {
        if (name.equals("admin")) {
            System.out.println("Admin");
        }
    }
    // Expected: 0 findings under the current rule's documented limit
    void twoVars(String first, String second) {
        if (first == second) {
            System.out.println("Same reference");
        }
    }
}
