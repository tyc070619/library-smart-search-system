# 实验四：图书馆智能检索系统（Java）

一个基于控制台的图书管理小系统：支持 **图书录入、ISBN 精确查询、分类展示、借阅 / 归还、热门排行、模糊搜索、图书推荐、图书列表** 共 9 项功能，底层用 `HashMap`、`TreeMap`、`PriorityQueue` 三种数据结构分别解决「查得快」「排得序」「取最热」三个问题。

> 想直观地看架构：打开 [`docs/architecture.html`](docs/architecture.html)（交互式架构树，点 ▸ 箭头展开一排成员，点卡片看说明）；或直接看下面的架构图。

---

## 一、整体架构图

```mermaid
flowchart TB
    U["用户（控制台输入功能编号）"] --> M["Main —— 主程序入口<br/>打印菜单 · while 循环读输入 · 校验数字 · switch 分发"]
    M -->|"调用 1~9 号功能"| L["LibrarySystem —— 业务核心"]
    L -->|"books : HashMap，ISBN → Book，查询 O(1)"| B["Book —— 图书实体<br/>isbn · name · category · borrowed · borrowCount"]
    L -->|"categories : TreeMap，分类名 → 图书列表，自动排序"| B
    L -->|"PriorityQueue，按借阅次数建堆，排行 / 推荐"| B
```

## 二、类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class LibrarySystem {
        -Map books
        -Map categories
        +addBook(Book book) void
        +search(String isbn) void
        +showCategory() void
        +borrow(String isbn) void
        +back(String isbn) void
        +hotRank() void
        +fuzzySearch(String keyword) void
        +recommend() void
        +showAll() void
    }
    class Book {
        -String isbn
        -String name
        -String category
        -boolean borrowed
        -int borrowCount
        +Book(String isbn, String name, String category)
        +getIsbn() String
        +getName() String
        +getCategory() String
        +isBorrowed() boolean
        +setBorrowed(boolean borrowed) void
        +getBorrowCount() int
        +addBorrowCount() void
        +toString() String
    }
    Main --> LibrarySystem : 创建并调用
    LibrarySystem "1" o-- "*" Book : 管理
```

**一句话看懂分工：**

| 类 / 文件 | 角色 | 它负责什么 |
| --- | --- | --- |
| `Main.java` | 主程序入口（交互层） | 打印菜单、循环读取用户输入、校验是否为数字、`switch` 分发到对应功能，输入 `0` 退出 |
| `LibrarySystem.java` | 业务核心（管理类） | 持有全部图书数据，提供 9 个业务方法：录入、查询、分类展示、借阅、归还、热门排行、模糊搜索、推荐、列表 |
| `Book.java` | 实体类（数据模型） | 封装一本书的 5 个属性（ISBN、书名、分类、是否借出、借阅次数）以及对应的 getter / setter / `toString()` |

---

## 三、逐个类细看（点开箭头展开）

<details>
<summary><b>① Main.java —— 主程序入口</b></summary>

- **实例**：`main` 方法里先 `new LibrarySystem()` 得到一个系统对象 `system`，再 `new Scanner(System.in)` 读取键盘输入。
- **流程**：
  1. 打印欢迎语和 `0~9` 功能菜单；
  2. `while (true)` 循环：提示「请输入功能编号：」并读取一行；
  3. `Integer.parseInt(input)` 解析，若抛 `NumberFormatException` 就提示「输入无效，请输入数字编号！」并 `continue`；
  4. `switch (choice)` 把 1~9 分发到 `LibrarySystem` 的对应方法（需要参数的先 `System.out.print` 提示用户输入 ISBN / 书名 / 关键字）；
  5. 输入 `0` 时打印告别语、`sc.close()` 并 `return` 结束程序；其他数字提示「没有该功能，请重新输入！」。
- **达成的效果**：一个可以反复操作的交互式菜单，输错不会崩溃。
</details>

<details>
<summary><b>② LibrarySystem.java —— 业务核心类</b></summary>

**两个成员变量（“数据仓库”）：**

| 变量 | 实际类型 | 作用 |
| --- | --- | --- |
| `books` | `HashMap<String, Book>` | ISBN → 图书对象。查询、借阅、归还都用它按 ISBN 一步定位，平均 O(1) |
| `categories` | `TreeMap<String, List<Book>>` | 分类名 → 该分类下的图书列表。`TreeMap` 是红黑树，key 按字典序自动排好，分类展示不用再排序 |

**九个业务方法：**

| 方法 | 做什么 | 达成的效果 |
| --- | --- | --- |
| `addBook(Book book)` | `books.put(isbn, book)`；分类不存在时 `putIfAbsent` 新建 `ArrayList` 再 `add` | 「图书录入成功：书名」 |
| `search(String isbn)` | `books.get(isbn)` | 按 ISBN 秒查；不存在提示「图书不存在」 |
| `showCategory()` | 遍历 `categories.keySet()`（已按分类名排序）逐类输出 | 图书按分类整齐分组展示 |
| `borrow(String isbn)` | 查不到提示；`isBorrowed()` 为真提示「该书已借出」；否则 `setBorrowed(true)` 并 `addBorrowCount()` | 「借阅成功：书名」，借阅次数 +1 |
| `back(String isbn)` | 存在则 `setBorrowed(false)`（借阅次数保留） | 「归还成功：书名」，书重新变为在馆 |
| `hotRank()` | 全部图书放进 `PriorityQueue`，比较器 `(a,b) -> b.getBorrowCount() - a.getBorrowCount()` 变成大顶堆，循环 `poll()` 取前 10 | 热门图书排行榜（按借阅次数降序） |
| `fuzzySearch(String keyword)` | 遍历 `books.values()`，`book.getName().contains(keyword)` 命中就输出 | 按书名关键字模糊搜出所有相关图书 |
| `recommend()` | 只把「在馆」的书放进同样规则的大顶堆，取前 5 | 推荐“在馆且热门”的图书（提高任务） |
| `showAll()` | 遍历 `books.values()` 全部输出 | 查看所有馆藏图书 |

- **实例**：整个程序运行期间只有一个 `LibrarySystem` 实例（在 `Main.main` 中创建），所有图书都存放在这个实例的两个 Map 里。
- **达成的效果**：把“数据存哪里”和“功能怎么做”集中管理，`Main` 只负责菜单交互，职责清晰。
</details>

<details>
<summary><b>③ Book.java —— 图书实体类</b></summary>

**五个属性（全部 `private`，外部只能通过方法访问）：**

| 属性 | 类型 | 含义 |
| --- | --- | --- |
| `isbn` | `String` | ISBN 编号（在 `books` 中作为唯一 key） |
| `name` | `String` | 书名（模糊搜索按它匹配） |
| `category` | `String` | 分类（在 `categories` 中作为分组 key） |
| `borrowed` | `boolean` | 是否已借出，构造时默认 `false`（在馆） |
| `borrowCount` | `int` | 借阅次数，构造时默认 `0`，借阅一次 +1 |

**方法：** 构造方法 `Book(isbn, name, category)`；`getIsbn / getName / getCategory`；`isBorrowed / setBorrowed`；`getBorrowCount / addBorrowCount`；重写 `toString()` 输出 `ISBN:… 书名:… 分类:… 状态:在馆/已借出 借阅次数:…`。

- **实例**：每录入一本书就 `new Book(isbn, name, category)` 产生一个实例，被 `books` 和 `categories` 同时引用（同一个对象，两处修改同步生效）。
- **达成的效果**：一本书的信息被封装成一个对象，借出状态和借阅次数跟着对象走。
</details>

<details>
<summary><b>④ 核心数据结构 —— 为什么选它们</b></summary>

| 数据结构 | 用在哪 | 为什么 |
| --- | --- | --- |
| `HashMap` | `books` | 按 key（ISBN）直接哈希定位，录入 / 查询 / 借还平均 O(1) |
| `TreeMap` | `categories` | 红黑树按 key（分类名）自动有序，`showCategory()` 直接顺序遍历即可 |
| `PriorityQueue` | `hotRank()` / `recommend()` | 二叉堆，配合“借阅次数降序”比较器，每次 `poll()` 取出当前最热的一本，取 Top10 / Top5 不用全排序 |

</details>

---

## 四、目录结构

```
实验四_图书馆智能检索系统/
├── Main.java                  # 程序入口：菜单循环与功能分发
├── LibrarySystem.java         # 业务核心：9 个管理方法与 2 个 Map 容器
├── Book.java                  # 实体类：5 个属性 + getter/setter/toString
├── docs/
│   └── architecture.html      # 交互式架构图（离线可打开）
├── README.md                  # 本说明
└── .gitignore                 # 忽略 *.class、out/、IDE 配置等
```

## 五、运行方式

在 `src` 目录下（即 `实验四_图书馆智能检索系统` 的上一级）执行：

```bash
javac -encoding UTF-8 实验四_图书馆智能检索系统/*.java
java 实验四_图书馆智能检索系统.Main
```

> 代码中声明了 `package 实验四_图书馆智能检索系统;`，所以编译运行时要保持目录层级与包名一致。
