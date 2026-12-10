# Screenshot checklist – gRPC and WebSockets

Postman cannot export gRPC or WebSocket collections, so the assignment asks for screenshots in a PDF.
Deadline: hand-in on **3 January 2027, 23:59**.

**Every screenshot must show:** the request message, the response, and the status/result (e.g. `0 OK`, `NOT_FOUND`).
Make the Postman window wide enough that nothing is cut off.

**Restart the API before you start.** The steps change the data (delivery 1 ends as `DELIVERED`), and later steps depend on that order.

---

## gRPC – 9 screenshots

### Setup

1. `cd grpc && mvn spring-boot:run`
2. Postman → **New → gRPC**. URL: `localhost:9090`. TLS (lock icon) **off**.
3. Service definition → **Using server reflection**.
4. 📸 Optional: one screenshot of the method dropdown showing both RPCs.

### Unary RPC: `TrackingService / GetDeliveryStatus`

| ☐ | # | Message | Must show |
|---|---|---|---|
| ☐ | 1 ✅ positive | `{ "delivery_id": 1 }` | `0 OK`, Anna Jensen, `IN_TRANSIT`, `last_lat` 55.6761 |
| ☐ | 2 ✅ positive | `{ "delivery_id": 2 }` | `0 OK`, `PENDING`, **no** `last_lat`/`last_lng` |
| ☐ | 3 ❌ negative | `{ "delivery_id": 999 }` | `5 NOT_FOUND`, "Delivery 999 not found" |

### Bidirectional stream: `TrackingService / TrackDelivery`

Click **Invoke** once, then send steps 4–6 one at a time **on the same stream**.
Take one screenshot per message, or one after step 6 that shows all three answers.

| ☐ | # | Message | Must show |
|---|---|---|---|
| ☐ | 4 ✅ positive | `{ "delivery_id": 1, "lat": 55.6761, "lng": 12.5683 }` | `IN_TRANSIT`, `distance_km` 1.92 |
| ☐ | 5 ✅ positive | `{ "delivery_id": 1, "lat": 55.6850, "lng": 12.5550 }` | `ARRIVING`, 0.64 |
| ☐ | 6 ✅ positive | `{ "delivery_id": 1, "lat": 55.6900, "lng": 12.5500 }` | `DELIVERED`, 0 → then **End Streaming** → `0 OK` |

Each step below needs a **new call** (click **Invoke** again), because an error closes the stream.

| ☐ | # | Message | Must show |
|---|---|---|---|
| ☐ | 7 ❌ negative | `{ "delivery_id": 1, "lat": 123, "lng": 12.5 }` | `3 INVALID_ARGUMENT` (bad coordinates) |
| ☐ | 8 ❌ negative | `{ "delivery_id": 999, "lat": 55, "lng": 12 }` | `5 NOT_FOUND` |
| ☐ | 9 ❌ negative | `{ "delivery_id": 3, "lat": 55.3959, "lng": 10.3883 }` | `3 INVALID_ARGUMENT`, "Delivery 3 is already delivered" |

---

## WebSockets – 10 screenshots

### Setup

1. `cd websockets && mvn spring-boot:run`
2. Postman → **New → WebSocket**. URL: `ws://localhost:8085/ws/tracking` → **Connect**.
3. 📸 Screenshot showing "Connected".

Send everything on **one connection**. Steps 3–5 are the stream: keep the connection open between them.

| ☐ | # | Send | Must show |
|---|---|---|---|
| ☐ | 1 ✅ positive | `{"action":"getDeliveryStatus","deliveryId":1}` | `"type":"deliveryStatus"`, `"status":"IN_TRANSIT"` |
| ☐ | 2 ❌ negative | `{"action":"getDeliveryStatus","deliveryId":999}` | `"type":"error"`, `"code":"NOT_FOUND"` |
| ☐ | 3 ✅ positive | `{"action":"trackDelivery","deliveryId":1,"lat":55.6761,"lng":12.5683}` | `IN_TRANSIT`, `"distanceKm":1.92` |
| ☐ | 4 ✅ positive | `{"action":"trackDelivery","deliveryId":1,"lat":55.6950,"lng":12.5500}` | `ARRIVING`, 0.56 |
| ☐ | 5 ✅ positive | `{"action":"trackDelivery","deliveryId":1,"lat":55.6900,"lng":12.5500}` | `DELIVERED`, 0.0 |
| ☐ | 6 ❌ negative | `{"action":"trackDelivery","deliveryId":1,"lat":55.69,"lng":12.55}` | `INVALID_ARGUMENT` (already delivered) |
| ☐ | 7 ❌ negative | `{"action":"trackDelivery","deliveryId":2,"lat":200,"lng":12.55}` | `INVALID_ARGUMENT` (bad coordinates) |
| ☐ | 8 ❌ negative | `hello <script>` | `INVALID_ARGUMENT`, "The message is not valid JSON" |
| ☐ | 9 ❌ negative | `{"action":"deleteEverything"}` | `INVALID_ARGUMENT` |
| ☐ | 10 ❌ security | **Disconnect**, add header `Origin: http://evil.example`, **Connect** | Connection refused, `403` (CSRF protection) |

Tip: for steps 1–5, a screenshot of the message log works well. It shows that all answers came back on the same open connection, which is the point of streaming.

If Postman does not let you override the `Origin` header in step 10, write in the PDF that this case is covered by the JUnit test `handshakeFromForeignOrigin_isRejected`.

---

## Making the PDFs

- [ ] One PDF per API:
  - `grpc/grpc-postman-screenshots.pdf`
  - `websockets/websockets-postman-screenshots.pdf`
- [ ] Caption every screenshot with its step number and positive/negative, e.g. "Step 7 – negative: invalid coordinates → INVALID_ARGUMENT".
- [ ] On a Mac: number the screenshot file names so they stay in order, select them all in Finder → right-click → **Quick Actions → Create PDF**.
- [ ] Optional last page: a screenshot of `mvn test` passing (gRPC: 6 tests, WebSockets: 8 tests).
- [ ] Delete this checklist file before zipping the hand-in.
