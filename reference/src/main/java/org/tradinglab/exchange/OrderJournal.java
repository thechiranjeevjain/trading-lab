package org.tradinglab.exchange;

import java.io.IOException;
import java.util.List;

interface OrderJournal extends AutoCloseable {
    record Entry(DurableOrderFlow.Command command, DurableOrderFlow.Receipt receipt) {}

    List<Entry> read() throws IOException;
    void append(Entry entry) throws IOException;
    @Override
    void close() throws IOException;
}
