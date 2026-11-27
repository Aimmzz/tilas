plugins {
    alias(libs.plugins.tilas.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            implementation(projects.core.database)
            implementation(projects.core.datastore)
            implementation(projects.core.storage)
            implementation(projects.core.scanner)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
    }
}
