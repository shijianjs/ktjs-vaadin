import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    kotlin("multiplatform")
}

// Wrapper version = {upstream npm version}-kt.{revision}. See the versioning section in AGENTS.md.
@Suppress("UNCHECKED_CAST")
val npmVersions = rootProject.extra["npmVersions"] as Map<String, String>
@Suppress("UNCHECKED_CAST")
val wrapperRevisions = rootProject.extra["wrapperRevisions"] as Map<String, Int>
val upstreamVersion = npmVersions.getValue("@vaadin/button")
val wrapperRevision = wrapperRevisions.getValue(project.name)
// Empty in a release build, `-SNAPSHOT` in a working tree: see the note in the root build script.
@Suppress("UNCHECKED_CAST")
val versionSuffix = rootProject.extra["versionSuffix"] as String
version = "$upstreamVersion-kt.$wrapperRevision$versionSuffix"
description = "Kotlin/JS wrappers for the free Vaadin web components."

kotlin {
    js {
        useEsModules()

        browser {
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }
    }

    sourceSets {
        jsMain.dependencies {
            api(libs.kotlin.browser)
            // Typed `Attribute` objects (`ButtonElement.disabledAttr`): the generated `XxxAttributes`
            // objects expose `Attribute<T>` in the public surface, so this is `api`, not `implementation`.
            api(libs.ktjs.wrapper.kit)
            // Every @vaadin/* entry in the root package.json is installed; package.json is the
            // single source of truth for upstream versions, so a Dependabot bump reaches all
            // packages that release together.
            npmVersions.keys
                .filter { it.startsWith("@vaadin/") }
                .forEach { implementation(npm(it, npmVersions.getValue(it))) }
        }
        jsTest.dependencies {
            implementation(kotlin("test"))
            // `csstype.Properties` is the typed view of `style`. The test source set casts it once as
            // `typedStyle`, which is exactly what `ktjs-dom-kit`'s `inlineStyle` does — but dom-kit
            // is not on this module's classpath (the klib ships against `ktjs-wrapper-kit` alone),
            // and taking it just for one property would drag emotion's serializer along.
            implementation(libs.kotlin.csstype)
        }
    }
}
