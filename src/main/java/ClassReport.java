public class ClassReport {
    private final String class_name;
    private final int wmc;
    private final int fanIn;
    private final int fanOut;
    private final int cbo;
    private final int smellCount;
    private final boolean inCycle;
    private final int bugCount;

    public ClassReport(String class_name, int wmc, int fanIn, int fanOut, int cbo, int smellCount, boolean inCycle,int bugCount) {
        this.class_name = class_name;
        this.wmc = wmc;
        this.fanIn = fanIn;
        this.fanOut = fanOut;
        this.cbo = cbo;
        this.smellCount = smellCount;
        this.inCycle = inCycle;
        this.bugCount=bugCount;
    }

    public String getClass_name() {
        return class_name;
    }

    public int getWmc() {
        return wmc;
    }

    public int getFanIn() {
        return fanIn;
    }

    public int getFanOut() {
        return fanOut;
    }

    public int getCbo() {
        return cbo;
    }

    public int getSmellCount() {
        return smellCount;
    }

    public boolean isInCycle() {
        return inCycle;
    }

    public int getBugCount() {
        return bugCount;
    }

    @Override
    public String toString() {
        return "ClassReport{" +
                "class_name='" + class_name +
                ", wmc=" + wmc +
                ", fanIn=" + fanIn +
                ", fanOut=" + fanOut +
                ", cbo=" + cbo +
                ", smellCount=" + smellCount +
                ", inCycle=" + inCycle +
                ", bugCount= "+ bugCount+
                '}';
    }
}
