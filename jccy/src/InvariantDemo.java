public class InvariantDemo {
    public static class Row {
        int a = 50;
        int b = 50;

        public Row() {}
        public synchronized void set(int x) { a = x; b = 100-x; }
        public synchronized int sum() { return this.a + this.b; }
    }
    public static void main(String[] args) {
        int invariantViolations = 0;
        Row row = new Row();
        Thread t = new Thread(() -> {
          for (int i = 0; i < 50_000_000; ++i) row.set(i % 100);
        });
        t.start();
        while (t.isAlive()) if (row.sum() != 100) invariantViolations++;
        System.out.println("invariant violations = " + invariantViolations);

    }
}
