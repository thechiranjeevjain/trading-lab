package org.tradinglab.storage;

import java.util.*;
import java.util.concurrent.Callable;
import org.tradinglab.concurrency.TaskGraph;
import org.tradinglab.concurrency.TaskGraph.Outcome;

public final class BackupWorkflow {
    private BackupWorkflow() {}

    public static Map<String,Outcome> run(Callable<Void> snapshot,Callable<Void> copy,Callable<Void> verify,
            Callable<Void> publish) throws InterruptedException {
        return TaskGraph.run(Map.of(
                "snapshot",new TaskGraph.Job(Set.of(),snapshot),
                "copy",new TaskGraph.Job(Set.of("snapshot"),copy),
                "verify",new TaskGraph.Job(Set.of("copy"),verify),
                "publish",new TaskGraph.Job(Set.of("verify"),publish)),2);
    }
}
