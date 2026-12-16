package org.tradinglab.adapter.fix;

import quickfix.*;
import quickfix.field.*;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.NewOrderSingle;

import java.io.ByteArrayInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class LocalFix {
    private LocalFix() {}

    public static void main(String[] args) throws Exception {
        System.out.println(exchange());
    }

    public static List<String> exchange() throws Exception {
        int port;
        try (var reservation = new ServerSocket(0,1,InetAddress.getLoopbackAddress())) {
            port = reservation.getLocalPort();
        }
        var loggedIn = new CompletableFuture<SessionID>();
        var replies = new LinkedBlockingQueue<String>();
        var accepted = ConcurrentHashMap.<String>newKeySet();
        Application venue = new ApplicationAdapter() {
            @Override public void fromApp(Message request,SessionID session) throws FieldNotFound {
                String id = request.getString(ClOrdID.FIELD);
                char side = request.getChar(Side.FIELD);
                boolean fill = accepted.add(id);
                double qty = fill ? request.getDouble(OrderQty.FIELD) : 0;
                double price = fill ? request.getDouble(Price.FIELD) : 0;
                var report = new ExecutionReport(new OrderID("venue-" + id),
                        new ExecID((fill ? "fill-" : "reject-") + id),
                        new ExecType(fill ? ExecType.TRADE : ExecType.REJECTED),
                        new OrdStatus(fill ? OrdStatus.FILLED : OrdStatus.REJECTED),new Side(side),
                        new LeavesQty(0),new CumQty(qty),new AvgPx(price));
                report.set(new ClOrdID(id));
                report.set(new Symbol(request.getString(Symbol.FIELD)));
                if (fill) {
                    report.set(new LastQty(qty));
                    report.set(new LastPx(price));
                } else {
                    report.set(new Text("duplicate client action"));
                }
                send(report,session);
            }
        };
        Application client = new ApplicationAdapter() {
            @Override public void onLogon(SessionID session) {
                loggedIn.complete(session);
            }
            @Override public void fromApp(Message report,SessionID session) throws FieldNotFound {
                replies.add(report.getString(ExecID.FIELD));
            }
        };
        var serverSettings = settings(true,port);
        var clientSettings = settings(false,port);
        var acceptor = new SocketAcceptor(venue,new MemoryStoreFactory(),serverSettings,
                new ScreenLogFactory(false,false,false),new DefaultMessageFactory());
        var initiator = new SocketInitiator(client,new MemoryStoreFactory(),clientSettings,
                new ScreenLogFactory(false,false,false),new DefaultMessageFactory());
        try {
            acceptor.start();
            initiator.start();
            var session = loggedIn.get(8,TimeUnit.SECONDS);
            var result = new ArrayList<String>();
            for (int attempt=0;attempt<2;attempt++) {
                var order = new NewOrderSingle(new ClOrdID("lab-1"),new Side(Side.BUY),
                        new TransactTime(LocalDateTime.now(ZoneOffset.UTC)),new OrdType(OrdType.LIMIT));
                order.set(new Symbol("EUR/USD"));
                order.set(new OrderQty(10));
                order.set(new Price(1.10025));
                send(order,session);
                String reply = replies.poll(8,TimeUnit.SECONDS);
                if (reply == null) throw new IllegalStateException("expected execution report");
                result.add(reply);
            }
            return List.copyOf(result);
        } finally {
            initiator.stop(true);
            acceptor.stop(true);
        }
    }

    private static SessionSettings settings(boolean acceptor,int port) throws ConfigError {
        String peer = acceptor ? "VENUE" : "DESK";
        String target = acceptor ? "DESK" : "VENUE";
        String host = acceptor ? "SocketAcceptAddress" : "SocketConnectHost";
        String networkPort = acceptor ? "SocketAcceptPort" : "SocketConnectPort";
        String doc = """
                [default]
                ConnectionType=%s
                StartTime=00:00:00
                EndTime=00:00:00
                NonStopSession=Y
                HeartBtInt=10
                ReconnectInterval=1
                UseDataDictionary=Y
                DataDictionary=FIX44.xml
                PersistMessages=N
                [session]
                BeginString=FIX.4.4
                SenderCompID=%s
                TargetCompID=%s
                %s=127.0.0.1
                %s=%d
                """.formatted(acceptor ? "acceptor" : "initiator",peer,target,host,networkPort,port);
        return new SessionSettings(new ByteArrayInputStream(doc.getBytes(StandardCharsets.US_ASCII)));
    }

    private static void send(Message msg,SessionID id) {
        try {
            if (!Session.sendToTarget(msg,id)) throw new IllegalStateException("session not ready");
        } catch (SessionNotFound e) {
            throw new IllegalStateException(e);
        }
    }
}
