# CodeAlpha_StockTradingPlatform

Console stock trading simulator in Java (CodeAlpha Java Internship, Task 2).

## Features
- Market data for 8 stocks with price, change and % change
- Buy and sell with validation (enough cash, enough shares)
- Portfolio view: average cost, current value, profit/loss, realized profit, overall return
- Transaction history
- Advance the day to simulate random price moves; performance over time is recorded and shown as a text chart
- Everything is saved automatically to `portfolio.txt` and reloaded on the next start

## Run
Requires JDK 17 or newer.

```bash
mkdir out
javac -d out src/*.java
java -cp out TradingPlatform
```

You start with $10,000 virtual cash. Delete `portfolio.txt` to start over.

## OOP design
| Class | Role |
|-------|------|
| `Stock` | Symbol, name, current and previous price |
| `Market` | Holds stocks and simulates daily price changes |
| `User` | Cash, holdings, transactions, performance snapshots; `buy` / `sell` |
| `Holding` | Shares owned of one stock and average cost |
| `Transaction` | Immutable record of a buy or sell |
| `DataStore` | File persistence |
| `TradingPlatform` | Console menu |
