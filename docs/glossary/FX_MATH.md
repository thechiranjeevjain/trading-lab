# FX maths for TradingLab

Start with **price scale, quantity and quote notional** on Day 1. Add fills, reservations, pricing, inventory and hedging when the corresponding lesson calls for them. Work each example by hand with units before turning it into an assertion.

## Day 01 · Price scale and notional

EUR/USD quotes **USD per EUR**. EUR is the base currency and USD is the quote currency. Quantity is whole EUR in this lab. [CME FX quote conventions](https://www.cmegroup.com/education/courses/introduction-to-fx/understanding-fx-quote-conventions)

| Quantity | Calculation |
|---|---|
| Price in USD per EUR | `priceTicks × 0.00001` |
| Quote notional in USD tick-units | `priceTicks × quantityEUR` |
| Quote notional in USD | `quoteTickUnits × 0.00001` |
| Price move in EUR/USD pips | `priceChangeTicks ÷ 10` |

The lab uses a price tick of 0.00001 USD per EUR. One EUR/USD pip is 0.0001 USD per EUR, or 10 lab ticks. Trading increments depend on the instrument and venue. [CME FX product specifications](https://www.cmegroup.com/trading/fx/fx-link.html)

Example with synthetic data. A price of **110,037 ticks** means **1.10037 USD per EUR**. An order for **20,000 EUR** has quote notional of **2,200,740,000 USD tick-units**, or **22,007.40 USD**. This exceeds a 32-bit signed integer. Check arithmetic for overflow and apply any display rounding at the boundary. [Day 01 assignment](../../curriculum/day-01/README.md)

## Day 03 · Partial fills

For positive fill quantities `qᵢ` at prices `pᵢ` in ticks:

```text
filled quantity = Σ qᵢ
total quote tick-units = Σ (qᵢ × pᵢ)
quantity-weighted average fill price = total quote tick-units ÷ filled quantity
remaining quantity = original quantity − filled quantity
```

Three EUR at 110,002 ticks and two EUR at 110,005 ticks average **110,003.2 ticks**. Maintain the exact numerator and quantity for reconciliation and choose an explicit rounding policy if you display the average. An order with no fills has no average fill price. Match the resting-price rule in the exercise. [Day 03 assignment](../../curriculum/day-03/README.md)

## Day 05 · Venue reservations

- For a buy, reserve `limitTicks × remainingBaseUnits` from available quote cash.
- For a sell, reserve `remainingBaseUnits` from available base inventory.
- Available balance equals booked balance minus outstanding reservations in that currency. Book a fill at its execution price and recalculate the remaining reservation at the limit. Release the unused reservation on cancellation.

Example. Reserve **120,000,000** quote tick-units for a 1,000 EUR buy at 120,000 ticks. A 400 EUR fill at 119,990 ticks consumes **47,996,000** quote tick-units. The remaining 600 EUR reserve **72,000,000** quote tick-units. The favorable price releases **4,000** quote tick-units. [Day 05 assignment](../../curriculum/day-05/README.md)

## Days 06–08 · Bid, ask, spread and bank pricing

For eligible venue quotes, take the highest bid and lowest ask. The lab returns no aggregate when nothing remains fresh or when the resulting bid exceeds the ask.

```text
mid = (bid + ask) ÷ 2
spread = ask − bid
relative spread in basis points = (spread ÷ mid) × 10,000
```

Use a wider or fractional representation if needed for half-tick midpoints and intermediate arithmetic. A client buying EUR pays the bank ask. A client selling EUR receives the bank bid.

TradingLab's synthetic pricing rule starts with the valid consolidated bid and ask. It widens both edges by `1 + floor(quantityEUR ÷ 100) + volatilityTicks`. It then moves both sides by the negative of `truncateTowardZero(bankInventoryEUR ÷ 100)` ticks. Positive inventory therefore moves both bank quotes down once the position reaches the skew threshold. Treat the constants as parameters of the exercise. [Market data](../../curriculum/day-06/README.md) · [Pricing](../../curriculum/day-07/README.md) · [RFQs](../../curriculum/day-08/README.md)

**Worked bank quote.** Suppose the consolidated EUR/USD market is 110,020 bid and 110,025 ask in ticks. A 250 EUR request and a volatility input of 2 ticks add 5 ticks to each side of the spread. The bank is long 300 EUR, so inventory skew lowers each price by 3 ticks. The final bank quote is **110,012 bid and 110,027 ask**, or **1.10012 / 1.10027**. A client buy trades at the ask and reduces the bank's EUR inventory to 50 before any hedge.

**Interview extension.** Ask whether the dealer can hedge the requested size at the displayed price. If the hedge consumes several levels, use their executable quantities and prices to estimate the weighted average hedge price for that side. Treat the estimate, quote expiry, and available inventory or credit as distinct inputs. Dealers can offset risk against later opposing client flow or hedge inventory externally. [BIS on FX dealer internalisation and liquidity](https://www.bis.org/publications/qr-201912/fx-trade-execution-complex-and-highly-fragmented)

## Days 09–10 · Position, P&L and hedge size

Write the signs from the **bank's** perspective. For a trade at `priceTicks` and quantity `q`:

| Client side | Change in bank EUR inventory | Change in bank USD tick-units |
|---|---:|---:|
| Client buys EUR | `−q` | `+(priceTicks × q)` |
| Client sells EUR | `+q` | `−(priceTicks × q)` |

```text
marked book value = cashTickUnits + inventoryEUR × markTicks
desired hedge size = max(0, abs(inventoryEUR) − inventoryBandEUR)
routed hedge size = min(desired hedge size, eligible venue capacity)
```

For the lab's zero-start book without cash transfers, marked book value is marked P&L. For a book with opening balances and net external cash flows, subtract the opening marked value and the net external flows over the measurement window. A short inventory hedges by buying EUR. A long inventory hedges by selling EUR. Apply the hedge to inventory only when it fills. [Bank execution](../../curriculum/day-09/README.md) · [Hedging](../../curriculum/day-10/README.md)

**Worked hedge.** The bank sells 25,000 EUR to a client at 1.10245 USD per EUR. It is now short 25,000 EUR and has 27,561.25 USD cash. At a mark of 1.10242 its marked P&L is 0.75 USD. If it buys back the full 25,000 EUR at 1.10240, it pays 27,560.00 USD and ends flat with 1.25 USD realized P&L before fees.

For a matched closing lot, realized P&L is `q × (exit − entry)` on a long or `q × (entry − exit)` on a short, with prices in the same units. Allocating overlapping lots needs an explicit rule such as FIFO. The lab code implements marked value, and lot-level realized P&L is an extension.

## Optional · Forward points

For EUR/USD, a simple covered-interest-parity example uses `forward = spot × (1 + rateUSD × yearFractionUSD) ÷ (1 + rateEUR × yearFractionEUR)`. Both rates accrue over the same maturity using their respective year fractions. `Forward points = forward − spot` in exchange-rate units, and dividing by 0.0001 expresses the EUR/USD difference in pips. This is a theoretical relationship with comparable funding assumptions. Cross-currency basis can affect observed pricing. [Boston Fed working paper, section 3](https://www.bostonfed.org/-/media/Documents/Workingpapers/PDF/2017/cpp1703.pdf#page=7) · [CME forward points and basis](https://www.cmegroup.com/articles/whitepapers/covered-interest-parity-implied-forward-foreign-exchange-swaps-cross-currency-basis-and-cme-estr-futures.html)

## Quick self-check

1. Day 1. Convert 109,875 ticks and 16,000 EUR into a EUR/USD price, USD tick-units and USD.
2. Days 3–5. A bid for 1,000 EUR receives two 250 EUR fills at 109,800 and 109,820 ticks. What are the fill VWAP and remaining reserve at a 110,000-tick limit?
3. Days 7–10. Work out the bank's quote for a small RFQ, the cash and inventory signs after a client buy, and the residual exposure if the hedge only fills half.
