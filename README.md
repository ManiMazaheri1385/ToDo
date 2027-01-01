# ToDo

پروژه **میان ترم عملی اصول طراحی نرم‌افزار** — برنامه خط فرمان مدیریت کارهای شخصی به زبان Java (ذخیره‌سازی درون‌حافظه‌ای) با معماری لایه‌ای (**Layered Architecture**) و پنج اصل **SOLID**.

> **نام و نام خانوادگی:** مانی مظاهری  
> **شماره دانشجویی:** 40313434

---

## قابلیت‌ها

- **حساب کاربری (User Stories 1–3):** ثبت‌نام با نام کاربری یکتا (حذف فاصله با `strip()`) و رمز عبور حداقل ۸ نویسه (هش `SHA-256 + salt`)، ورود معتبر، خروج و مسدودسازی عملیات ۴ تا ۱۲ پس از خروج.
- **محدودیت مشترک (User Stories 4–12):** هر کاربر فقط به فهرست‌ها و کارهای خودش دسترسی دارد؛ شناسهٔ ناموجود یا متعلق به کاربر دیگر پیام `"Item not found"` می‌دهد و در صورت رد هر عملیات داده‌ای تغییر نمی‌کند.
- **مدیریت فهرست‌ها (User Stories 4–6):** ایجاد فهرست (۱ تا ۴۰ نویسه، یکتا به ازای هر کاربر)، مشاهدهٔ فهرست‌ها همراه تعداد کارهای انجام‌نشده (فهرست خالی با `0`) و حذف فقط فهرست کاملاً خالی.
- **مدیریت کارها (User Stories 7–12):** افزودن کار (عنوان ۱ تا ۸۰ نویسه، تکراری مجاز، اولویت `Low` / `Medium` / `High` یا `1`/`2`/`3`، مهلت میلادی اختیاری از امروز به بعد)، مشاهدهٔ کارهای فهرست (برچسب `"No due date"` برای کار بدون مهلت)، ویرایش اتمیک کار `Pending` (با امکان حذف مهلت)، تغییر وضعیت بین `Pending` و `Completed` (`todo`/`done`) با رد وضعیت فعلی، حذف کار در هر دو وضعیت با تأیید صریح (`y`/`yes`) و مشاهدهٔ کارهای عقب‌افتاده به ترتیب قدیمی‌ترین مهلت و سپس شناسهٔ صعودی.

---

## ساختار پروژه

```text
ToDo/
├── pom.xml
├── .gitignore
├── README.md
├── docs/
│   ├── domain-stories-todo.html              # ۲۷ نمودار Domain Story (۱۲ اصلی + ۱۵ تکمیلی)
│   ├── domain-stories-todo.pdf               # نسخه PDF داستان‌های دامنه (۳۰ صفحه)
│   ├── UML-Diagrams-Section4-Editable.html   # گزارش ۱۴ صفحه‌ای A4 افقی (مدل دامنه، SOLID و UML)
│   ├── UML-Diagrams-Section4.pdf             # نسخه PDF نمودارهای UML و معماری (A4 افقی)
│   └── Final-Report-Portrait-A4.pdf          # گزارش نهایی پروژه (A4 عمودی)
└── src/
    ├── main/java/ir/todo/
    │   ├── Main.java                         # نقطه ورود برنامه
    │   ├── bootstrap/
    │   │   └── ApplicationContext.java       # Composition Root (تزریق وابستگی‌ها)
    │   ├── model/                            # Entityها، Value Objectها، Enumها و Read Viewها
    │   │   ├── User.java, TaskList.java, Task.java
    │   │   ├── Username.java, PasswordHash.java, ListName.java, TaskTitle.java, DueDate.java
    │   │   ├── Priority.java, TaskStatus.java
    │   │   ├── TaskListSummary.java, OverdueTaskView.java
    │   │   └── exception/                    # استثناهای دامنه (شامل NotFoundException)
    │   ├── repository/                       # واسط‌های مخزن و DataAccessException
    │   │   ├── UserRepository.java, TaskListRepository.java, TaskRepository.java
    │   │   └── memory/                       # پیاده‌سازی‌های درون‌حافظه‌ای
    │   ├── security/                         # PasswordHasher و Sha256PasswordHasher
    │   ├── service/                          # AuthService، TaskListService، TaskService و SessionContext
    │   │   ├── port/                         # پورت‌های کوچک (ISP)
    │   │   └── strategy/                     # استراتژی مرتب‌سازی کارهای عقب‌افتاده (OCP)
    │   └── cli/                              # منوها، TaskViewRenderer و ConsoleReader/Writer/Io
    └── test/java/ir/todo/
        └── BehaviorVerificationTest.java
```

---

## نحوهٔ ساخت و اجرا

### پیش‌نیاز
- **JDK 17 یا بالاتر**
- Maven (اختیاری؛ پروژه وابستگی خارجی ندارد)

### با Maven
```bash
mvn clean package
java -jar target/todo-manager-1.0-SNAPSHOT.jar
```

### مستقیم با `javac` و `java` (PowerShell)
```powershell
mkdir out -Force
$files = Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $files
java -cp out ir.todo.Main
```

---

## شاخه‌ها و تگ‌های Git

- `main`: نسخهٔ نهایی (`v2`)
- `develop`: شاخهٔ ادغام مراحل
- شاخه‌های منشعب از `develop`:
  - `docs/domain-design`
  - `feat/initial-implementation`
  - `refactor/repositories-and-exceptions`
  - `refactor/solid-services-and-cli`
  - `docs/uml-diagrams`
  - `docs/final-report`
- ادغام تمام شاخه‌ها در `develop` و سپس انتقال نسخهٔ نهایی از `develop` به `main` از طریق **Pull Request**
- تگ‌های مرحله‌ای:
  - `phase-1-domain-design`: پایان طراحی دامنه
  - `phase-2-initial-impl`: نسخهٔ اولیه (`v1`) — برای مشاهدهٔ این نسخه می‌توانید از `git checkout phase-2-initial-impl` استفاده کنید
  - `phase-3-refactored`: پایان بازطراحی لایه‌ای و `SOLID` (`v2`)
  - `phase-4-uml-diagrams`: پایان نمودارهای `UML`
  - `v1.0.0`: نسخهٔ نهایی روی `main`
- قالب پیام کامیت‌ها: `<type>: <short summary>` (انگلیسی و امری، حداکثر ۷۲ نویسه)
