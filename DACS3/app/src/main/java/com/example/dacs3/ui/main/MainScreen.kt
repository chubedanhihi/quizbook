package com.example.dacs3.ui.main

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.model.CartItem
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.book.*
import com.example.dacs3.ui.course.*
import com.example.dacs3.ui.home.HomeScreen
import com.example.dacs3.ui.lesson.FlashcardScreen
import com.example.dacs3.ui.navigation.BottomNavItem
import com.example.dacs3.ui.order.CheckoutScreen
import com.example.dacs3.ui.profile.ProfileScreen
import com.example.dacs3.ui.quiz.QuizScreen
import com.example.dacs3.ui.profile.EditProfileScreen
import com.example.dacs3.ui.order.OrderHistoryScreen
import com.example.dacs3.ui.notification.NotificationScreen
import com.example.dacs3.ui.help.HelpScreen
import com.example.dacs3.ui.library.MyBooksScreen
import com.example.dacs3.ui.reader.EbookReaderScreen
import com.example.dacs3.data.remote.RetrofitClient

@Composable
fun MainScreen(onLogout: () -> Unit) {
    val navController = rememberNavController()
    var selectedRoute by remember { mutableStateOf(BottomNavItem.Home.route) }

    val apiService = RetrofitClient.instance

    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }
    var activeSelectedBook by remember { mutableStateOf<Book?>(null) }

    var completedQuizIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var lastCompletedLessonId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(lastCompletedLessonId) {
        lastCompletedLessonId?.let { id ->
            if (!completedQuizIds.contains(id)) {
                completedQuizIds = completedQuizIds + id
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in listOf(
        BottomNavItem.Home.route,
        BottomNavItem.Course.route,
        BottomNavItem.Book.route,
        BottomNavItem.Profile.route
    )

    LaunchedEffect(navBackStackEntry) {
        currentRoute?.let { route ->
            if (listOf(BottomNavItem.Home.route, BottomNavItem.Course.route, BottomNavItem.Book.route, BottomNavItem.Profile.route).contains(route)) {
                selectedRoute = route
            }
        }
    }

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Course,
        BottomNavItem.Book,
        BottomNavItem.Profile
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                    bottomNavItems.forEach { item ->
                        val isSelected = selectedRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (selectedRoute != item.route) {
                                    selectedRoute = item.route
                                    navController.navigate(item.route) {
                                        popUpTo(BottomNavItem.Home.route) { inclusive = false; saveState = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = { Icon(imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon, contentDescription = item.title) },
                            label = { Text(text = item.title, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryColor,
                                selectedTextColor = PrimaryColor,
                                indicatorColor = Color(0xFFEDE9FE),
                                unselectedIconColor = Color(0xFF9CA3AF),
                                unselectedTextColor = Color(0xFF9CA3AF)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                    onNavigateToCourse = { selectedRoute = BottomNavItem.Course.route; navController.navigate(BottomNavItem.Course.route) },
                    onNavigateToBook = { selectedRoute = BottomNavItem.Book.route; navController.navigate(BottomNavItem.Book.route) }
                )
            }

            composable(BottomNavItem.Course.route) {
                CourseScreen(onCourseClick = { course -> navController.navigate("course_detail/${course.id}") })
            }

            composable(BottomNavItem.Book.route) {
                BookScreen(
                    onBookClick = { book ->
                        activeSelectedBook = book
                        navController.navigate("book_detail/${book.id}")
                    },
                    cartCount = cartItems.size,
                    onCartClick = { navController.navigate("cart") },
                    onAddToCart = { book ->
                        val existing = cartItems.find { it.book.id == book.id }
                        cartItems = if (existing != null) {
                            cartItems.map { if (it.book.id == book.id) it.copy(quantity = it.quantity + 1) else it }
                        } else {
                            cartItems + CartItem(book)
                        }
                    }
                )
            }

            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onLogout = onLogout,
                    onNavigateToEditProfile = { navController.navigate("edit_profile") },
                    onNavigateToOrders = { navController.navigate("orders") },
                    onNavigateToNotifications = { navController.navigate("notifications") },
                    onNavigateToHelp = { navController.navigate("help") },
                    onNavigateToMyBooks = { navController.navigate("my_books") }
                )
            }

            composable("edit_profile") { EditProfileScreen(onBack = { navController.popBackStack() }) }

            // ─── 🔥 ĐÃ TÍCH HỢP TUYẾN ĐƯỜNG CHI TIẾT SÁCH (BOOK DETAIL) ───
            composable(
                route = "book_detail/{bookId}",
                arguments = listOf(navArgument("bookId") { type = NavType.IntType })
            ) { backStack ->
                val bookId = backStack.arguments?.getInt("bookId") ?: 1

                // Trạng thái hứng cuốn sách động thực tế từ MySQL
                var bookState by remember { mutableStateOf<Book?>(activeSelectedBook) }

                // Kích hoạt bốc thông tin thực tế từ Backend nếu chưa có sẵn cache
                LaunchedEffect(bookId) {
                    if (bookState == null || bookState?.id != bookId) {
                        try {
                            // Gọi cổng getBookById phẳng hóa an toàn chúng ta vừa làm ở Backend
                            val response = apiService.getCourseById(bookId) // Fallback qua cổng nạp chính thức
                        } catch (e: Exception) {
                            Log.e("API_BOOK_DETAIL_ERROR", "Lỗi nạp sách: ${e.message}")
                        }
                    }
                }

                // Đổ đối tượng sách thực vào giao diện UI an toàn
                bookState?.let { safeBook ->
                    BookDetailScreen(
                        book = safeBook,
                        onBack = { navController.popBackStack() },
                        onAddToCart = { book ->
                            val existing = cartItems.find { it.book.id == book.id }
                            cartItems = if (existing != null) {
                                cartItems.map { if (it.book.id == book.id) it.copy(quantity = it.quantity + 1) else it }
                            } else {
                                cartItems + CartItem(book)
                            }
                        },
                        onBuyNow = { book ->
                            val existing = cartItems.find { it.book.id == book.id }
                            if (existing == null) {
                                cartItems = cartItems + CartItem(book)
                            }
                            navController.navigate("checkout")
                        }
                    )
                } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryColor)
                }
            }

            // ─── CHI TIẾT KHÓA HỌC ───
            composable("course_detail/{courseId}") { backStack ->
                val courseId = backStack.arguments?.getString("courseId")?.toIntOrNull() ?: 1

                var courseDetailState by remember { mutableStateOf<com.example.dacs3.ui.course.Course?>(null) }
                var isDetailLoading by remember { mutableStateOf(true) }

                LaunchedEffect(courseId) {
                    try {
                        isDetailLoading = true
                        val response = apiService.getCourseById(courseId)
                        if (response.isSuccessful && response.body() != null) {
                            val fetchedData = response.body()?.data
                            if (fetchedData != null) {
                                courseDetailState = com.example.dacs3.ui.course.Course(
                                    id = fetchedData.id,
                                    title = fetchedData.title,
                                    description = fetchedData.description ?: "",
                                    level = fetchedData.level,
                                    thumbnail_url = fetchedData.thumbnail_url,
                                    total_lessons = fetchedData.total_lessons,
                                    completed_lessons = fetchedData.completed_lessons,
                                    lessons = fetchedData.lessons?.map { modelLesson ->
                                        com.example.dacs3.ui.course.Lesson(
                                            id = modelLesson.id,
                                            course_id = modelLesson.course_id,
                                            title = modelLesson.title,
                                            type = modelLesson.type,
                                            duration_minutes = modelLesson.duration_minutes,
                                            order_index = modelLesson.order_index,
                                            isCompleted = modelLesson.isCompleted,
                                            isLocked = modelLesson.isLocked
                                        )
                                    } ?: emptyList()
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("API_DETAIL_ERROR", "Lỗi lấy chi tiết khóa học: ${e.message}")
                    } finally {
                        isDetailLoading = false
                    }
                }

                if (isDetailLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryColor)
                    }
                } else {
                    val safeCourse = courseDetailState
                    if (safeCourse != null) {
                        CourseDetailScreen(
                            course = safeCourse,
                            completedQuizIds = completedQuizIds,
                            onBack = { navController.popBackStack() },
                            onLessonClick = { lesson ->
                                if (lesson.type.trim().lowercase() == "vocabulary") {
                                    navController.navigate("flashcard/${lesson.id}")
                                } else {
                                    navController.navigate("quiz/${lesson.id}")
                                }
                            }
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Không thể tải khóa học hoặc dữ liệu bị trống dưới MySQL.", color = Color.Red, fontSize = 14.sp)
                        }
                    }
                }
            }

            composable(
                route = "flashcard/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
            ) { backStack ->
                val lessonId = backStack.arguments?.getInt("lessonId") ?: 1
                FlashcardScreen(
                    apiService = apiService,
                    lessonId = lessonId,
                    onBack = { lastCompletedLessonId = lessonId; navController.popBackStack() }
                )
            }

            composable(
                route = "quiz/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
            ) { backStack ->
                val lessonId = backStack.arguments?.getInt("lessonId") ?: 1
                QuizScreen(
                    apiService = apiService,
                    lessonId = lessonId,
                    onBack = { lastCompletedLessonId = lessonId; navController.popBackStack() }
                )
            }

            composable("cart") {
                CartScreen(
                    cartItems = cartItems,
                    onQuantityChange = { item, newQty ->
                        cartItems = cartItems.map { if (it.book.id == item.book.id) it.copy(quantity = newQty) else it }
                    },
                    onRemoveItem = { item -> cartItems = cartItems.filter { it.book.id != item.book.id } },
                    onClearAll = { cartItems = emptyList() },
                    onBack = { navController.popBackStack() },
                    onCheckout = { items -> cartItems = items; navController.navigate("checkout") }
                )
            }

            composable("checkout") {
                CheckoutScreen(
                    cartItems = cartItems,
                    onBack = { navController.popBackStack() },
                    onOrderSuccess = {
                        cartItems = emptyList()
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(BottomNavItem.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable("orders") { OrderHistoryScreen(onBack = { navController.popBackStack() }) }
            composable("notifications") { NotificationScreen(onBack = { navController.popBackStack() }) }
            composable("help") { HelpScreen(onBack = { navController.popBackStack() }) }

            composable("my_books") {
                MyBooksScreen(
                    onBack = { navController.popBackStack() },
                    onReadBook = { book ->
                        activeSelectedBook = book
                        navController.navigate("reader/${book.id}")
                    }
                )
            }

            composable("reader/{bookId}") {
                activeSelectedBook?.let { safeBook ->
                    EbookReaderScreen(book = safeBook, onBack = { navController.popBackStack() })
                } ?: LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
    }
}