package com.a.messenger.module

import com.a.messenger.repository.RepositoryAuth
import com.a.messenger.repository.RepositoryMessage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.viewmodel.ViewModelEditProfile
import com.a.messenger.viewmodel.ViewModelMessageBubble
import com.a.messenger.viewmodel.ViewModelMessageRoom
import com.a.messenger.viewmodel.ViewModelProfile
import com.a.messenger.viewmodel.ViewModelSearchUser
import com.a.messenger.viewmodel.ViewModelSignIn
import com.a.messenger.viewmodel.ViewModelSignUp
import com.a.messenger.viewmodel.ViewModelSplash
import com.a.messenger.viewmodel.ViewModelStory
import com.a.messenger.viewmodel.ViewModelUserDisplay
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
        viewModelOf(::ViewModelUserDisplay)
        viewModelOf(::ViewModelMessageRoom)
        viewModelOf(::ViewModelStory)
        viewModelOf(::ViewModelMessageBubble)
        viewModelOf(::ViewModelSearchUser)
        viewModelOf(::ViewModelProfile)
        viewModelOf(::ViewModelEditProfile)
    }

    private val moduleRepository = module {
        factoryOf(::RepositoryAuth)
        factoryOf(::RepositoryUser)
        factoryOf(::RepositoryMessage)
    }

    fun getAllModule() = listOf(
        moduleViewModel,
        moduleRepository
    )
}