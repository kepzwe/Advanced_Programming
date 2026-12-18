# Library Management System

Java based console program which is used to manage books,magazines and DVDs. Each Item has unique id therefore loan Details of two items with same name but different type(e.g. Book and movie) will be distinct.

**Kerem Altun**
[repository](./) · [Source](./src/) · video demo coming soon

## How to Start

Requirements : **jdk 21** and `Java` & `javac` commands on path. 
Only uses `Java.lang`,`Java.util` and `Java.io` packages. Tested on jdk 21 and jdk 27.

### Intellij Idea

Navigate to the project directory containing `README.md` and `src` directory.
Change project SDK to jdk 21 (**file -> project structure -> project**)
If `src` directory is not recognized as sources root by intellij, right click on `src` and select **Mark Directory as -> sources root**.
Then open [Main.Java](./src/Main.Java) file and click on green triangle button next to main function and select **Run 'Main.main()'**. Then fill in the fields of Run window.

### Terminal

To Run the program in Terminal go to project directory and execute these commands.

```sh
Javac -encoding UTF-8 -d out -sourcepath src src/Main.Java
Java -cp out main
```

After first execution only second command needs to be executed if nothing is changed.

## Sample Loan Operation

1. Add Item by selecting option **1** and add book by selecting option **1**. Enter values as prompted (`B101`,`North Wind`,`m. Reed` and `412`).
2. To lend the Item select option **6**. Enter Item id(`B101`) and name of the person.
3. Search by selecting option **3** and Enter search term `wind`. The book will appear as **on loan** now.
4. From search results select option **7** and Enter Item id (`B101`) and days late (`3`).

The output should be as follows.

```text
[ok] North Wind returned. Late fee: 15 TL
```

Days late will be asked by operator. If you want to return Item without being late you can Enter `0` as value.

| Item | Details | Late fee per day |
| ---- | ---------------------------- | ----------------: |
| book | Author + page count | 5 TL |
| Magz | publisher + issue number | 3 TL |
| dvd | director + duration(minute) | 8 TL |

## Shortcuts and Menu Items

| key | description |
| ------------- | ------------------------------------------------------- |
| `1` / `2` | adding Item or listing catalog |
| `3` | search by full or partial id or title |
| `4` | modify Item Details or modify loan status |
| | *to keep the value in bracket just press Enter* |
| `5` | delete Item |
| | *to keep the Item just press Enter or to delete type y* |
| `6` / `7` | donate Item or return Item |
| `8` | exit and save |
| `C` | toggle color in menu |
| `/back` | go back without Saving |

## Data Storage

On first Run it creates two files `data/items.txt` to store items and `data/logs.txt` to store transaction logs. These files will be updated after successful completion of operation.

Open this directory in intellij and Terminal. If you have opened src folder as project then you may see your data files at `src/data/`. The data files are not checked in to repo because they can contain sensitive information like user names etc.

## Source Explanation

- [model](./src/model/) has libraryitem class and its sub classes(used for calculating late fees)
- [libraryservice](./src/service/libraryservice.Java) is used for search,catalog update,lending items
- [FileStorage](./src/storage/FileStorage.Java) is used for writing/reading items and logging to log file
- [util](./src/util/) has some useful functions for console interaction and validations
