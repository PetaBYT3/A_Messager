package com.a.messenger.module

import com.a.messenger.repository.RepositoryAuth
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.viewmodel.ViewModelSignIn
import com.a.messenger.viewmodel.ViewModelSignUp
import com.a.messenger.viewmodel.ViewModelSplash
import com.a.messenger.viewmodel.ViewModelUserName
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

object Module {
    private val moduleViewModel = module {
        viewModelOf(::ViewModelSplash)
        viewModelOf(::ViewModelSignIn)
        viewModelOf(::ViewModelSignUp)
        viewModelOf(::ViewModelUserName)
    }

    private val moduleRepository = module {
        factoryOf(::RepositoryAuth)
        factoryOf(::RepositoryUser)
    }

    fun getAllModule() = listOf(
        moduleViewModel,
        moduleRepository
    )
}