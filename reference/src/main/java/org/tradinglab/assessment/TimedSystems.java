package org.tradinglab.assessment;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import org.tradinglab.concurrency.TaskGraph;
import org.tradinglab.storage.PositionalCopy;

public final class TimedSystems {
    private TimedSystems() {}

    public static List<String> schedule(Map<String,Set<String>> parents) {
        return TaskGraph.order(parents);
    }

    public static long copy(Path src,Path dest,int chunk,int workers) throws IOException,InterruptedException {
        return PositionalCopy.copy(src,dest,chunk,workers);
    }
}
