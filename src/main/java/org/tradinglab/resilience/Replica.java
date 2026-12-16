package org.tradinglab.resilience;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.tradinglab.storage.Journal;
import org.tradinglab.storage.Journal.Event;

public final class Replica {
    private Replica() {}

    public static long sync(Path secondary,List<Event> committed) throws IOException { throw new UnsupportedOperationException("Day 29"); }
}
