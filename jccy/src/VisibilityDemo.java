public class VisibilityDemo {
    static boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> {
            long n = 0;
            while (running) n++;
            System.out.println("running for: n=" + n + " iterations; n= " + n*6 + "instructions");
        });
        t.start();
        Thread.sleep(1000);
        running = false;
        t.join();
    }
}
