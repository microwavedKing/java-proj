# Семестровый проект. Вариант 8 — «Игры»

Проект на Java: читает CSV-файл с продажами видеоигр, сохраняет данные в SQLite в 3-й нормальной форме, выполняет три SQL-запроса и строит столбчатую диаграмму.

## Задание (вариант 8)

1. Построить график по средним показателям глобальных продаж, объединив их по платформам.
2. Вывести игру с самым высоким показателем продаж в Европе за 2000 год.
3. Вывести в консоль название игры, созданную в промежутке с 2000 по 2006 год, с самым высоким показателем продаж в Японии из жанра спортивных игр.

## Исходные данные

Файл: `data/vgsales.csv` (исходный файл — `Игры.csv`, датасет Video Game Sales с Kaggle).
В файле 16 598 игр и 11 столбцов: `Rank, Name, Platform, Year, Genre, Publisher, NA_Sales, EU_Sales, JP_Sales, Other_Sales, Global_Sales`.

Особенности данных, которые учтены в коде:

- в столбце `Year` есть 271 значение `N/A` — при чтении превращаются в `NULL` в БД;
- в столбце `Publisher` есть 58 значений `N/A` — тоже сохраняются как `NULL`;
- в названиях игр встречаются запятые внутри кавычек (например, `"Hey You, Pikachu!"`), поэтому CSV разбирается вручную с учётом кавычек.

## Используемые библиотеки

- `org.xerial:sqlite-jdbc:3.36.0.3` — драйвер SQLite для JDBC.
- `org.jfree:jfreechart:1.5.4` — построение диаграммы в PNG.

Больше внешних библиотек нет. Сборка — Maven.

## Структура проекта

```
java-proj/
├── pom.xml
├── data/
│   └── vgsales.csv                         # исходные данные
├── src/main/java/com/example/
│   ├── Game.java                           # класс одной игры
│   ├── CsvReader.java                      # чтение и разбор CSV
│   ├── Database.java                       # подключение к SQLite, схема БД, вставка данных
│   ├── Queries.java                        # SQL-запросы и вывод результатов
│   ├── Charts.java                         # построение диаграммы
│   └── Main.java                           # точка входа, связывает все этапы
├── src/test/java/com/example/            # JUnit-тесты всех классов
├── games.db                                # созданная база SQLite
├── charts/
│   └── average_global_sales_by_platform.png
├── screenshots/
│   └── console_output.png
└── README.md
```

## Как запустить

Нужны JDK 17+ и Maven 3.9+.

Из корня проекта:

```bash
mvn compile exec:java
```

Или в IntelliJ IDEA: открыть `pom.xml` как Maven-проект и запустить `com.example.Main`.

При запуске программа:

1. читает `data/vgsales.csv` и создаёт список объектов `Game`;
2. создаёт/пересоздаёт файл `games.db` и таблицы в 3НФ;
3. сохраняет все игры и справочники в БД;
4. выводит в консоль результаты трёх запросов;
5. сохраняет диаграмму в `charts/average_global_sales_by_platform.png`.

Запустить тесты (JUnit 5, лежат в `src/test/java/com/example/`):

```bash
mvn test
```

Пути можно передать аргументами (по умолчанию используются пути из корня проекта):

```bash
mvn compile exec:java -Dexec.args="data/vgsales.csv games.db charts/average_global_sales_by_platform.png"
```

## Последовательность работы по проекту

1. **Класс `Game`** хранит все поля одной строки CSV: `rank`, `name`, `platform`, `year`, `genre`, `publisher`, продажи по регионам (`naSales`, `euSales`, `jpSales`, `otherSales`, `globalSales`).
2. **`CsvReader`** открывает файл в UTF-8, пропускает заголовок и построчно разбирает CSV. Учитываются кавычки и запятые внутри названий, `N/A` в годе и издателе заменяются на `null`. На выходе — `List<Game>`.
3. **`Database.connect()`** создаёт подключение `jdbc:sqlite:games.db`.
4. **`Database.createSchema()`** создаёт 4 таблицы в 3-й нормальной форме:
   - `platforms(id, name)`;
   - `genres(id, name)`;
   - `publishers(id, name)`;
   - `games(id, rank, name, platform_id, year, genre_id, publisher_id, na_sales, eu_sales, jp_sales, other_sales, global_sales)`, где `platform_id`, `genre_id`, `publisher_id` — внешние ключи на справочники.

   Названия платформ, жанров и издателей не дублируются в таблице `games`, а вынесены в отдельные таблицы — это и есть приведение к 3НФ.

5. **`Database.saveGames()`** в одной транзакции сохраняет справочники и все 16 598 игр. Для справочников используется `INSERT OR IGNORE`, а соответствие «название → id» кэшируется в `HashMap`, чтобы не делать лишние запросы.
6. **`Queries`** выполняет три SQL-запроса к БД и печатает результаты в консоль.
7. **`Charts`** по результату первого запроса строит столбчатую диаграмму JFreeChart и сохраняет PNG.
8. **`Main`** последовательно вызывает все этапы.

## SQL-запросы

### Запрос 1. Средние глобальные продажи по платформам

```sql
SELECT p.name AS platform, AVG(g.global_sales) AS avg_sales
FROM games g
JOIN platforms p ON p.id = g.platform_id
GROUP BY p.id, p.name
ORDER BY avg_sales DESC;
```

`GROUP BY` объединяет игры по платформам, `AVG` считает среднее значение глобальных продаж, `ORDER BY ... DESC` сортирует платформы по убыванию среднего. Лидеры: GB — 2.61, NES — 2.56, GEN — 1.05 млн копий.

### Запрос 2. Игра с самыми высокими продажами в Европе за 2000 год

```sql
SELECT g.name, p.name AS platform, g.eu_sales
FROM games g
JOIN platforms p ON p.id = g.platform_id
WHERE g.year = 2000
ORDER BY g.eu_sales DESC
LIMIT 1;
```

Ответ: **Driver 2 (PS)** — 2.10 млн копий в Европе.

### Запрос 3. Спортивная игра 2000–2006 годов с самыми высокими продажами в Японии

```sql
SELECT g.name, p.name AS platform, g.year, g.jp_sales
FROM games g
JOIN genres ge ON ge.id = g.genre_id
JOIN platforms p ON p.id = g.platform_id
WHERE ge.name = 'Sports'
  AND g.year BETWEEN 2000 AND 2006
ORDER BY g.jp_sales DESC
LIMIT 1;
```

`BETWEEN 2000 AND 2006` включает оба года. Ответ: **Wii Sports (Wii, 2006)** — 3.77 млн копий в Японии.

## Полученные данные (скриншот консоли)

![Вывод программы в консоль](screenshots/console_output.png)

## Диаграмма

![Средние глобальные продажи по платформам](charts/average_global_sales_by_platform.png)

## Ссылка на репозиторий

<https://github.com/microwavedKing/java-proj>
