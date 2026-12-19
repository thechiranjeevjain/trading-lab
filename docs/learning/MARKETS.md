# Exchange mechanics and bank FX

## Exchange and order book

**Simple picture.** Two queues of people have price tags. Among sellers, the lowest tag goes first. Among buyers, the highest tag goes first. At the same price, the person who arrived first goes first. A person may have several units, so one trade can leave them in line. In the engine, orders are indexed by price and arrival order, and the contract determines a trade's execution price.

**From first principles.** A limit buy can trade only when its limit is at least the resting ask. A limit sell has the opposite inequality. In the lab, the resting order sets the price. Fill up to the smaller remaining quantity. Advance the order or price level only when the current resting quantity is exhausted. A cancel releases the unused hold. Reject an invalid order before it can change the book or reservation state.

```mermaid
flowchart TD
    O["Incoming limit order"] --> V{"Valid and affordable?"}
    V -- "No" --> R["Reject without a new fill"]
    V -- "Yes" --> B["Reserve quote cash or base units"]
    B --> C{"Best opposite price crosses?"}
    C -- "Yes" --> F["Fill at resting price using FIFO"]
    F --> S["Settle both sides and update remaining hold"]
    S --> M{"Incoming quantity remains?"}
    M -- "Yes" --> C
    M -- "No" --> D["Return the result"]
    C -- "No" --> Q["Rest remaining size if the order contract allows"]
```

For EUR/USD, price is **USD per EUR**, order quantity is **EUR**, and multiplying them gives **USD**. A price of 110,004 ticks times 5 EUR is 550,020 USD tick-units, or USD 5.50020 with the lab's tick size. If a buy reserves at 110,010 ticks for 5 EUR, its initial hold is 550,050 tick-units. The full fill settles 550,020 and releases the 30 tick-unit difference. Check the buyer and seller balance deltas, the remaining quantity and the receipt. [Exact FX units and examples](../glossary/FX_MATH.md)

**Try to disprove it.** Put two makers at the same ask, then send a crossing buy that cannot consume both. Which order stays and where? Repeat at two different asks, then check that final notional is the sum of per-fill notionals. A fill count alone would miss equal-size trades at the wrong price. [Day 2 order book](../../curriculum/day-02/README.md) · [Day 3 matching](../../curriculum/day-03/README.md) · [Day 5 risk](../../curriculum/day-05/README.md)

## Bank pricing and inventory

**Simple picture.** A dealer quotes a price from its own book and carries the inventory after a trade. An exchange matches resting interest between participants. Ask whose book will change before choosing a sign.

```mermaid
sequenceDiagram
    participant C as Client
    participant B as Synthetic bank
    participant D as Venue data
    participant E as Exchange
    C->>B: Request a quote for a size and side
    B->>D: Read fresh eligible prices
    B->>B: Apply spread, credit and inventory rules
    B-->>C: Return quote ID, price and expiry
    C->>B: Accept the quote before expiry
    B->>B: Book client leg and measure resulting inventory
    opt Hedge under the routing rule
        B->>E: Place synthetic hedge order
        E-->>B: Return hedge fill
        B->>B: Update inventory after the hedge
    end
```

**From first principles.** A client buying EUR reduces the bank's EUR balance and increases its USD balance. The reverse applies for a client sell. A hedge is a second leg with its own price and outcome. Marked value uses one stated mark and signed inventory. Realized P&L requires a lot-closing convention. Wider spreads in the lab cover defined input adjustments. Inventory skew changes prices to encourage flow that reduces inventory. The lab formula is a teaching model, and the unit tests specify its exact caps and rounding. [FX pricing and P&L rules](../glossary/FX_MATH.md)

**Try to disprove it.** Accept the same quote ID at the expiry boundary and compare with one tick of time before expiry. Then predict the bank's signs if the client buys 250 EUR from a book long 300 EUR. The bank should be long 50 EUR before any hedge. A matching-engine latency figure says little about the freshness of the price used here. [Day 7 pricing](../../curriculum/day-07/README.md) · [Day 8 RFQ](../../curriculum/day-08/README.md) · [Day 10 hedging](../../curriculum/day-10/README.md)
