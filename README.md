# StudentApp — учёт студентов

Десктопное приложение на Java Swing для учёта студентов. Студенты хранятся в MySQL; в приложении можно добавлять, редактировать и удалять записи, искать, фильтровать по группе, сортировать, смотреть статистику и выгружать список в CSV.

Проект продолжает прошлую работу по Java Swing (Dashboard, DAO, Controller, ComponentsPanel, AppStyle).

![Студенты](docs/students.png)

## Возможности

- CRUD студентов (ФИО, группа, курс, email) с сохранением в MySQL
- Поиск по ФИО и email, фильтр по группе, сортировка (по ID, ФИО, группе, курсу)
- Страница «Статистика»: количество студентов по группам и курсам
- Загрузка данных из БД в фоновом потоке
- Экспорт списка в CSV в фоновом потоке с прогресс-баром
- Страница «Компоненты» с элементами Swing
- Единый стиль интерфейса через класс AppStyle

## Структура проекта

```
src/
  app/       Main — запуск и сборка зависимостей
  db/        DBConnection (Singleton), StudentRepository (интерфейс), DAO (MySQL)
  model/     Student
  service/   StudentService (коллекции + Observer), StudentObserver, Controller (CRUD)
  strategy/  SortStrategy и реализации SortById, SortByName, SortByGroup, SortByCourse
  task/      LoadTask, ExportTask — задачи для отдельных потоков (Runnable)
  ui/        Dashboard, StatsPanel, ComponentsPanel, AppStyle
```

## Где выполнены требования

| Требование | Где в коде |
|---|---|
| **List** | `StudentService.students` — список всех студентов; результаты поиска |
| **Map** | `StudentService.byId` (HashMap — поиск по id), `getCountByGroup()` / `getCountByCourse()` (TreeMap — статистика), `Dashboard.sortStrategies` |
| **Set** | `StudentService.groups` (HashSet — уникальные группы для фильтра) |
| **Перебор** | for-each в поиске и статистике, `Iterator` в `StudentService.remove()` |
| **Многопоточность** | `LoadTask` и `ExportTask` реализуют `Runnable`, запускаются через `new Thread(...)` в `Controller`; GUI обновляется через `SwingUtilities.invokeLater` |
| **Singleton** | `DBConnection.getInstance()` — одни настройки подключения на всё приложение |
| **Observer** | `StudentService` оповещает `Dashboard` и `StatsPanel` через `StudentObserver` — таблица и статистика обновляются сами |
| **Strategy** | `SortStrategy` — способ сортировки выбирается в выпадающем списке |
| **SRP** | у каждого класса одна задача: DAO — SQL, StudentService — данные в памяти, Controller — сценарии CRUD, Dashboard — только интерфейс |
| **OCP** | новая сортировка = новый класс `SortStrategy`, Dashboard и StudentService не меняются |
| **DIP** | `Controller` зависит от интерфейса `StudentRepository`, а не от MySQL; зависимости создаются в `Main` |
| **БД и CRUD** | `DAO`: `findAll`, `insert`, `update`, `delete` через `PreparedStatement` |
| **GUI** | `Dashboard` (боковое меню, таблица, форма, поиск), `StatsPanel`, `ComponentsPanel` |

## Запуск

1. Установи и запусти MySQL (MySQL Server или XAMPP).
2. Скачай драйвер [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (Platform Independent, ZIP) и распакуй `.jar`.
3. Открой проект в IntelliJ IDEA. Если нужно: правый клик по `src` → Mark Directory as → Sources Root.
4. File → Project Structure → Libraries → `+` → Java → выбери `mysql-connector-j-X.X.X.jar`.
5. Скопируй `db.properties.example` в `db.properties` (в корне проекта) и впиши свой логин и пароль.
6. Запусти `src/app/Main.java`. База `students_db` и таблица `students` создадутся автоматически.

Файл `db.properties` с паролем добавлен в `.gitignore` и в репозиторий не попадает.

## Скриншоты

![Статистика](docs/stats.png)
![Компоненты](docs/components.png)

## Команда

- Калимуллиев Султан Курмангалиевич, группа 24.250
- _второй участник_
