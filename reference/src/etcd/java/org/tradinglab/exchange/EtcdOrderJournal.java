package org.tradinglab.exchange;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.lease.LeaseKeepAliveResponse;
import io.etcd.jetcd.options.GetOption;
import io.etcd.jetcd.options.PutOption;
import io.etcd.jetcd.op.Cmp;
import io.etcd.jetcd.op.CmpTarget;
import io.etcd.jetcd.op.Op;
import io.etcd.jetcd.support.CloseableClient;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** A lease-backed election and the authoritative journal for the clustered Day 41 track. */
public final class EtcdOrderJournal implements OrderJournal {
    private static final int LEASE_SECONDS = 5;
    private static final GetOption RECORDS = GetOption.builder().isPrefix(true)
            .withSortField(GetOption.SortTarget.KEY).withSortOrder(GetOption.SortOrder.ASCEND).build();

    public record Primary(DurableOrderFlow flow, long epoch, long leaseId) {}

    private final KV kv;
    private final CloseableClient keepAlive;
    private final ByteSequence leader;
    private final String records;
    private final long epoch;

    private EtcdOrderJournal(Client client, String namespace, ByteSequence leader, long leaseId, long epoch) {
        kv = client.getKVClient();
        this.leader = leader;
        records = recordPrefix(namespace);
        this.epoch = epoch;
        keepAlive = client.getLeaseClient().keepAlive(leaseId, new StreamObserver<LeaseKeepAliveResponse>() {
            @Override public void onNext(LeaseKeepAliveResponse response) {}
            @Override public void onError(Throwable error) {
                System.out.println("LEASE_LOST " + epoch);
            }
            @Override public void onCompleted() {}
        });
    }

    public static URI endpoint(String address) {
        var endpoint = URI.create(address);
        if (!"http".equals(endpoint.getScheme()) || !"127.0.0.1".equals(endpoint.getHost())
                || endpoint.getPort() < 1 || endpoint.getPort() > 65_535
                || !endpoint.getRawPath().isEmpty() || endpoint.getRawQuery() != null
                || endpoint.getRawFragment() != null || endpoint.getRawUserInfo() != null) {
            throw new IllegalArgumentException("expected http://127.0.0.1:<port>");
        }
        return endpoint;
    }

    public static Primary elect(Client client, String namespace, String node) throws IOException, InterruptedException {
        validateNamespace(namespace);
        if (!node.matches("[a-zA-Z0-9-]{1,40}")) {
            throw new IllegalArgumentException("use a simple node name");
        }
        var kv = client.getKVClient();
        var leases = client.getLeaseClient();
        var leader = bytes("/" + namespace + "/leader");
        boolean standbyReported = false;
        while (true) {
            var current = await(kv.get(leader)).getKvs();
            if (current.isEmpty()) {
                long leaseId = await(leases.grant(LEASE_SECONDS)).getID();
                long epoch = tryElect(kv, leader, bytes(node), leaseId);
                if (epoch > 0) {
                    var journal = new EtcdOrderJournal(client, namespace, leader, leaseId, epoch);
                    return new Primary(DurableOrderFlow.open(journal), epoch, leaseId);
                }
                await(leases.revoke(leaseId));
            } else if (!standbyReported) {
                System.out.println("STANDBY " + current.getFirst().getCreateRevision());
                standbyReported = true;
            }
            Thread.sleep(150);
        }
    }

    static long tryElect(KV kv, ByteSequence leader, ByteSequence node, long leaseId) throws IOException {
        var result = await(kv.txn()
                .If(new Cmp(leader, Cmp.Op.EQUAL, CmpTarget.version(0)))
                .Then(Op.put(leader, node, PutOption.builder().withLeaseId(leaseId).build()))
                .commit());
        return result.isSucceeded() ? result.getHeader().getRevision() : 0;
    }

    /** Reads and replays a committed prefix without entering the election. */
    public static List<DurableOrderFlow.Receipt> committedReceipts(Client client, String namespace)
            throws IOException {
        validateNamespace(namespace);
        return DurableOrderFlow.replayedReceipts(readRecords(client.getKVClient(), recordPrefix(namespace)));
    }

    @Override
    public List<Entry> read() throws IOException {
        return readRecords(kv, records);
    }

    private static List<Entry> readRecords(KV kv, String records) throws IOException {
        var entries = new ArrayList<Entry>();
        for (var record : await(kv.get(bytes(records), RECORDS)).getKvs()) {
            var entry = OrderCommitLog.decode(ByteBuffer.wrap(record.getValue().getBytes()));
            if (!record.getKey().equals(recordKey(records, entry.receipt().sequence()))) {
                throw new IOException("etcd journal key disagrees with frame");
            }
            entries.add(entry);
        }
        return entries;
    }

    @Override
    public void append(Entry entry) throws IOException {
        var record = recordKey(records, entry.receipt().sequence());
        var frame = ByteSequence.from(OrderCommitLog.encode(entry).array());
        var result = await(kv.txn()
                .If(new Cmp(leader, Cmp.Op.EQUAL, CmpTarget.createRevision(epoch)),
                        new Cmp(record, Cmp.Op.EQUAL, CmpTarget.version(0)))
                .Then(Op.put(record, frame, PutOption.DEFAULT))
                .commit());
        if (!result.isSucceeded()) throw new DurableOrderFlow.Fenced();
    }

    private static void validateNamespace(String namespace) {
        if (!namespace.matches("day41-[a-z0-9-]{1,60}")) {
            throw new IllegalArgumentException("use a day41-* lab namespace");
        }
    }

    private static String recordPrefix(String namespace) {
        return "/" + namespace + "/orders/";
    }

    private static ByteSequence recordKey(String records, long sequence) {
        return bytes(records + String.format(Locale.ROOT, "%020d", sequence));
    }

    private static ByteSequence bytes(String text) {
        return ByteSequence.from(text, StandardCharsets.UTF_8);
    }

    private static <T> T await(Future<T> request) throws IOException {
        try {
            return request.get(3, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("etcd request interrupted", interrupted);
        } catch (ExecutionException | TimeoutException uncertain) {
            throw new IOException("etcd request outcome unavailable", uncertain);
        }
    }

    @Override
    public void close() {
        keepAlive.close();
    }
}
