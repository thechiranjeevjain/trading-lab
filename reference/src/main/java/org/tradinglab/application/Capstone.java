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
    public static Report run(Path workspace) throws IOException {
        if (!Files.isDirectory(workspace) || Files.isSymbolicLink(workspace)) throw new IOException("use an empty owned directory");
        try (var entries = Files.list(workspace)) {
            if (entries.findAny().isPresent()) throw new IOException("lab directory must start empty");
        }
        var journal = workspace.resolve("orders.wal");
        var feed = new VenueFeed.Feed();
        VenueFeed.ingest(feed,new VenueFeed.Tick("synthetic",1,100,110_000,110_004));
        var market = VenueFeed.aggregate(feed,100,5).orElseThrow();
        var desk = new RfqBook.Desk();
        var quote = RfqBook.issue(desk,"client",Side.BUY,10,Pricing.quote(market,10,0,0),100,10);
        var accepted = RfqBook.accept(desk,quote.id(),"client",101).orElseThrow();
        var ledger = new PositionBook.Ledger();

        // Validate the fixed lab's position limit before writing the durable projection event.
        if (accepted.units() > 100) throw new IllegalStateException("bank limit");
        Journal.append(journal,new Journal.Event(1,-accepted.units()));
        var booked = PositionBook.book(ledger,accepted,100);

        var route = HedgeRouter.route("hedge",booked,0,List.of(
                new HedgeRouter.Liquidity("synthetic",market.bid(),market.ask(),10,true))).orElseThrow();
        var book = new PriceLevels.Book();
        Matching.submit(book,new Order("maker","EUR/USD",Side.SELL,market.ask(),10));
        long hedge = Matching.submit(book,route.order()).stream().mapToLong(Trade::units).sum();
        Journal.append(journal,new Journal.Event(2,hedge));

        var chunks = workspace.resolve("chunks");
        var manifest = ChunkStore.backup(journal,chunks,32);
        var manifestPath = workspace.resolve("manifest.tlm");
        ChunkStore.publishManifest(manifestPath,manifest);
        var restored = workspace.resolve("restored.wal");
        Restore.restore(chunks,ChunkStore.loadManifest(manifestPath),restored);
        if (Files.mismatch(journal,restored) != -1) throw new IOException("restore mismatch");
        var replay = Journal.read(restored);
        long bankUnits = Snapshots.replay(new Snapshots.Snapshot(0,Map.of()),replay.events())
                .values().getOrDefault("EUR/USD",0L);
        return new Report(quote.id(),accepted.ticks(),hedge,bankUnits,replay.events().size());
    }
}
