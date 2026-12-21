# Cinema Booking System

مشروع مادة Data Structures & Algorithms: نظام حجز كراسي سينما.

- `src/core` = منطق المشروع كله، من غير أي كود واجهة.
- `src/gui`  = الواجهة الرسومية ومحاكاة الهياكل.

## الهياكل الأربعة

| الهيكل | الملف | بيحفظ إيه |
|---|---|---|
| 2D Array | `ArraySeatMap` | حالة كل كرسي: 0 فاضي / 1 محجوز |
| Linked List | `BookingList` + `BookingNode` | سجل الحجوزات بالترتيب |
| Queue | `SeatQueue` | الناس اللي مستنية دورها |
| Stack | `CancelledStack` + `CancelledBooking` | آخر الحجوزات اللي اتلغت |

`CinemaHall` هو اللي بينادي على الأربعة، وبيرجّع `OperationResult` فيها الخطوات اللي حصلت.

## الملفات

- `src/core`: `ArraySeatMap`, `BookingList`, `BookingNode`, `SeatQueue`, `CancelledStack`,
  `CancelledBooking`, `CinemaHall`, `OperationResult`, `CinemaBookingSystem`, `Demo`, `AllCasesTest`
- `src/gui`: `CinemaBookingGUI`, `CinemaHallPanel`, `StructureSimulator`, `ArraySimulatorView`,
  `ListSimulatorView`, `QueueSimulatorView`, `StackSimulatorView`, `Diagram3D`, `UiTheme`,
  `ShadowCard`, `GradientButton`, `DarkScrollBarUI`, `ComparisonDialog`

## التشغيل

```bash
javac -encoding UTF-8 -d out src/core/*.java src/gui/*.java

java -cp out core.CinemaBookingSystem       # نسخة الكونسول
java -cp out core.Demo                      # عرض تجريبي على الكونسول
java -cp out core.AllCasesTest              # 175 حالة اختبار
java -cp out gui.CinemaBookingGUI           # الواجهة
java -cp out gui.CinemaBookingGUI --demo    # الواجهة بقاعة متملية
```

لازم `-encoding UTF-8` مع `javac`، عشان الكومنتات العربي تتحوّل صح.

## الواجهة

- الكرسي الدهبي فاضي، والكرسي الغامق اللي عليه × محجوز.
  اضغط على الفاضي يحجز بالاسم المكتوب، واضغط على المحجوز يسأل الأول قبل ما يلغي.
- الماوس على أي كرسي بيرسم عليه إطار دهبي.
- على اليمين: العميل، طابور الانتظار، سجل الحجوزات، والأزرار والعدادات.
- أقصى اليمين: محاكاة الهياكل الأربعة (المصفوفة، القائمة المرتبطة، الطابور، المكدس)،
  وبتتحدّث بعد كل عملية.
- تحت: خطوات آخر عملية جوه الهياكل.
- زرار **Compare** فوق بيقارن الهياكل الأربعة في insert / delete / search.
- النافذة بتتظبط مع أي مقاس، من 1024×700 لحد الشاشة الكاملة.
