import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    kotlin("multiplatform")
    id("com.google.devtools.ksp")
}

configurations.configureEach {
    resolutionStrategy.dependencySubstitution {
        // `ktjs-demo-kit`'s POM asks for the *released* wrapper, and this build produces that very
        // module from source. Two npm workspaces with one name are rejected at install time
        // (EDUPLICATEWORKSPACE), so the released coordinate is swapped for the project: the copy
        // being edited is the only one.
        substitute(module("io.github.shijianjs:ktjs-vaadin-web-components"))
            .using(project(":ktjs-vaadin-web-components"))
    }
}

kotlin {
    js {
        useEsModules()

        // The demo is a standalone page, so the JS target needs an executable webpack bundle.
        binaries.executable()
        browser {
            // The demo's own tests are the JVM e2e suite; the JS target still needs a browser
            // environment. The Playwright runner replaces Karma, whose git dependency no longer
            // installs under npm 11.
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }
    }

    // The JVM target carries only the Playwright end-to-end suite in `src/jvmTest`; the demo itself
    // stays a JS page.
    jvm()

    sourceSets {
        jsMain.dependencies {
            implementation(libs.kotlin.browser)
            // Wrapper modules used by the demo.
            implementation(project(":ktjs-vaadin-web-components"))
            // The demo shell: layout, drawer, menus, router and i18n are one package, shared with every
            // other `ktjs-*` demo.
            implementation(libs.ktjs.demo.kit.js)
            // The component index draws a group's mark with the same icons the drawer uses.
            implementation(libs.ktjs.iconify.icon.js)
        }

        jvmTest.dependencies {
            implementation(libs.playwright)
            implementation(libs.hutool.all)
            implementation(libs.junit.jupiter)
            implementation(libs.junit.pioneer)
            implementation(kotlin("test-junit5"))
            runtimeOnly(libs.junit.platform.launcher)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Lumo theme
//
// Vaadin 25 ships Lumo as a plain stylesheet: `lumo.css` declares the design tokens and the
// `@media lumo_<module>` blocks that `LumoInjectionMixin` copies into each component's Shadow DOM
// by reading `document.styleSheets`. It therefore has to be a real stylesheet of the page, not an
// inline string and not something webpack could bundle (the Kotlin/JS webpack config has no CSS
// loader).
//
// `dist/lumo.css` is the pre-built, self-contained build of that stylesheet (no `@import`s, the
// icon font is inlined), so it only has to be copied next to `index.html`. The package arrives as
// a transitive npm dependency, and npm decides where it lives: under the demo's own workspace
// package, or hoisted to the workspace root. Both are checked, and the copy still filters — a
// package's `dist/` is not always three files.
// ---------------------------------------------------------------------------------------------
val lumoDist = providers.provider {
    listOf(
        rootProject.layout.buildDirectory.dir("js/packages/${rootProject.name}-${project.name}/node_modules/@vaadin/vaadin-lumo-styles/dist"),
        rootProject.layout.buildDirectory.dir("js/node_modules/@vaadin/vaadin-lumo-styles/dist"),
    ).map { it.get().asFile }
        .firstOrNull { it.resolve("lumo.css").isFile }
        ?: rootProject.layout.buildDirectory.dir("js/packages/${rootProject.name}-${project.name}/node_modules/@vaadin/vaadin-lumo-styles/dist").get().asFile
}

val copyLumoStyles = tasks.register<Copy>("copyLumoStyles") {
    description = "Copies the pre-built Lumo stylesheets into the demo resources."
    dependsOn(":kotlinNpmInstall")
    from(lumoDist) {
        include("lumo.css")
        include("utility.css")
    }
    into(layout.buildDirectory.dir("generated/lumo"))
    // `Copy` treats a missing source as nothing to copy, so a wrong path used to ship an empty
    // directory and an unstyled page with no error at all.
    doFirst {
        check(lumoDist.get().resolve("lumo.css").isFile) {
            "Lumo stylesheets not found under build/js — the npm install did not bring in " +
                "@vaadin/vaadin-lumo-styles, or npm moved it somewhere else: ${lumoDist.get()}"
        }
    }
}

kotlin.sourceSets.getByName("jsMain").resources.srcDir(copyLumoStyles)

// ---------------------------------------------------------------------------------------------
// Site mark
//
// The logo lives with the site's static files, so the demo does not keep a second copy of it: the
// build copies it into the demo resources with the same `img/` layout the site uses.
// ---------------------------------------------------------------------------------------------
val brandTarget = layout.buildDirectory.dir("generated/brand")

val brandAssets = tasks.register<Copy>("brandAssets") {
    description = "Copies the repository logo into the demo resources."
    from(rootProject.file("docs/src/jsMain/resources/static/img/ktjs-vaadin-logo.svg")) {
        into("img")
    }
    into(brandTarget)
    // A copy task leaves behind what the source no longer has, so a renamed brand asset would
    // survive in the demo's resources and ship on Pages.
    doFirst {
        brandTarget.get().asFile.deleteRecursively()
    }
}

kotlin.sourceSets.getByName("jsMain").resources.srcDir(brandAssets)

// ---------------------------------------------------------------------------------------------
// End-to-end suite
//
// The suite lives in `src/jvmTest`, so the demo stays one KMP module instead of carrying a second
// Gradle project. It uses Playwright's official JUnit 5 integration plus Hutool's SimpleServer for
// the static bundle, and reuses the Chromium that `kotlinInstallPlaywrightBrowsers` installs for
// the Kotlin/JS browser tests (hence the pinned Playwright version in the dependencies).
// `jvmTest` itself is disabled to keep `build`/`check` browser-free; this dedicated task runs the
// same test compilation on demand.
// ---------------------------------------------------------------------------------------------
val jvmE2eCompilation = kotlin.targets.getByName("jvm").compilations.getByName("test")

tasks.register<Test>("e2eTest") {
    group = "verification"
    description = "Runs the Kotlin/JVM Playwright suite against the bundled demo page."
    useJUnitPlatform()
    dependsOn("jsBrowserDistribution", ":ktjs-vaadin-web-components:kotlinInstallPlaywrightBrowsers")

    testClassesDirs = jvmE2eCompilation.output.classesDirs
    classpath = files(jvmE2eCompilation.output.allOutputs, jvmE2eCompilation.runtimeDependencyFiles)
    systemProperty("demo.dist", layout.buildDirectory.dir("dist/js/productionExecutable").get().asFile.absolutePath)
    systemProperty("e2e.output", layout.buildDirectory.dir("e2e-results").get().asFile.absolutePath)
    systemProperty("junit.jupiter.execution.timeout.default", "30 s")

    outputs.upToDateWhen { false }
}

tasks.named<Test>("jvmTest") { enabled = false }

/**
 * `ktjs-dom-kit-ksp` writes the `…DefaultReference` each element's companion extends — the tag and the
 * `observedAttributes` array — from the class's declarations, plus one `<prefix>CustomElements` object
 * listing all of them. The prefix spells the tags this demo already uses: `vaadin-demo-`.
 */
dependencies {
    add("kspJs", libs.ktjs.dom.kit.ksp)
}

ksp {
    arg("ktjs.tagPrefix", "vaadin-demo-")
}
