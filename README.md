# base

`cn.firco:base` 是 Firco Java 项目共用的基础结果类型，提供 `Result<T>` 及其成功、失败、异常链、消息追加与类型转换能力。

## 使用

以 Gradle 复合构建引入：

```kotlin
// settings.gradle.kts
includeBuild("third_party/base")
```

```kotlin
// build.gradle.kts
dependencies {
    implementation("cn.firco:base:0.0.1-SNAPSHOT")
}
```

也可以发布到本地 Maven 仓库：

```bash
./gradlew publishToMavenLocal
```

## 构建

```bash
./gradlew build
```

Java 版本与依赖版本见 [build.gradle.kts](build.gradle.kts)。
