// Top-level build file — LenzFrame Nativo (projeto separado do app Capacitor).
// Classpath clássico (mesmo estilo do projeto Capacitor, que builda neste
// ambiente) em vez do plugins DSL.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.13.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.1.20")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.1.20")
    }
}
