# StudentApp — учёт студентов и оплат

Десктопное приложение на Java Swing + MySQL, построенное по **чистой архитектуре**.
В приложении можно вести список студентов (CRUD, поиск, фильтр, сортировка, статистика, экспорт в CSV)
и принимать оплаты (обучение, общежитие, абонемент в спортзал) картой, через Kaspi или наличными.

Проект объединяет прошлые работы:
- **первый проект — «Вариант 6. Strategy + OCP + DIP»** (оплата абонемента картой / Kaspi / наличными):
  его классы `PaymentStrategy`, `CardPayment`, `KaspiPayment`, `CashPayment`, `Order` перенесены
  в `domain/payment` и работают в приложении на странице «Оплаты»;
- прошлую работу по Java Swing: `Dashboard`, `DAO` (теперь `StudentRepositoryImpl`), `Controller`
  (теперь `StudentController`), `ComponentsPanel`, `AppStyle`.

![Студенты](docs/students.png)

## Слои чистой архитектуры

```
        ┌──────────────────────────────────────────────┐
        │ Infrastructure  (MySQL, JDBC, CSV-файлы)     │
        │  ┌────────────────────────────────────────┐  │
        │  │ Interface Adapters (контроллеры, GUI,  │  │
        │  │ преобразование Entity <-> DTO)         │  │
        │  │  ┌──────────────────────────────────┐  │  │
        │  │  │ Application (use cases, сервисы, │  │  │
        │  │  │ DTO, потоки)                     │  │  │
        │  │  │  ┌────────────────────────────┐  │  │  │
        │  │  │  │ Domain (сущности, правила, │  │  │  │
        │  │  │  │ интерфейсы репозиториев)   │  │  │  │
        │  │  │  └────────────────────────────┘  │  │  │
        │  │  └──────────────────────────────────┘  │  │
        │  └────────────────────────────────────────┘  │
        └──────────────────────────────────────────────┘
                 зависимости направлены ВНУТРЬ
```

| Слой | Пакет | Что внутри | От кого зависит |
|---|---|---|---|
| **Domain** | `domain` | сущности `Student`, `Payment`; бизнес-правила (`Student.validate()`, `canBePromoted()`, `Order.checkout()`); стратегии оплаты из первого проекта; интерфейсы `StudentRepository`, `PaymentRepository`; `DomainException` | ни от кого |
| **Application** | `application` | use cases (`StudentUseCase`, `PaymentUseCase`, `ExportUseCase`) и их реализации `StudentService`, `PaymentService`; DTO; Observer; сортировки (Strategy); потоки (`TaskRunner`, `LoadTask`, `ParallelPaymentDemo`) | только от Domain |
| **Interface Adapters** | `presentation` | `StudentController`, `PaymentController`; GUI (`Dashboard` = MainFrame, `PaymentsPanel`, `StatsPanel`, `ComponentsPanel`, `AppStyle`); `StudentMapper` (Entity ↔ DTO) | от Application (и Domain) |
| **Infrastructure** | `infrastructure` | `DatabaseConfig` (Singleton, создание таблиц), `TransactionManager` (ACID), `StudentRepositoryImpl`, `PaymentRepositoryImpl` (JDBC), `CsvExportService` + `ExportTask` | реализует интерфейсы Domain/Application |

Сборка всех зависимостей — в одном месте, в `Main` (composition root).
Проверка: в `domain` нет ни одного `import` из других слоёв, `java.sql` или `javax.swing`;
в `application` нет `import` из `infrastructure`/`presentation`, `java.sql` или `javax.swing`.

### Пример потока данных — «оплатить обучение»

```
PaymentsPanel (GUI)  — пользователь нажимает «Оплатить»
   ↓
PaymentController    — по выбранному способу создаёт стратегию (CardPayment / KaspiPayment / CashPayment),
                       запускает сценарий в фоновом потоке (TaskRunner)
   ↓
PaymentService       — Order.checkout() + PaymentStrategy.pay()  (код первого проекта)
   ↓
PaymentRepository    — интерфейс из Domain
   ↓
PaymentRepositoryImpl — одна транзакция: SELECT ... FOR UPDATE → INSERT payments → UPDATE students → COMMIT
   ↓
Observer             — StudentService оповещает Dashboard, PaymentsPanel, StatsPanel → экраны обновляются
```

## Структура проекта

```
src/main/java/com/studentapp/
  Main.java                              точка входа, сборка зависимостей (DIP)
  domain/
    entity/        Student, Payment
    exception/     DomainException
    payment/       PaymentStrategy, CardPayment, KaspiPayment, CashPayment, Order   ← первый проект
    repository/    StudentRepository, PaymentRepository                             (интерфейсы)
  application/
    usecase/       StudentUseCase, StudentService, PaymentUseCase, PaymentService, ExportUseCase
    dto/           StudentDto, PaymentDto
    observer/      StudentObserver
    sort/          SortStrategy, SortById, SortByName, SortByGroup, SortByCourse
    task/          TaskRunner, LoadTask, ParallelPaymentTask, ParallelPaymentDemo
  infrastructure/
    datasource/    DatabaseConfig, TransactionManager
    repository/    StudentRepositoryImpl, PaymentRepositoryImpl
    export/        CsvExportService, ExportTask
  presentation/
    controller/    StudentController, PaymentController
    mapper/        StudentMapper
    ui/            Dashboard, PaymentsPanel, StatsPanel, ComponentsPanel, AppStyle
src/main/resources/
  db.properties.example                  шаблон настроек БД
```

## SOLID

| Принцип | Где в коде |
|---|---|
| **S** — Single Responsibility | У каждого класса одна задача: `StudentRepositoryImpl` — только SQL, `TransactionManager` — только транзакции, `StudentService` — бизнес-логика студентов, `PaymentService` — сценарий оплаты, `StudentController` — связь GUI и use case, `Dashboard` — только интерфейс, `StudentMapper` — только преобразование Entity ↔ DTO, `AppStyle` — только оформление |
| **O** — Open/Closed | Новый способ оплаты = новый класс `PaymentStrategy` + одна строка `register(...)` в `PaymentController`; `Order` и `PaymentService` не меняются. Новая сортировка = новый класс `SortStrategy` |
| **L** — Liskov Substitution | Любая `PaymentStrategy` (`CardPayment`, `KaspiPayment`, `CashPayment`) подставляется в `Order` и соблюдает контракт: `pay()` возвращает `true/false`, `getMessage()` объясняет результат. Так же взаимозаменяемы все `SortStrategy` и реализации репозиториев |
| **I** — Interface Segregation | Маленькие интерфейсы вместо одного большого: `StudentRepository` и `PaymentRepository` раздельно; `StudentUseCase`, `PaymentUseCase`, `ExportUseCase` раздельно; `StudentObserver` с одним обязательным методом |
| **D** — Dependency Inversion | `Order` зависит от интерфейса `PaymentStrategy`; `StudentService`/`PaymentService` — от интерфейсов `StudentRepository`/`PaymentRepository`; контроллеры — от интерфейсов use case. Конкретные классы создаются только в `Main` |

## ACID — транзакции в MySQL

Все таблицы на движке **InnoDB** (поддерживает транзакции). Транзакции выполняются через
`TransactionManager.inTransaction(...)`: `setAutoCommit(false)` → работа → `commit()`, при любой ошибке — `rollback()`.

| Свойство | Как реализовано | Где |
|---|---|---|
| **A — Atomicity** (всё или ничего) | Оплата = `INSERT` в `payments` + `UPDATE students.paid_total` в одной транзакции. Перевод группы на курс выше: студенты переводятся по одному, и если кто-то уже на 4 курсе — `ROLLBACK`, уже переведённые возвращаются обратно. Удаление студента вместе с его платежами — одной транзакцией | `PaymentRepositoryImpl.saveWithBalance`, `StudentRepositoryImpl.promoteGroup`, `StudentRepositoryImpl.delete` |
| **C — Consistency** (данные всегда корректны) | Ограничения БД: `NOT NULL`, `CHECK (amount > 0)`, `FOREIGN KEY (student_id) REFERENCES students(id)`; бизнес-правила проверяются до записи (`Student.validate()`, `Order.checkout()`, `canBePromoted()`). Если оплата не прошла (не хватило наличных, неверная карта) — в БД ничего не пишется | `DatabaseConfig.init`, `domain/*` |
| **I — Isolation** (параллельные транзакции не мешают друг другу) | Уровень `REPEATABLE READ` + блокировка строки `SELECT ... FOR UPDATE`: одновременные оплаты одного студента выполняются по очереди, и сумма не теряется | `TransactionManager`, `PaymentRepositoryImpl`, кнопка «Демо: 5 параллельных оплат» |
| **D — Durability** (данные сохраняются навсегда) | После `commit()` InnoDB записывает изменения на диск (redo log) — они остаются после закрытия приложения и перезапуска MySQL | `TransactionManager.inTransaction` |

**Как показать на защите:**
1. «Оплаты» → способ «Наличные», «Дали наличными» меньше суммы → «Оплатить»: оплата не прошла, в истории ничего не появилось.
2. «Студенты» → фильтр «Группа» = `22.405` → «Перевести группу на курс выше»: в группе есть студент 4 курса, транзакция откатывается, курсы остальных не меняются.
3. «Оплаты» → «Демо: 5 параллельных оплат» — 5 потоков одновременно платят по 1000 тг, итоговая сумма сходится.

![Оплаты](docs/payments.png)

## Многопоточность

| Что | Где |
|---|---|
| Пул потоков `ExecutorService` (4 потока `worker-N`, daemon) | `TaskRunner` |
| `Runnable`-задачи в фоне: загрузка из БД, экспорт в CSV с прогресс-баром | `LoadTask`, `ExportTask` |
| `Callable` + `Future` — задачи с результатом, ожидание всех потоков | `TaskRunner.run`, `ParallelPaymentDemo` |
| `CountDownLatch` — одновременный старт 5 потоков оплаты | `ParallelPaymentDemo`, `ParallelPaymentTask` |
| `AtomicInteger` — потокобезопасные счётчики имён потоков | `TaskRunner`, `ParallelPaymentDemo` |
| `synchronized` — общий доступ к коллекциям из фоновых потоков и потока GUI | `StudentService`, `PaymentService` |
| `CopyOnWriteArrayList` — потокобезопасный список наблюдателей | `StudentService.observers` |
| Обновление Swing только в потоке GUI (`SwingUtilities.invokeLater`, передаётся как `Executor`) | `Main`, `TaskRunner`, `ExportTask` |
| Все кнопки (добавить, изменить, удалить, оплатить, перевести группу) выполняют работу с БД в фоне — окно не зависает | `StudentController`, `PaymentController` |

![Потоки + ACID](docs/parallel.png)

## Остальные требования

| Требование | Где в коде |
|---|---|
| **List** | `StudentService.students`, история оплат `PaymentService.history`, результаты поиска |
| **Map** | `StudentService.byId` (HashMap — поиск по id), `getCountByGroup()` / `getCountByCourse()` (TreeMap), `PaymentController.factories` (способ оплаты → стратегия) |
| **Set** | `StudentService.groups` (HashSet — уникальные группы для фильтра) |
| **Перебор** | for-each в поиске и статистике, `Iterator` в `StudentService.delete()` |
| **Singleton** | `DatabaseConfig.getInstance()` |
| **Observer** | `StudentService` оповещает `Dashboard`, `PaymentsPanel`, `StatsPanel` через `StudentObserver` |
| **Strategy** | `PaymentStrategy` (способ оплаты, первый проект) и `SortStrategy` (способ сортировки) |
| **БД и CRUD** | `StudentRepositoryImpl`: `findAll`, `insert`, `update`, `delete` через `PreparedStatement` |
| **GUI** | `Dashboard` (боковое меню, таблица, форма, поиск), `PaymentsPanel`, `StatsPanel`, `ComponentsPanel` |

## Запуск

1. Установи и запусти MySQL 8 (MySQL Server или XAMPP).
2. Скачай драйвер [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (или с Maven Central:
   `mysql-connector-j-9.1.0.jar`) и положи в папку `lib/`.
3. Открой проект в IntelliJ IDEA. Источники — `src/main/java` (Mark Directory as → Sources Root),
   `src/main/resources` — Resources Root.
4. File → Project Structure → Libraries → `+` → Java → выбери `lib/mysql-connector-j-9.1.0.jar`.
5. Скопируй `src/main/resources/db.properties.example` в `src/main/resources/db.properties` и впиши логин и пароль.
6. Запусти `com.studentapp.Main`. База `students_db` и таблицы `students`, `payments` создадутся автоматически.

Файл `db.properties` с паролем добавлен в `.gitignore` и в репозиторий не попадает.

## Скриншоты

![Статистика](docs/stats.png)
![Компоненты](docs/components.png)

## Команда

- Калимуллиев Султан Курмангалиевич, группа 24.250
- _второй участник_
