import java.util.concurrent.atomic.AtomicInteger;

public class AtomicityDemo {
    static volatile int vol = 0;
    static final Object lock = new Object();
    static int sync;
    static final AtomicInteger atomic = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        Runnable r = () -> {
            for (int i = 0; i < 1_000_000; ++i) {
                vol++;
                synchronized (lock) {sync++;}
                atomic.incrementAndGet();
            }
        };
        Thread a = new Thread(r); Thread b = new Thread(r);
        a.start(); b .start(); a.join(); b.join();
        System.out.println("vol = " + vol);
        System.out.println("sync = " + sync);
        System.out.println("atomic = " + atomic);
    }
}
