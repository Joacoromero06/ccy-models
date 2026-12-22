public class CopyOnWritePattern {
    public static class MarkovChain {
        public static final class Snapshot {
            final int [][] m; // nunca cambia la referencia, se crea otra sanpshot si se necesita
            Snapshot(int [][] m) { this.m = m; }
        }
        private volatile Snapshot current = new Snapshot(new int[32][32]);

        public int advance(int i, int j) { return current.m[i][j]; } // muchos readers mientras hay un writter
        public synchronized void update(int i, int j, int x) { // solo un writter al mismo tiempo
            int [][] copy = new int[32][];
            for (int k = 0; k < 32; ++k) copy[k] = current.m[k].clone();
            copy[i][j] = x;
            this.current = new Snapshot(copy); // como current es volatile cualquier read que intente al mismo tiempo que la asignacion pasara despues de la signacion
        }
        public static void main(String[] args) throws InterruptedException{
            MarkovChain mc = new MarkovChain();
            Runnable writersRoutine = new Runnable() {
                @Override
                public void run() {
                    for (int k = 0; k < 1_000_000; ++k) mc.update(k%32, 31-k%32, k<<(k%32));
                }
            };
            Runnable readersRoutine = new Runnable() {
                public void run() {
                    for (int k = 0; k < 5_000_000; ++k) mc.advance(k%32, 31-k%32);
                }
            };
            Thread[] writters = new Thread[3];
            for (int i = 0; i < 3; i++) writters[i] = new Thread(writersRoutine);

            Thread[] readers = new Thread[5];
            for (int i = 0; i < 5; i++) readers[i] = new Thread(readersRoutine);

            for (int i = 0; i < 3; i++) writters[i].start();
            for (int i = 0; i < 5; i++) readers[i].start();
            for (int i = 0; i < 3; i++) writters[i].join();
            for (int i = 0; i < 5; i++) readers[i].join();

            System.out.println("Had been executed 3millons of concurrent updated and 15millons of concurrent reads");
        }
    }

}
