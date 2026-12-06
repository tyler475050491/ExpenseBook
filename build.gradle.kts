// AGP 9.1.x 自带 Kotlin（built-in Kotlin），无需再应用 kotlin-android 插件
// 与 Gradle 9.8.2 配套，JBR 25 运行
plugins {
    id("com.android.application") version "9.1.0" apply false
    // AGP 9.1 内置 Kotlin 2.2.10，Compose 编译器插件版本与其保持一致
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}