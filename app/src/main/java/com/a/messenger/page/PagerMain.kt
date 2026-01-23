package com.a.messenger.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.xliiicxiv.tensor.template.generalPadding
import kotlinx.coroutines.launch

@Composable
fun PagerMain(
    backStack: NavBackStack<NavKey>,
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(
        pageCount = { 3 }
    )

    Scaffold(
        backStack = backStack,
        pagerState = pagerState,
        snackBarHostState = snackBarHostState
    )
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    pagerState: PagerState,
    snackBarHostState: SnackbarHostState
) {
    Scaffold(
        modifier = Modifier
            .imePadding(),
        contentWindowInsets = WindowInsets(top = 0.dp),
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Content(
                    backStack = backStack,
                    pagerState = pagerState,
                    snackBarHostState = snackBarHostState
                )
            }
        },
        bottomBar = {
            BottomBar(
                pagerState = pagerState
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    pagerState: PagerState,
    snackBarHostState: SnackbarHostState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        HorizontalPager(
            modifier = Modifier
                .fillMaxSize(),
            state = pagerState,
        ) { index ->
            when (index) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        PageMessageRoom(
                            backStack = backStack,
                            snackBarHostState = snackBarHostState
                        )
                    }
                }
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        PageStory(
                            backStack = backStack,
                            snackBarHostState = snackBarHostState
                        )
                    }
                }
                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        PageProfile(
                            backStack = backStack,
                            snackBarHostState = snackBarHostState
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(
    pagerState: PagerState
) {
    val scope = rememberCoroutineScope()
    data class NavigationBarItemList(
        val title: String,
        val icon: ImageVector,
        val onClick: () -> Unit
    )
    val navigationBarItemList = listOf(
        NavigationBarItemList(
            title = "Message",
            icon = Icons.Rounded.Message,
            onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(0)
                }
            }
        ),
        NavigationBarItemList(
            title = "Status",
            icon = Icons.Rounded.History,
            onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(1)
                }
            }
        ),
        NavigationBarItemList(
            title = "Profile",
            icon = Icons.Rounded.Person,
            onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(2)
                }
            }
        )
    )
    NavigationBar(
        modifier = Modifier
            .clip(RoundedCornerShape(
                topStart = generalPadding,
                topEnd = generalPadding
            )),
        content = {
            navigationBarItemList.forEachIndexed { index, navigation ->
                NavigationBarItem(
                    selected = pagerState.currentPage == index,
                    onClick = { navigation.onClick.invoke() },
                    icon = {
                        Icon(
                            imageVector = navigation.icon,
                            contentDescription = null
                        )
                    }
                )
            }
        }
    )
}