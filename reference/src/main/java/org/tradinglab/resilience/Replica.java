package org.tradinglab.resilience;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.tradinglab.storage.Journal;
import org.tradinglab.storage.Journal.Event;

public final class Replica {
    private Replica() {}

    public static long sync(Path secondary,List<Event> committed) throws IOException {
        var current = Journal.read(secondary).events();
        if (committed.size() < current.size() || !current.equals(committed.subList(0,current.size()))) {
            throw new IOException("divergent replica");
        }
        for (int i=current.size();i<committed.size();i++) {
            if (committed.get(i).seq() != i+1L) throw new IOException("primary gap");
        }
        for (var event : committed.subList(current.size(),committed.size())) Journal.append(secondary,event);
        return committed.size();
    }
}
