package org.tradinglab.adapter.bench;

import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;

public final class DiagnosticLoad {
    private DiagnosticLoad() {}

    public static void main(String[] args) throws InterruptedException {
        int seconds = args.length == 0 ? 30 : Integer.parseInt(args[0]);
        if (seconds < 1 || seconds > 120) throw new IllegalArgumentException("choose 1 to 120 seconds");
        System.out.println("Synthetic lab PID=" + ProcessHandle.current().pid());
        var retained = new ArrayDeque<byte[]>();
        long start = System.nanoTime();
        while (System.nanoTime() - start < TimeUnit.SECONDS.toNanos(seconds)) {
            for (int i=0;i<32;i++) retained.addLast(new byte[32*1024]);
            while (retained.size() > 96) retained.removeFirst();
            Thread.sleep(10);
        }
        System.out.println("Retained blocks=" + retained.size());
    }
}
