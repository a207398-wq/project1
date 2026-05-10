package com.example.project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project1.ui.theme.Project1Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ====================== ViewModel（全局共享数据） ======================
data class UserInfo(
    val name: String = "",
    val studentId: String = "",
    val workoutCount: Int = 0,
    val records: List<String> = emptyList()
)

class UserViewModel : ViewModel() {
    private val _userInfo = MutableStateFlow(UserInfo())
    val userInfo: StateFlow<UserInfo> = _userInfo.asStateFlow()

    fun updateName(newName: String) {
        _userInfo.update { it.copy(name = newName) }
    }

    fun updateStudentId(newId: String) {
        _userInfo.update { it.copy(studentId = newId) }
    }

    fun addWorkout() {
        _userInfo.update { it.copy(workoutCount = it.workoutCount + 1) }
    }

    fun addRecord(record: String) {
        _userInfo.update {
            it.copy(records = it.records + record)
        }
    }
}

// ====================== 主Activity ======================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var darkMode by remember { mutableStateOf(false) }

            Project1Theme(darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val userViewModel: UserViewModel = viewModel()

                    Lab4NavigationApp(
                        navController = navController,
                        darkMode = darkMode,
                        onDarkModeToggle = { darkMode = !darkMode },
                        userViewModel = userViewModel
                    )
                }
            }
        }
    }
}

// ====================== 导航（5个页面） ======================
@Composable
fun Lab4NavigationApp(
    navController: NavHostController,
    darkMode: Boolean,
    onDarkModeToggle: () -> Unit,
    userViewModel: UserViewModel
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") },
                    selected = false,
                    onClick = { navController.navigate("home") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") },
                    selected = false,
                    onClick = { navController.navigate("profile") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, null) },
                    label = { Text("Add") },
                    selected = false,
                    onClick = { navController.navigate("add") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                    label = { Text("Records") },
                    selected = false,
                    onClick = { navController.navigate("records") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, null) },
                    label = { Text("Detail") },
                    selected = false,
                    onClick = { navController.navigate("detail") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    darkMode = darkMode,
                    onDarkModeToggle = onDarkModeToggle,
                    userViewModel = userViewModel
                )
            }
            composable("profile") {
                ProfileScreen(userViewModel = userViewModel)
            }
            composable("add") {
                AddRecordScreen(userViewModel = userViewModel)
            }
            composable("records") {
                RecordListScreen(userViewModel = userViewModel)
            }
            composable("detail") {
                DetailScreen(userViewModel = userViewModel)
            }
        }
    }
}

// ====================== 页面1：主页（完整漂亮的原版） ======================
@Composable
fun HomeScreen(
    darkMode: Boolean,
    onDarkModeToggle: () -> Unit,
    userViewModel: UserViewModel
) {
    val userInfo by userViewModel.userInfo.collectAsStateWithLifecycle()
    var nameInput by remember { mutableStateOf(userInfo.name) }
    var idInput by remember { mutableStateOf(userInfo.studentId) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Keep",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (darkMode) "Dark" else "Light")
                    Switch(
                        checked = darkMode,
                        onCheckedChange = { onDarkModeToggle() },
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primary),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    Arrangement.SpaceBetween
                ) {
                    KeepStatsItem("Weekly Workouts", "4 Times")
                    KeepStatsItem("Total Duration", "128 Mins")
                    KeepStatsItem("Calories Burned", "650 kcal")
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Recommended Workouts",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))

            KeepWorkoutCard(
                title = "7 Min Fat Burn",
                desc = "Beginner · Full Body · 120kcal",
                expandText = "✅ Warm up: 2 min\n✅ Training: 5 min\n✅ Cool down: 1 min"
            )
            Spacer(Modifier.height(12.dp))

            KeepWorkoutCard(
                title = "Abs Training",
                desc = "Beginner · Core · 80kcal",
                expandText = "✅ Crunches: 15\n✅ Plank: 30s\n✅ Leg raises: 12"
            )

            Spacer(Modifier.height(30.dp))

            KeepWorkoutCard(
                title = "Post-Workout Stretch",
                desc = "All Levels · Flexibility · 30kcal",
                expandText = "✅ Hamstring stretch\n✅ Quad stretch\n✅ Shoulder relax"
            )
            Spacer(Modifier.height(12.dp))

            KeepWorkoutCard(
                title = "Leg Day Workout",
                desc = "Intermediate · Lower Body · 150kcal",
                expandText = "✅ Squats: 20\n✅ Lunges: 16/leg\n✅ Calf raises: 30"
            )
            Spacer(Modifier.height(12.dp))

            KeepWorkoutCard(
                title = "Cardio Blast",
                desc = "All Levels · Cardio · 110kcal",
                expandText = "✅ Jumping jacks\n✅ High knees\n✅ Butt kicks"
            )

            Spacer(Modifier.height(30.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Enter your name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = idInput,
                onValueChange = { idInput = it },
                label = { Text("Enter your Student ID") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    userViewModel.updateName(nameInput)
                    userViewModel.updateStudentId(idInput)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Name & Student ID")
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Welcome, ${userInfo.name} Let's go!",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ====================== 页面2：个人资料 ======================
@Composable
fun ProfileScreen(userViewModel: UserViewModel) {
    val userInfo by userViewModel.userInfo.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("My Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))
        Text("Name: ${userInfo.name}", fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))
        Text("ID: ${userInfo.studentId}", fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))
        Text("Workouts: ${userInfo.workoutCount}", fontSize = 20.sp)
        Spacer(Modifier.height(32.dp))
        Button(onClick = { userViewModel.addWorkout() }) {
            Text("Add Workout Count")
        }
    }
}

// ====================== 页面3：添加记录 ======================
@Composable
fun AddRecordScreen(userViewModel: UserViewModel) {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Add Record", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Enter e.g. Running 30min") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (input.isNotBlank()) {
                    userViewModel.addRecord(input)
                    input = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Record")
        }
    }
}

// ====================== 页面4：记录列表 ======================
@Composable
fun RecordListScreen(userViewModel: UserViewModel) {
    val userInfo by userViewModel.userInfo.collectAsStateWithLifecycle()
    val records = userInfo.records

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            "My Records",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        if (records.isEmpty()) {
            Text("No records yet. Go to Add page to create one!")
        } else {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                records.forEachIndexed { index, s ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "${index + 1}. $s",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// ====================== 页面5：详情页 ======================
@Composable
fun DetailScreen(userViewModel: UserViewModel) {
    val userInfo by userViewModel.userInfo.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Workout Detail", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))
        Text("User: ${userInfo.name}", fontSize = 20.sp)
        Spacer(Modifier.height(16.dp))
        Text("Total Workouts: ${userInfo.workoutCount}", fontSize = 20.sp)
        Spacer(Modifier.height(16.dp))
        Text("Total Records: ${userInfo.records.size}", fontSize = 20.sp)
    }
}

// ====================== 复用UI组件 ======================
@Composable
fun KeepStatsItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
fun KeepWorkoutCard(
    title: String,
    desc: String,
    expandText: String
) {
    var expand by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { expand = !expand }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)

                if (expand) {
                    Spacer(Modifier.height(6.dp))
                    Text(expandText, style = MaterialTheme.typography.bodySmall)
                }
            }
            FilledTonalButton(onClick = {}) {
                Text("Start")
            }
        }
    }
}
