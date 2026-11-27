package com.aimcode.tilas.core.billing.di

import com.aimcode.tilas.core.billing.AllFreeFeatureGate
import com.aimcode.tilas.core.billing.FeatureGate
import org.koin.core.module.Module
import org.koin.dsl.module

public val billingModule: Module = module {
    single<FeatureGate> { AllFreeFeatureGate() }
}
