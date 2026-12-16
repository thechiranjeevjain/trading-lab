# TradingLab glossary

Use the [FX maths sheet](FX_MATH.md) for worked examples and formulas by lesson.

| Term | Lab meaning |
|---|---|
| EUR/USD | USD per EUR, EUR base and USD quote |
| Tick | 0.00001 USD per base EUR in this lab |
| Quantity | Positive whole base units |
| Quote notional | Price ticks × whole base units, in USD tick-units |
| Bid / ask | Buy and sell prices from the quoting party's view |
| Spread / mid | Ask minus bid; midpoint between both prices |
| Marketable limit | Limit crosses an opposing price while retaining a price cap or floor |
| Trade | Executed quantity between two order IDs at a venue, or client versus bank in OTC |
| Price-time | Best eligible price first, then earliest resting arrival at equal price |
| RFQ | Client asks for a sized quote. Acceptance references client-bound quote ID and TTL |
| Skew | Center adjustment to manage the quoting bank's inventory exposure |
| Hedge | Separate synthetic venue trade to offset bank inventory |
| Internalization | Opposing client flow offsets risk inside the bank |
| Position / cash | Signed base units and signed USD tick-units from the actor's perspective |
| Marked P&L | Cash plus inventory at current mark in the simplified zero-start lab |
| WAL / watermark | Write-ahead journal; highest contiguous accepted/committed/replayed sequence depending on context |
| RPO / RTO | Recovery-point and recovery-time objectives |
| FIX | Financial Information eXchange session protocol for counterparty messages |
| Backpressure | Explicit response when incoming work exceeds service capacity |
| MCP | Model Context Protocol used for bounded diagnostic calls |
