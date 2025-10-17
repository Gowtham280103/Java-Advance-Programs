import java.util.concurrent.Semaphore;

public class RateLimiterWithSemaphore {
    private final Semaphore semaphore;
    private final int permitsPerSecond;

    public RateLimiterWithSemaphore(int permitsPerSecond) {
        this.permitsPerSecond = permitsPerSecond;
        this.semaphore = new Semaphore(permitsPerSecond);
        refill();
    }

    private void refill() {
        Thread refillThread = new Thread(() -> {
            while (true) {
                semaphore.release(permitsPerSecond - semaphore.availablePermits());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        refillThread.setDaemon(true);
        refillThread.start();
    }

    public boolean tryAcquire() {
        return semaphore.tryAcquire();
    }

    public static void main(String[] args) {
        RateLimiterWithSemaphore limiter = new RateLimiterWithSemaphore(3); // 3 permits/sec

        for (int i = 0; i < 10; i++) {
            if (limiter.tryAcquire()) {
                System.out.println("Request " + i + " allowed");
            } else {
                System.out.println("Request " + i + " denied - rate limit exceeded");
            }

            try {
                Thread.sleep(200); // simulate request interval
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
