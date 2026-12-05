# Spring 源码学习环境搭建笔记

最近准备系统地读一遍 Spring 源码，边看边加注释，再写些测试验证自己的理解。原本以为把仓库拉下来，用 IDEA 打开就行，实际搭建时还是在分支和 Gradle 下载上花了些时间。

这里把整个过程记下来，从 fork 仓库开始，到能在 IDEA 中运行测试、打断点跟源码为止。

## 先选一个版本

这次选择的是 Spring Framework 的 `5.3.x` 分支，拉取时源码中的版本标记为 `5.3.39-SNAPSHOT`。

主要是想先把 IoC、依赖注入、AOP 和事务这些流程看明白。Spring 5 的源码资料比较容易对照，适合作为第一轮学习的起点，以后再切到 Spring 6，对比实现上的变化。

我的环境如下：

| 项目 | 配置 |
| --- | --- |
| 操作系统 | Windows |
| 开发工具 | IntelliJ IDEA 2024.1.4 |
| JDK | 本文按 JDK 8 配置 |
| Spring 分支 | `5.3.x` |
| Gradle | 项目自带的 Wrapper，版本为 `7.5.1` |
| 学习分支 | `study/5.3.x` |

## fork 时只复制了 main，怎么拿到 5.3.x？

我先把官方仓库 fork 到自己的 GitHub 账号下。fork 时勾选了“仅复制 main 分支”，所以自己的远程仓库里没有 `5.3.x`。

这种情况不需要重新 fork，添加官方仓库作为上游，再从官方拉取即可。

先克隆自己的仓库。下面是在已经建好的空目录中执行：

```powershell
cd D:\document\myGithub\spring\spring-framework
git clone https://github.com/wingsforeverfree/spring-framework.git .
```

Git 默认把克隆的远程仓库叫作 `origin`。再添加一个名为 `upstream` 的远程仓库，指向 Spring 官方：

```powershell
git remote add upstream https://github.com/spring-projects/spring-framework.git
git fetch upstream 5.3.x:refs/remotes/upstream/5.3.x
git switch -c 5.3.x --track upstream/5.3.x
```

这里刚开始容易混淆：**`origin` 和 `upstream` 都是远程仓库的别名，不是分支名。**

- `origin` 指向自己的 fork，以后把学习记录推送到这里。
- `upstream` 指向官方仓库，用来获取官方源码。
- 本地的 `5.3.x` 基于官方的 `upstream/5.3.x` 创建。

可以用下面两条命令看看当前状态：

```powershell
git remote -v
git branch -vv
```

## 给自己的注释和测试单独建一个分支

直接在 `5.3.x` 上学习也可以。不过我准备长期加中文注释、补测试，还是单独建一个学习分支，之后回看原始实现或同步官方代码都方便一些。

```powershell
git switch -c study/5.3.x 5.3.x
```

这样，`5.3.x` 留作源码基准，自己的修改放在 `study/5.3.x`。

有了学习记录后，按需要添加文件并提交：

```powershell
git add <需要提交的文件路径>
git commit -m "添加 Spring 源码学习注释和测试"
git push -u origin study/5.3.x
```

首次推送会在自己的 GitHub 仓库中创建同名分支。后续在这个分支提交后，直接 `git push` 即可。提交前看一下 `git status`，避免把无关的本机配置带进去。

## 用 IDEA 打开，交给 Gradle 导入

在 IDEA 中选择 **File → Open**，打开项目根目录：

```text
D:\document\myGithub\spring\spring-framework
```

按提示信任项目、加载 Gradle 工程，然后到下面的位置确认配置：

**Settings → Build, Execution, Deployment → Build Tools → Gradle**

| 配置项 | 选择 |
| --- | --- |
| Gradle distribution / Use Gradle from | Wrapper / gradle-wrapper.properties |
| Gradle JVM | JDK 8 |
| Build and run using | Gradle |
| Run tests using | Gradle |

Project SDK 也按 JDK 8 配置。

项目已经带了 Gradle Wrapper，版本写在 `gradle/wrapper/gradle-wrapper.properties` 中：

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-7.5.1-bin.zip
```

所以不用先在电脑上安装一套 Gradle。使用 Wrapper 时，它会下载项目指定的 `7.5.1`，随后再下载构建插件和项目依赖。

## Gradle 下载慢，先找对配置目录

这一步是我花时间最多的地方。最初把代理配置写到了默认目录：

```text
C:\Users\Administrator\.gradle\gradle.properties
```

但本机以前用过 Gradle，已经设置了 `GRADLE_USER_HOME`，实际指向：

```text
D:\software\program\gradle\gradle-4.5.1-bin\repository
```

IDEA 的 **Gradle user home** 也指向这里。因此，这次真正应该配置的是：

```text
D:\software\program\gradle\gradle-4.5.1-bin\repository\gradle.properties
```

在 PowerShell 中可以查看环境变量：

```powershell
$env:GRADLE_USER_HOME
```

顺便把两个变量的区别记一下：

| 环境变量 | 用途 |
| --- | --- |
| `GRADLE_HOME` | 手动安装的 Gradle 所在目录 |
| `GRADLE_USER_HOME` | 用户配置、下载缓存和依赖缓存所在目录 |

**决定用户级代理配置放在哪里的是 `GRADLE_USER_HOME`。** 如果没有设置它，IDEA 也没有指定其他用户目录，才使用默认的用户目录 `.gradle`。

路径中虽然有 `gradle-4.5.1-bin`，但这里的 `repository` 只是拿来存配置和缓存，并不表示项目正在使用 Gradle 4.5.1。当前版本仍然由 Wrapper 决定。

安装包会缓存在用户目录下的 `wrapper\dists\gradle-7.5.1-bin\<哈希目录>` 中，项目依赖则主要缓存在 `caches` 下面，后续可以复用。

## Gradle 代理和 Clash 要配合起来

找到实际用户目录后，在其中的 `gradle.properties` 加上代理：

```properties
systemProp.http.proxyHost=127.0.0.1
systemProp.http.proxyPort=7890
systemProp.https.proxyHost=127.0.0.1
systemProp.https.proxyPort=7890
```

`7890` 是我本机 Clash 的 HTTP 代理端口，照着配置时要换成自己实际使用的端口。这些是本机设置，放在用户目录即可，不用写进 Spring 仓库。

配置后下载仍然慢，后来才发现 Clash 当时没有开启全局。切换到全局模式后，速度就上来了。

这两个设置控制的是不同环节：

```text
Gradle
  → 按代理配置把请求交给 127.0.0.1:7890
  → Clash 根据模式和策略选择出口
  → 下载服务器
```

规则模式会按规则选择直连或代理；全局模式会交给 GLOBAL 中选中的策略或节点。这次可能是原来的规则让下载请求走了直连或较慢的出口，具体命中了哪条规则还需要看连接记录。

因此，**并不是下载 Gradle 必须开全局**。规则选对了出口，也可以很快。如果下载卡住，可以在 Clash 的连接记录里搜索这些域名：

```text
services.gradle.org
github.com
release-assets.githubusercontent.com
```

本次测试时，官方安装包地址会跳转到 GitHub，再跳转到文件下载域名，只关注第一个域名可能会漏掉后面的连接。

Gradle 下载完成后，可以切回规则模式继续同步依赖。不同仓库的网络情况不同，国内仓库通常适合直连，其他仓库要看实际速度。Gradle 安装包和 Maven 依赖也是两类下载，修改 Maven 镜像不能直接加速 Wrapper 的安装包下载。

如果想手动下载，也可以从[官方地址下载 Gradle 7.5.1](https://services.gradle.org/distributions/gradle-7.5.1-bin.zip)，解压后在 IDEA 中选择 **Local installation**，指向包含 `bin`、`lib` 的解压目录。版本保持与项目一致即可。

## 依赖下载完成后，再刷新一下 Gradle

第一次同步需要下载的东西比较多，我这次花了大约十分钟。看到下面的日志，说明对应任务已经成功：

```text
BUILD SUCCESSFUL in 10m 10s
6 actionable tasks: 4 executed, 2 from cache
```

**依赖下载完成后，在 IDEA 右侧 Gradle 工具窗口中，再点击一次刷新按钮（Reload All Gradle Projects），等待同步和索引结束。** 接下来就可以打开测试类，运行或调试了。

同步日志中还出现了两类提示，顺手记在这里。

第一类是 Gradle 弃用警告：

```text
Deprecated Gradle features were used in this build,
making it incompatible with Gradle 8.0.
```

这是脚本或插件使用了旧接口的提示，不代表当前 Gradle 7.5.1 构建失败。学习这个分支，继续用项目指定版本即可，不用为了消除警告升级到 Gradle 8。

另一类是 Build Scan 后台任务失败：

```text
Build scan background action failed.
Process 'command 'git'' finished with non-zero exit value 128
```

从堆栈看，失败发生在构建报告收集 Git 信息时。前面的同步任务已经成功，这个后台错误没有阻止继续运行测试。单凭退出码 128 不能判断 Git 的具体问题，需要结合它的错误输出排查。

## 从一个现成测试开始跟源码

Spring 自带了大量测试，刚开始不用急着点整个项目的 `build`。先找一个和容器启动有关的小用例，跑通以后再打断点，比较容易把入口和调用链串起来。

可以从这个测试类开始：

```text
spring-context/src/test/java/org/springframework/context/annotation/AnnotationConfigApplicationContextTests.java
```

里面的 `registerAndRefresh()` 做了几件很直观的事：创建容器、注册配置类、调用 `refresh()`，然后获取 Bean。

在 IDEA 中找到这个方法，点击左侧绿色三角，选择 **Run**。确认运行成功后，在方法中的 `context.refresh()` 处打断点，再选择 **Debug**，使用 Step Into 进入源码。

先沿着下面的流程看，不必一开始就追完每个分支：

```text
创建 AnnotationConfigApplicationContext
    → 注册配置类
    → refresh() 刷新容器
    → 执行 BeanFactoryPostProcessor
    → 注册 BeanPostProcessor
    → 创建单例 Bean、完成依赖注入
    → getBean() 获取 Bean
```

首次运行测试还可能下载额外依赖、编译相关模块，耐心等它完成。后续在 `study/5.3.x` 上边调试边写注释，再补自己的测试用例就可以了。

## 以后学习 Spring 6 怎么办？

为另一个版本再建一条学习分支即可。例如学习 `6.2.x`，先提交或保存当前修改，再执行：

```powershell
git fetch upstream
git switch -c study/6.2.x --no-track upstream/6.2.x
git push -u origin study/6.2.x
```

想回来看 Spring 5 时切回来：

```powershell
git switch study/5.3.x
```

两个版本的学习记录各自保存。切到 Spring 6 后，需要按那个分支的要求重新设置 JDK 和同步 Gradle，不能继续沿用这里的 JDK 8 配置，Spring 6 的 Java 基线是 JDK 17。

## 参考资料

- [Spring 官方构建说明](https://github.com/spring-projects/spring-framework/wiki/Build-from-Source)
- [Gradle 用户目录与配置](https://docs.gradle.org/current/userguide/build_environment.html)
- [Gradle 网络代理配置](https://docs.gradle.org/current/userguide/networking.html)
- [IDEA Gradle 设置](https://www.jetbrains.com/help/idea/gradle-settings.html)
- [Clash / Mihomo 运行模式](https://github.com/MetaCubeX/Meta-Docs/blob/main/docs/config/general.md)
