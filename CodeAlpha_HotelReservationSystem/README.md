# CodeAlpha_HotelReservationSystem

Console hotel booking system in Java (CodeAlpha Java Internship, Task 4).

## Features
- Room categories: Standard ($80), Deluxe ($130), Suite ($250) per night; 11 rooms
- Booking enforces room capacity and saves the guest count with reservation details.
- Search available rooms by dates and category; overlapping stays are blocked (check-out day is free for the next guest)
- Book a room, view booking details, list a guest's bookings, staff view of all bookings
- Cancel a booking: 100% refund with 2+ days notice, 50% otherwise, none for pay-at-hotel; no cancellation on or after check-in
- **Payment simulation**: card (Luhn check, expiry, CVV), mobile money (phone check) or pay at the hotel. Card numbers are never stored, only a payment reference
- All bookings persist in `bookings.txt`
- Older saved bookings without a guest count load as one guest; new bookings save the selected count.

## Run
Requires JDK 17 or newer.

```bash
mkdir out
javac -d out src/*.java
java -cp out HotelApp
```

## Run checks

```powershell
$files = Get-ChildItem src\*.java, tests\*.java | ForEach-Object FullName
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $files
java -ea -cp out HotelTest
```

Dates use `yyyy-MM-dd`. Test card: `4111 1111 1111 1111`, any future expiry (MM/YY), any 3-digit CVV.

## OOP design
| Class | Role |
|-------|------|
| `RoomCategory` | Enum: rate, capacity, description |
| `Room` | A physical room |
| `Booking` | Reservation with status, payment info, refund |
| `Hotel` | Search, availability, booking and cancellation logic |
| `PaymentProcessor` | Simulated payments and refunds |
| `PaymentMethod` | Enum of payment options |
| `BookingStore` | File persistence |
| `HotelApp` | Console menu |
