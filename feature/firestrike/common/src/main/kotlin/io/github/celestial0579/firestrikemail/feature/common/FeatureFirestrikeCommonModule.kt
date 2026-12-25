package io.github.celestial0579.firestrikemail.feature.common

import io.github.celestial0579.firestrikemail.feature.common.permission.PermissionRequestStore
import io.github.celestial0579.firestrikemail.feature.common.permission.SharedPreferencesPermissionRequestStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val featureFirestrikeCommonModule: Module = module {
    single<PermissionRequestStore> { SharedPreferencesPermissionRequestStore(context = androidContext()) }
}
