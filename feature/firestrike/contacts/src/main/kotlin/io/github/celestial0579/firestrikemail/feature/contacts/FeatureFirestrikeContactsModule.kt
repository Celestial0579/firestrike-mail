package io.github.celestial0579.firestrikemail.feature.contacts

import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactsRepository
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContentResolverContactsRepository
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureFirestrikeContactsModule: Module = module {
    factory<ContactsRepository> { ContentResolverContactsRepository(context = androidContext()) }

    viewModel {
        ContactsViewModel(
            repository = get(),
        )
    }
}
