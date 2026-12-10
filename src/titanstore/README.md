# TitanStore — Distributed Key-Value Storage Engine (Java 21)

A custom LSM-Tree inspired key-value storage engine built from scratch in Java 21 without external database libraries.

## Architecture & Design Docs
- [01. Crash-Safe Storage Engine & Binary WAL Architecture](01-WAL-Storage-Architecture.pdf)

## Completed Modules
- **MemTable (`MemTable.java`):** Sorted in-memory store using `TreeMap` with Tombstone deletion markers.
- **Write-Ahead Log (`WriteAheadLog.java` & `LogEntry.java`):** Binary serialization via `ByteBuffer`, `CRC32` integrity checksums, `FileChannel.force(true)` durability, and crash recovery with torn-tail truncation.