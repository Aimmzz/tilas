plugins {
    alias(libs.plugins.tilas.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Pengecualian SPEC §4: feature:scan boleh memakai core:scanner (peluncur UI-bound).
            implementation(projects.core.scanner)
        }
    }
}
