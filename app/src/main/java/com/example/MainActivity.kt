package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ActiveMode
import com.example.ui.CalculatorViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(
                themeColorInt = viewModel.themeColorInt,
                accentColorInt = viewModel.accentColorInt
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isTabletOrDesktop = configuration.screenWidthDp >= 680
    var showHistorySheet by remember { mutableStateOf(false) }

    BackHandler(enabled = drawerState.isOpen || viewModel.activeMode != ActiveMode.Standard) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.activeMode = ActiveMode.Standard
        }
    }

    val calculatorItems = remember {
        listOf(
            NavigationItemSpec(ActiveMode.Standard, "Standard", Icons.Filled.Calculate),
            NavigationItemSpec(ActiveMode.Scientific, "Scientific", Icons.Filled.Science),
            NavigationItemSpec(ActiveMode.Programmer, "Programmer", Icons.Filled.Terminal),
            NavigationItemSpec(ActiveMode.Graphing, "Graphing", Icons.Filled.Timeline),
            NavigationItemSpec(ActiveMode.DatePicker, "Date Calculation", Icons.Filled.CalendarMonth)
        )
    }

    val converterItems = remember {
        listOf(
            NavigationItemSpec(ActiveMode.Converter, "Currency", Icons.Filled.AttachMoney, "Currency"),
            NavigationItemSpec(ActiveMode.Converter, "Volume", Icons.Filled.Opacity, "Volume"),
            NavigationItemSpec(ActiveMode.Converter, "Length", Icons.Filled.Straighten, "Length"),
            NavigationItemSpec(ActiveMode.Converter, "Weight and mass", Icons.Filled.Scale, "Weight and mass"),
            NavigationItemSpec(ActiveMode.Converter, "Temperature", Icons.Filled.Thermostat, "Temperature"),
            NavigationItemSpec(ActiveMode.Converter, "Energy", Icons.Filled.Bolt, "Energy"),
            NavigationItemSpec(ActiveMode.Converter, "Area", Icons.Filled.AspectRatio, "Area"),
            NavigationItemSpec(ActiveMode.Converter, "Speed", Icons.Filled.Speed, "Speed"),
            NavigationItemSpec(ActiveMode.Converter, "Time", Icons.Filled.AccessTime, "Time"),
            NavigationItemSpec(ActiveMode.Converter, "Power", Icons.Filled.FlashOn, "Power"),
            NavigationItemSpec(ActiveMode.Converter, "Data", Icons.Filled.SdCard, "Data"),
            NavigationItemSpec(ActiveMode.Converter, "Pressure", Icons.Filled.Compress, "Pressure"),
            NavigationItemSpec(ActiveMode.Converter, "Angle", Icons.Filled.ChangeHistory, "Angle")
        )
    }

    val customSolvers = remember {
        listOf(
            NavigationItemSpec(ActiveMode.Age, "Age Tracker", Icons.Filled.Cake),
            NavigationItemSpec(ActiveMode.Financial, "Financial", Icons.Filled.MonetizationOn),
            NavigationItemSpec(ActiveMode.Health, "Health & BMI", Icons.Filled.Favorite),
            NavigationItemSpec(ActiveMode.Geometry, "Geometry", Icons.Filled.Architecture),
            NavigationItemSpec(ActiveMode.Advanced, "Advanced Solver", Icons.Filled.Layers),
            NavigationItemSpec(ActiveMode.WorldSystems, "Science Formulas", Icons.Filled.Biotech)
        )
    }

    val settingsItem = remember {
        NavigationItemSpec(ActiveMode.Settings, "Settings", Icons.Filled.Settings)
    }

    val copyToClipboard: (String) -> Unit = { text ->
        if (text.isNotEmpty()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Calculator Result", text))
            Toast.makeText(context, "Copied: $text", Toast.LENGTH_SHORT).show()
        }
    }

    val shareHistoryText: (String) -> Unit = { logs ->
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, logs)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Export Calculations"))
    }

    val onNavItemSelected: (NavigationItemSpec) -> Unit = { item ->
        viewModel.activeMode = item.mode
        if (item.subCategory != null) {
            viewModel.selectConverterCategory(item.subCategory)
        }
        if (!isTabletOrDesktop) {
            scope.launch { drawerState.close() }
        }
    }

    val appTitle = viewModel.customCalculatorTitle.ifBlank { "Tree Calc" }
    val topTitle = if (viewModel.activeMode == ActiveMode.Converter) {
        "$appTitle • ${viewModel.converterCategory}"
    } else {
        "$appTitle • ${viewModel.activeMode.displayTitle}"
    }

    if (!isTabletOrDesktop) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(280.dp),
                    drawerContainerColor = MaterialTheme.colorScheme.surface
                ) {
                    DrawerHeader(viewModel = viewModel)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    NavigationMenuList(
                        viewModel = viewModel,
                        calculatorItems = calculatorItems,
                        converterItems = converterItems,
                        customSolvers = customSolvers,
                        settingsItem = settingsItem,
                        onSelect = onNavItemSelected,
                        useDrawerItem = true,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            AnimatedContent(
                                targetState = topTitle,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "topbar_title_anim"
                            ) { title ->
                                Text(
                                    text = title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("hamburger_menu_button")
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = "Open Menu")
                            }
                        },
                        actions = {
                            ThemeToggleAction(viewModel = viewModel)
                            CopyAction(viewModel = viewModel, copyToClipboard = copyToClipboard)
                            IconButton(
                                onClick = { showHistorySheet = true },
                                modifier = Modifier.testTag("action_toggle_history")
                            ) {
                                Icon(Icons.Filled.History, contentDescription = "History")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ActiveCalculatorPane(
                        viewModel = viewModel,
                        copyToClipboard = copyToClipboard,
                        shareHistory = shareHistoryText,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (showHistorySheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showHistorySheet = false },
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        HistorySidebarView(
                            viewModel = viewModel,
                            copyToClipboard = copyToClipboard,
                            shareHistory = shareHistoryText,
                            onHistorySelected = { showHistorySheet = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.85f)
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Card(
                modifier = Modifier
                    .width(270.dp)
                    .fillMaxHeight()
                    .padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    DrawerHeader(viewModel = viewModel)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    NavigationMenuList(
                        viewModel = viewModel,
                        calculatorItems = calculatorItems,
                        converterItems = converterItems,
                        customSolvers = customSolvers,
                        settingsItem = settingsItem,
                        onSelect = onNavItemSelected,
                        useDrawerItem = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    )
                    HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Dark Mode", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                        Switch(
                            checked = viewModel.isDarkTheme,
                            onCheckedChange = { viewModel.isDarkTheme = it },
                            modifier = Modifier.testTag("desktop_theme_toggle")
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp, horizontal = 12.dp)
            ) {
                ActiveCalculatorPane(
                    viewModel = viewModel,
                    copyToClipboard = copyToClipboard,
                    shareHistory = shareHistoryText,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun NavigationMenuList(
    viewModel: CalculatorViewModel,
    calculatorItems: List<NavigationItemSpec>,
    converterItems: List<NavigationItemSpec>,
    customSolvers: List<NavigationItemSpec>,
    settingsItem: NavigationItemSpec,
    onSelect: (NavigationItemSpec) -> Unit,
    useDrawerItem: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        item {
            SectionLabel("Calculator")
        }
        items(calculatorItems) { item ->
            val isSelected = viewModel.activeMode == item.mode
            NavMenuItem(item, isSelected, useDrawerItem, onClick = { onSelect(item) })
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp))
            SectionLabel("Converter")
        }
        items(converterItems) { item ->
            val isSelected = viewModel.activeMode == item.mode && viewModel.converterCategory == item.subCategory
            NavMenuItem(item, isSelected, useDrawerItem, onClick = { onSelect(item) })
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp))
            SectionLabel("Tools & Solvers")
        }
        items(customSolvers) { item ->
            val isSelected = viewModel.activeMode == item.mode
            NavMenuItem(item, isSelected, useDrawerItem, onClick = { onSelect(item) })
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp))
            val isSelected = viewModel.activeMode == settingsItem.mode
            NavMenuItem(settingsItem, isSelected, useDrawerItem, onClick = { onSelect(settingsItem) })
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 4.dp)
    )
}

@Composable
private fun NavMenuItem(
    item: NavigationItemSpec,
    isSelected: Boolean,
    useDrawerItem: Boolean,
    onClick: () -> Unit
) {
    val prefix = if (useDrawerItem) "drawer_nav_" else "sidebar_nav_"
    if (useDrawerItem) {
        NavigationDrawerItem(
            icon = {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            },
            label = {
                Text(
                    item.title,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            },
            selected = isSelected,
            onClick = onClick,
            modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("$prefix${item.title.lowercase()}")
        )
    } else {
        SidebarItem(
            item = item,
            isSelected = isSelected,
            onClick = onClick,
            modifier = Modifier.testTag("$prefix${item.title.lowercase()}")
        )
    }
}

@Composable
fun ActiveCalculatorPane(
    viewModel: CalculatorViewModel,
    copyToClipboard: (String) -> Unit,
    shareHistory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isTabletOrDesktop = configuration.screenWidthDp >= 680

    Row(modifier = modifier) {
        Box(
            modifier = Modifier
                .weight(if (isTabletOrDesktop) 1.3f else 1f)
                .fillMaxHeight()
        ) {
            AnimatedContent(
                targetState = viewModel.activeMode,
                transitionSpec = {
                    (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                        slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it / 16 } +
                        scaleIn(initialScale = 0.98f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                        .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                },
                label = "active_mode_transition"
            ) { mode ->
                when (mode) {
                    ActiveMode.Standard -> StandardCalculatorView(viewModel)
                    ActiveMode.Scientific -> ScientificCalculatorView(viewModel)
                    ActiveMode.Programmer -> ProgrammerCalculatorView(viewModel)
                    ActiveMode.Graphing -> GraphingCalculatorView(viewModel)
                    ActiveMode.Age -> AgeCalculatorView(viewModel)
                    ActiveMode.DatePicker -> DateCalculatorView(viewModel)
                    ActiveMode.Converter -> UnitConverterView(viewModel)
                    ActiveMode.Financial -> FinancialCalculatorView(viewModel)
                    ActiveMode.Health -> HealthCalculatorView(viewModel)
                    ActiveMode.Geometry -> GeometryCalculatorView(viewModel)
                    ActiveMode.Advanced -> AdvancedSolverView(viewModel)
                    ActiveMode.WorldSystems -> WorldSystemsView(viewModel)
                    ActiveMode.Settings -> SettingsView(viewModel)
                }
            }
        }

        if (isTabletOrDesktop) {
            HistorySidebarView(
                viewModel = viewModel,
                copyToClipboard = copyToClipboard,
                shareHistory = shareHistory,
                modifier = Modifier
                    .width(310.dp)
                    .fillMaxHeight()
                    .padding(start = 12.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            )
        }
    }
}
