plugins {
    java
}

group = "org.example.heroes_task"
version = "1.0-SNAPSHOT"

dependencies {
    implementation(files("libs/heroes_task_lib-1.0-SNAPSHOT.jar"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

sourceSets {
    main {
        java {
            setSrcDirs(listOf("src/programs"))
        }
    }
}

tasks.register<Jar>("buildJar") {
    archiveBaseName.set("heroes_task_impl")
    from(sourceSets.main.get().output)
    manifest {
    }
}
