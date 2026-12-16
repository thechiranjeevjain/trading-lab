package org.tradinglab.storage;

import java.util.*;
import java.util.concurrent.Callable;
import org.tradinglab.concurrency.TaskGraph;
import org.tradinglab.concurrency.TaskGraph.Outcome;

public final class BackupWorkflow {
    private BackupWorkflow() {}

    public static Map<String,Outcome> run(Callable<Void> snapshot,Callable<Void> copy,Callable<Void> verify,
            Callable<Void> publish) throws InterruptedException { throw new UnsupportedOperationException("Day 23"); }
}
