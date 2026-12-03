package com.example.fitnessapp.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.fitnessapp.Screens.BookingScreen
import com.example.fitnessapp.Screens.ChatScreen
import com.example.fitnessapp.Screens.HomeScreen
import com.example.fitnessapp.Screens.LoginScreen
import com.example.fitnessapp.Screens.NotificationsScreen
import com.example.fitnessapp.Screens.PersonalDataScreen
import com.example.fitnessapp.Screens.ProfileScreen
import com.example.fitnessapp.Screens.RegisterScreen
import com.example.fitnessapp.Screens.ScheduleScreen
import com.example.fitnessapp.Screens.SubscriptionCatalogScreen
import com.example.fitnessapp.Screens.SubscriptionDetailsScreen
import com.example.fitnessapp.Screens.SubscriptionsScreen
import com.example.fitnessapp.Screens.VisitHistoryScreen
import com.example.fitnessapp.Screens.WelcomeScreen
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import com.example.fitnessapp.data.FitnessDatabase
import com.example.fitnessapp.ktor.clearUserData
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun AppNavHost(navController: NavHostController) {
    val context = LocalContext.current

    val database = remember {
        FitnessDatabase.getDatabase(context)
    }

    val scope = rememberCoroutineScope()

    val currentRoute = navController.currentBackStackEntryAsState()
        .value?.destination?.route

    LaunchedEffect(Unit) {

        try {

            val firebaseUser = FirebaseAuth.getInstance().currentUser

            if (firebaseUser != null) {

                val user = database.userDao()
                    .getByFirebaseUid(firebaseUser.uid)

                if (user != null &&
                    navController.currentDestination?.route ==
                    Destination.Welcome.route
                ) {

                    navController.navigate(Destination.Home.route) {

                        popUpTo(Destination.Welcome.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }

        } catch (e: CancellationException) {

            throw e

        }
    }

    BackHandler(
        enabled = currentRoute == Destination.Home.route ||
                currentRoute == Destination.Welcome.route
    ) {
        Toast.makeText(
            context,
            "Возврат назад невозможен",
            Toast.LENGTH_SHORT
        ).show()
    }

    NavHost(navController, startDestination = Destination.Welcome.route) {
        composable(Destination.Welcome.route) {
            WelcomeScreen(
                { navController.navigate(Destination.Login.route) },
                { navController.navigate(Destination.Register.route) })
        }
        composable(Destination.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Destination.Home.route) {
                        popUpTo(Destination.Welcome.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegister = {
                    navController.navigate(Destination.Register.route)
                }
            )
        }
        composable(Destination.Register.route) {
            RegisterScreen(
                { navController.popBackStack() },
                onRegisterSuccess = {

                    navController.navigate(Destination.Home.route) {

                        popUpTo(Destination.Welcome.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                })
        }

        composable(Destination.Home.route) {
            HomeScreen(
                { navController.navigate(
                        Destination.Booking.createRoute(it)
                    )
                },
                {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Destination.Schedule.route) {
            ScheduleScreen(
                { navController.navigate(
                    Destination.Booking.createRoute(it)
                    )
                },
                {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Destination.Booking.route,
            arguments = listOf(navArgument("trainingId")
            {
                type = NavType.IntType
            }
            )
        ) { entry ->
            BookingScreen(
                entry.arguments?.getInt("trainingId"),
                { navController.popBackStack() },
                {
                    navController.navigate(Destination.Schedule.route) { popUpTo(Destination.Home.route) }
                })
        }

        composable(Destination.SubscriptionCatalog.route) {
            SubscriptionCatalogScreen(
                { navController.navigate(
                        Destination.SubscriptionDetails.createRoute(it)
                    )
                },
                { navController.navigate(it) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Destination.SubscriptionDetails.route,
            arguments = listOf(
                navArgument("subscriptionId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            SubscriptionDetailsScreen(
                subscriptionId = entry.arguments?.getInt("subscriptionId"),
                onBack = {
                    navController.popBackStack()
                },
                onPurchase = { plan ->
                    // Здесь позже будет логика покупки абонемента
                }
            )
        }

       composable(Destination.Chat.route) {
           ChatScreen {
               navController.navigate(it) {
                   launchSingleTop = true
               }
           }
       }

       composable(Destination.Profile.route) {
           ProfileScreen(
               onNavigate = {
                   navController.navigate(it) {
                       launchSingleTop = true
                   }
               },
               onLogout = {
                   scope.launch {

                       FirebaseAuth.getInstance().signOut()

                       clearUserData(database)

                       navController.navigate(Destination.Welcome.route) {
                           popUpTo(navController.graph.id) {
                               inclusive = true
                           }
                           launchSingleTop = true
                       }
                   }
               }
           )
       }

        composable(Destination.PersonalData.route) {
            PersonalDataScreen(
                onNavigate = {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destination.Subscriptions.route) {
            SubscriptionsScreen(
                onNavigate = {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destination.VisitHistory.route) {
            VisitHistoryScreen(
                onNavigate = {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destination.Notifications.route) {
            NotificationsScreen(
                onNavigate = {
                    navController.navigate(it) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}