# GIUNet — a reliable chat protocol over UDP

A two-way chat client and server built on raw UDP datagrams, with a handshake,
sequence numbers, acknowledgements and timeout-based retransmission layered on top —
the reliability UDP doesn't give you, implemented by hand.

Computer Networks coursework (GIU, Informatics & Computer Science).

---

## The problem

UDP is fire-and-forget: no connection, no ordering, no delivery guarantee. This project
builds a small reliable protocol on top of it.

## Packet format

Every datagram is a 2-byte big-endian sequence number followed by a UTF-8 payload:

```
 0        1        2
 +--------+--------+----------------------------+
 | seq hi | seq lo | payload (UTF-8)            |
 +--------+--------+----------------------------+
```

## Handshake

The client opens with an identifying string and the server checks it against the value it
expects. A mismatch is rejected and the connection closes:

```
client → server    HELLO-GIU-<leader id>-<digit sum>
server → client    OK-GIU-<leader id>-<digit sum>     (or REJECTED)
```

## Reliability

Messages go out with an incrementing sequence number and the sender blocks on a
`BlockingQueue` waiting for `ACK:<seq>`. If no acknowledgement arrives within **3
seconds** the packet is retransmitted once; a second timeout is treated as a lost
connection and the socket closes.

Acknowledgements themselves are sent with sequence 0 and are never acknowledged, so
there's no ACK-of-an-ACK loop.

## Concurrency

Each side runs a daemon receiver thread on the socket while the main thread reads
console input, so sending and receiving are independent — you can type while a message
is in flight. The receiver demultiplexes three cases: an `ACK:` goes onto the ack queue,
`EXIT` tears down the connection, and anything else is printed and acknowledged.

## Files

| File | Role |
|---|---|
| `GIUServer.java` | Binds the port, waits for the handshake, then full-duplex chat |
| `GIUClient.java` | Connects on `CONNECT`, performs the handshake, then full-duplex chat |
| `GIULogger.java` | Stand-in logger — see the note below |

### A note on GIULogger

The real `GIULogger` was supplied by the course as a compiled, obfuscated `.class` file
(every field and method renamed) that writes a verifiable session log; its source was
never released, so it isn't in this repository. The `GIULogger.java` here is a stub with
the same `log(String, byte[], long)` signature that prints a readable packet trace to the
console, so the project compiles and runs standalone. Put the original class on the
classpath to use it instead.

## Running it

```bash
javac -d bin src/*.java
```

Start the server first — it listens on the port set by `PORT`:

```bash
java -cp bin GIUServer
```

Then the client, and type `CONNECT`:

```bash
java -cp bin GIUClient
```

After the handshake, type on either side to send. `EXIT` closes the connection cleanly
from either end.

`SERVER_IP` in `GIUClient.java` points at the machine the server runs on; it's set to the
lab address the project was demonstrated on, so change it to your server's address (or
`127.0.0.1` to run both on one machine).
