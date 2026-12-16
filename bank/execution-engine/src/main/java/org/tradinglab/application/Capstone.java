package org.tradinglab.application;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.tradinglab.bank.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.*;
import org.tradinglab.storage.*;

public final class Capstone {
    private Capstone() {}
    public record Report(long quoteId,long clientTicks,long hedgeUnits,long restoredBankUnits,long journalEvents) {}
    public static Report run(Path workspace) throws IOException { throw new UnsupportedOperationException("Day 41"); }
}
