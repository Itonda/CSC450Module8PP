import java.util.concurrent.CountDownLatch;

public class ThreadCounterApp {
    
    // Thread coordination: ensures downThread waits for upThread
    private static final CountDownLatch latch = new CountDownLatch(1);
    
    // Console output protection: prevents interleaved printing
    private static final Object consoleLock = new Object();
    
    // Shared counter: visible across threads
    private static volatile int counter = 0;
    
    /**
     * Main method that orchestrates thread creation and execution.
     * Creates two threads using lambda expressions and waits for their completion.
     */
    public static void main(String[] args) {
        // Create threads using lambda expressions
        Thread upThread = new Thread(() -> countUp());
        Thread downThread = new Thread(() -> countDown());
        
        // Start both threads
        upThread.start();
        downThread.start();
        
        // Wait for both threads to complete
        try {
            upThread.join();
            downThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread interrupted");
        }
    }
    
    /**
     * Counts up from 0 to 20 and prints each value.
     * Signals completion via latch.countDown() to unblock the countdown thread.
     */
    private static void countUp() {
        // Reuse StringBuilder to reduce object allocation overhead
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i <= 20; i++) {
            counter = i;
            
            // Reset and prepare message outside lock to minimize critical section
            sb.setLength(0);
            sb.append("Count Up: ").append(i).append("\n");
            
            // Acquire lock only for printing
            synchronized(consoleLock) {
                System.out.print(sb.toString());
                System.out.flush();
            }
        }
        
        // Signal that count-up is complete
        latch.countDown();
    }
    
    /**
     * Waits for the count-up thread to complete, then counts down from 20 to 0.
     * Blocks on latch.await() until the upThread signals completion.
     */
    private static void countDown() {
        // Wait for count-up to complete
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return; // Exit if interrupted
        }
        
        StringBuilder sb = new StringBuilder();
        
        for (int i = 20; i >= 0; i--) {
            counter = i;
            
            sb.setLength(0);
            sb.append("Count Down: ").append(i).append("\n");
            
            synchronized(consoleLock) {
                System.out.print(sb.toString());
                System.out.flush();
            }
        }
    }
}