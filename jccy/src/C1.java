import java.nio.Buffer;

public class C1 {
    public static class Cache {
        byte[] buff;
        public Cache(){
            buff = new byte[1024];
        }
        public byte read(int offset){ return buff[offset<1024? offset : 0]; }
        public void write(int offset, byte x){ buff[offset] = x; }
    }
    public static class MarkovChain {
        int[][] matrix;
        public MarkovChain(){
            matrix = new int[32][32];
        }
        public void update(int i, int j, int x) { matrix[i][j] = x; }
        public int advance(int stateI, int stateJ) { return matrix[stateI][stateJ]; }
    }

    public static void main(String[] args){
        Cache c = new Cache();
        MarkovChain mc = new MarkovChain();

        Thread A = new Thread() {
            public void run(){

                if (!ImportantLogic.flag) {
                    ImportantLogic.important = 'a';
                }
            }
        };
    }
}
