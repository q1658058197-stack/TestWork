# PDFBox PDF 合并示例

这是一个可直接在 IntelliJ IDEA 里运行的 Maven 项目，使用 `Apache PDFBox` 合并多个 PDF。

## 环境要求

- IntelliJ IDEA
- JDK 16 或更高版本
- Maven 可用

## 在 IDEA 中打开

1. 打开 IDEA。
2. 选择 `Open`。
3. 选择当前项目目录 `E:\IDEATest\Test`。
4. 等待 IDEA 自动识别为 Maven 项目并下载依赖。
5. 如果右下角提示加载 Maven，点击加载。

## JDK 设置

1. 打开 `File -> Project Structure -> Project`。
2. `Project SDK` 选择 JDK 16 或更高版本。
3. `Language level` 选择 `SDK default` 即可。

## 运行方式

1. 打开 `src/main/java/org/example/Main.java`。
2. 点击 `main` 方法左侧的运行按钮。
3. 程序启动后会弹出一个桌面窗口。

## 功能说明

- `选择 PDF`：可一次选择两个或多个 PDF 文件。
- `清空列表`：清空当前已选文件。
- `选择输出位置`：指定合并后的 PDF 保存位置。
- `开始合并`：执行 PDF 合并。

## 说明

- 如果你只想合并两个 PDF，选择两个文件即可。
- 如果输出文件名没有 `.pdf` 后缀，程序会自动补上。
- 当前合并逻辑按你选择文件的顺序进行合并。
