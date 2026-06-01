# TodoApp Learning Curriculum — 50 Micro-Exercises

---

## Phase 1: Exploration & Tracing (Tasks 1–10)

- [ ] **1.** Open `app/src/main/java/com/example/todoapp/MainActivity.kt`. Trace the full startup sequence by adding a `println()` log after each of the three ViewModel creations (`specialTasksVm`, `dailyChoresVm`, `weatherVm`) that prints the ViewModel's class name. Then run the app and find these logs in Android Studio's Logcat.

- [ ] **2.** Open `data/AppDatabase.kt`. Read the `getInstance()` method carefully. Write a comment above the `synchronized(this)` block explaining *in your own words* why the `synchronized` keyword is necessary here — what would go wrong without it on a device with multiple CPU cores?

- [ ] **3.** Open `data/WeatherApi.kt`. Find the `fetchTodayForecast()` function. Add a `println()` that logs the full raw URL string before it is fetched (the `url` variable). Run the app, navigate to the Weather tab, and confirm the URL appears in Logcat with your real coordinates and API key.

- [ ] **4.** Open `data/WeatherApi.kt`. Find `parseForecast()`. Add a `println()` inside the `for` loop that prints the `dtTxt` value and the parsed `hour` label for each of the 16 forecast entries. Run the app and observe in Logcat: notice the entries are spaced 3 hours apart and span roughly 48 hours. Then explain in a comment why the `dt_txt` timestamps are in UTC and what problem would occur if you tried to filter them by local date.

- [ ] **5.** Open `ui/dailychores/DailyChoresViewModel.kt`. Find the `init` block. Add a `println()` inside the `forEach` lambda that prints each `chore.id` and the result of `dao.getCompletion(chore.id, today)`. Add a chore via the app's UI and observe the log output the next time the screen loads.

- [ ] **6.** Open `ui/specialtasks/SpecialTasksViewModel.kt`. Find the `tasks` StateFlow declaration. Trace the data flow: starting from `dao.getAllTasks()`, write a numbered comment chain (step 1, step 2, step 3…) following the data as it passes through `.combine(_filter)`, the `when(f)` block, and finally `.stateIn()`. Do this in comments directly in the file.

- [ ] **7.** Open `ui/weather/WeatherViewModel.kt` and `ui/weather/WeatherScreen.kt` side-by-side. Draw (on paper or in a comment block) the full state machine: list every possible value of `WeatherUiState` and which UI is shown for each one by tracing the `when (val s = state)` block in `WeatherScreen.kt`.

- [ ] **8.** Open `data/Daos.kt`. Find `DailyChoreDao`. For each of the 7 DAO methods, write a one-line comment above it describing *when* in the app's lifecycle that method gets called. Trace back to the ViewModel and Screen files to verify your answers.

- [ ] **9.** Open `data/Entities.kt`. Find the `DailyChore` entity. Notice `startDate` and `endDate` are stored as `Long` (milliseconds). Open `ui/dailychores/DailyChoresViewModel.kt` and find `daysLeft()`. Add a `println()` that logs the raw `endDate`, `System.currentTimeMillis()`, the `diff`, and the final `Int` result. Add a chore and verify all four values are sensible.

- [ ] **10.** Open `Navigation.kt`. Read `MainNavigation()` and then open each of the three Screen files: `DailyChoresScreen.kt`, `SpecialTasksScreen.kt`, `WeatherScreen.kt`. Notice that the outer `Scaffold` wraps the screens in a `Box(Modifier.padding(outerPadding))`. Write a comment at the top of `Navigation.kt` explaining *why* this `Box` wrapper is necessary — what would happen to the FAB and content if `outerPadding` were discarded (hint: trace where the bottom navigation bar's reserved space comes from, and what "behind the nav bar" means visually). Also explain why `contentWindowInsets = WindowInsets(0)` is set on each inner `Scaffold`.

---

## Phase 2: Minor Modifications (Tasks 11–25)

- [ ] **11.** Open `ui/dailychores/DailyChoresScreen.kt`. Find `AddChoreDialog`. The default value for `durationDays` is `"30"`. Change it to `"7"` so new chores default to one week. Then find the `supportingText` label and update its hint text to reflect this new default.

- [ ] **12.** Open `ui/specialtasks/SpecialTasksScreen.kt`. Find the empty-state block (the `"🎯"` emoji section). The text currently says `"No tasks yet!"`. Change the empty-state message to be filter-aware: when the `ACTIVE` filter is selected it should say `"No active tasks!"`, when `COMPLETED` is selected say `"Nothing completed yet!"`, and keep `"No tasks yet!"` for `ALL`. You'll need to pass the `filter` value into this block.

- [ ] **13.** Open `theme/Color.kt`. The `PriorityHigh` color is `0xFFE53935` (red). Change it to a deeper red `0xFFB71C1C`. Then open `ui/specialtasks/SpecialTasksScreen.kt` and verify the `Priority.color()` extension function picks it up automatically — no change needed there.

- [ ] **14.** Open `ui/dailychores/DailyChoresViewModel.kt`. Find `addChore()`. Right now it silently returns if `title.isBlank()`. Change it to also trim the `title` before checking if it's blank — so a title of `"   "` (spaces only) is rejected. Verify this is already done for `description` and match the same pattern.

- [ ] **15.** Open `data/Daos.kt`. Find `SpecialTaskDao.getAllTasks()`. It orders results `DESC` by `createdAt`. Change the query to order by `priority` first (HIGH before MEDIUM before LOW), then by `createdAt DESC` as a tiebreaker. Think about how Room's `@Query` SQL works and what value the `Priority` enum converts to via the TypeConverter in `AppDatabase.kt`.

- [ ] **16.** Open `ui/dailychores/DailyChoresScreen.kt`. Find `ChoreCard`. The days-left badge currently shows `"$daysLeft days left"`. Change it so that when `daysLeft == 1` it shows `"1 day left"` (singular) instead of `"1 days left"`.

- [ ] **17.** Open `ui/weather/WeatherScreen.kt`. Find `WeatherContent`. The refresh `IconButton` size is `28.dp`. Increase it to `36.dp` and increase the inner `Icon` size from `18.dp` to `22.dp`. Visually verify the button is easier to tap.

- [ ] **18.** Open `ui/specialtasks/SpecialTasksScreen.kt`. Find `AddTaskDialog`. The description field has `maxLines = 3`. Change it to `maxLines = 5`. Also add a `supportingText` to the description field that says `"Optional — max 5 lines"`, matching the pattern used in `AddChoreDialog` in `DailyChoresScreen.kt`.

- [ ] **19.** Open `data/AppDatabase.kt`. Find the `Converters` class. The `toPriority()` converter uses `Priority.valueOf(value)`. This will crash if an unknown string is stored (e.g., after a bad migration). Change it to use `Priority.entries.find { it.name == value } ?: Priority.MEDIUM` as a safe fallback.

- [ ] **20.** Open `ui/weather/WeatherScreen.kt`. Find `conditionEmoji()`. Add a new mapping: when `conditionMain` is `"ash"` or `"squall"` return `"🌋"` and `"💨"` respectively (currently they fall into the `"mist"/"fog"` catch-all). Check `conditionBgGradient()` in the same file and add matching gradient entries for these two conditions.

- [ ] **21.** Open `ui/dailychores/DailyChoresScreen.kt`. Find the progress bar section. It currently only shows when `total > 0`. Add a second guard: also hide the progress bar when all active chores are expired (i.e., `total == 0` because every chore is expired). Add a small `Text` below the progress bar that shows `"All done for today! 🎉"` when `done == total && total > 0`.

- [ ] **22.** Open `ui/specialtasks/SpecialTasksViewModel.kt`. Find `addTask()`. Add a character limit: if `title.length > 80`, return early without inserting. Also trim `title` before the length check. Open `ui/specialtasks/SpecialTasksScreen.kt` and update the `AddTaskDialog`'s title `OutlinedTextField` to show a `supportingText` counter like `"${title.length}/80"`.

- [ ] **23.** Open `data/WeatherApi.kt`. Find `parseForecast()`. The city name is built by calling `root.getJSONObject("city")` twice — once for `name` and once for `country`. Refactor this to call `root.getJSONObject("city")` once, store it in a `val cityObj`, and use `cityObj` for both lookups. This is a pure refactor — behavior must not change.

- [ ] **24.** Open `theme/Type.kt`. Find the `bodyLarge` TextStyle. Its `fontSize` is `16.sp`. Change it to `15.sp`. Then open `ui/dailychores/DailyChoresScreen.kt` and `ui/specialtasks/SpecialTasksScreen.kt` and find every place `typography.bodyLarge` is used in those files to understand what UI elements are affected.

- [ ] **25.** Open `ui/weather/WeatherViewModel.kt`. Find `getCurrentLocation()`. It uses `Priority.PRIORITY_BALANCED_POWER_ACCURACY`. Change it to `Priority.PRIORITY_HIGH_ACCURACY`. Then add a comment explaining the trade-off: what does this cost the user versus what do they gain?

---

## Phase 3: New Micro-Features (Tasks 26–40)

- [ ] **26.** Open `data/Entities.kt`. Add a new field `isFavorite: Boolean = false` to the `SpecialTask` entity. Then open `data/AppDatabase.kt` and bump the database `version` from `1` to `2`, and add a `Migration(1, 2)` that runs the SQL `ALTER TABLE special_tasks ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0`. Wire the migration into the `Room.databaseBuilder` call.

- [ ] **27.** Open `data/Daos.kt`. Add a new query method to `SpecialTaskDao`: `getFavoriteTasks(): Flow<List<SpecialTask>>` that returns only tasks where `isFavorite = 1`, ordered by `createdAt DESC`. Follow the exact `@Query` annotation pattern already used in `getAllTasks()`.

- [ ] **28.** Open `ui/specialtasks/SpecialTasksViewModel.kt`. Add a new function `toggleFavorite(task: SpecialTask)` that calls `dao.update(task.copy(isFavorite = !task.isFavorite))` inside a `viewModelScope.launch` block. Follow the exact pattern of `toggleComplete()` directly above it.

- [ ] **29.** Open `ui/specialtasks/SpecialTasksScreen.kt`. In `TaskCard`, add a small `IconButton` with a star icon (`Icons.Default.Star` / `Icons.Outlined.Star`) to the right side of each card. It should show the filled star if `task.isFavorite` is true and the outlined star otherwise. Wire its `onClick` to a new `onToggleFavorite` lambda parameter you add to `TaskCard`.

- [ ] **30.** Open `ui/specialtasks/SpecialTasksViewModel.kt`. Add a new `TaskFilter` value: `FAVORITES`. In the `tasks` StateFlow's `combine` block, add a `TaskFilter.FAVORITES -> list.filter { it.isFavorite }` branch. Then open `SpecialTasksScreen.kt` — the `FilterChip` row uses `TaskFilter.values()` so your new filter will appear automatically. Verify it works.

- [ ] **31.** Open `data/Entities.kt` and `data/Daos.kt`. Add a new field `note: String = ""` to `DailyChore`. Add a migration in `AppDatabase.kt` (version 3). Then open `ui/dailychores/DailyChoresScreen.kt` and add a third optional `OutlinedTextField` for "Note" in `AddChoreDialog`, following the same pattern as the existing description field.

- [ ] **32.** Open `ui/dailychores/DailyChoresScreen.kt`. In `ChoreCard`, find the `Column` that shows `chore.title` and `chore.description`. Add a third `Text` below description that only shows if `chore.note.isNotBlank()`, displaying the note text with `typography.bodyMedium` and `alpha = 0.45f` — slightly more faded than the description at `0.5f`.

- [ ] **33.** Open `ui/dailychores/DailyChoresViewModel.kt`. Add a new computed `StateFlow<Int>` called `streakToday` that emits the count of non-expired chores completed today. You can derive this from `completionsToday` and `chores` using `.combine()`, following the exact pattern of how `chores` and `_completionsToday` are combined in the `init` block.

- [ ] **34.** Open `ui/dailychores/DailyChoresScreen.kt`. In the header section (the `Column` with `"🏠 Daily Chores"`), add a small `Surface` chip below the progress bar that shows `"🔥 $streak completed today"` using the `streakToday` value from the ViewModel. Style it with `containerColor = MaterialTheme.colorScheme.secondaryContainer`.

- [ ] **35.** Open `Navigation.kt`. Add a badge to the "Tasks" `NavigationBarItem` that shows the count of incomplete (active) `SpecialTask`s. You'll need to pass `specialTasksVm` to this scope and collect its `tasks` StateFlow. Use Material3's `BadgedBox` to wrap the icon and display the count when it is greater than zero.

- [ ] **36.** Open `ui/weather/WeatherScreen.kt`. Add a new `@Composable` function `WeatherRefreshButton` that shows a `FloatingActionButton` with `Icons.Default.Refresh`. It should accept an `onClick: () -> Unit` lambda. Then replace the current inline `IconButton` refresh in `WeatherContent`'s city row with this new composable, passing `onRefresh` as the lambda.

- [ ] **37.** Open `data/WeatherModels.kt`. Add a new computed property (extension function) on `HourlyWeather`: `fun HourlyWeather.tempDescription(): String` that returns `"Freezing"` below 0°, `"Cold"` 0–10°, `"Mild"` 10–20°, `"Warm"` 20–30°, and `"Hot"` above 30°. Then open `ui/weather/WeatherScreen.kt` and display this description in `HourlyCard` below the temperature.

- [ ] **38.** Open `ui/specialtasks/SpecialTasksScreen.kt`. Add a sort toggle button (use `Icons.Default.SwapVert`) to the header area next to the `"⭐ Special Tasks"` title. Clicking it should toggle between `createdAt` descending (newest first, the current default from the DAO) and alphabetical by title. Implement the sort entirely in `SpecialTasksViewModel` using a new `MutableStateFlow<SortOrder>` where `SortOrder` is an enum you define in the ViewModel file.

- [ ] **39.** Open `ui/dailychores/DailyChoresScreen.kt`. Right now `ChoreCard`'s swipe-to-delete triggers immediately on swipe. Add a confirmation `AlertDialog` that appears when `dismissState.currentValue == SwipeToDismissBoxValue.EndToStart`, asking "Delete this chore?" with "Delete" and "Cancel" buttons. If the user cancels, reset the dismiss state using `dismissState.reset()`.

- [ ] **40.** Open `data/AppDatabase.kt` and `data/Daos.kt`. Add a new DAO query `getCompletionCountForChore(choreId: Int): Flow<Int>` that returns the total number of completion records ever recorded for a given chore (a lifetime completion count, not just today). Then open `DailyChoresScreen.kt` and display this count as a small badge `"×N"` inside the "Daily" repeat indicator pill in `ChoreCard`.

---

## Phase 4: Debugging, Refactoring & Testing (Tasks 41–50)

- [ ] **41.** Open `ui/dailychores/DailyChoresViewModel.kt`. Find the `init` block. It calls `dao.getCompletion()` inside a `chores.collect` lambda — one DB call per chore, every time the chores list changes. This is an N+1 query problem. Refactor it: add a new DAO query `getCompletionsForDate(date: String): Flow<List<DailyChoreCompletion>>` in `Daos.kt`, then rewrite the `init` block to use a single `combine(chores, completionsForToday)` instead of individual lookups.

- [ ] **42.** Open `ui/weather/WeatherScreen.kt`. Find the two `LaunchedEffect` blocks. Write a unit-testable description of the bug that *existed* before the fix: under what exact sequence of events would `viewModel.load()` have been called twice? Write this as a `// REGRESSION NOTE:` comment above the effects explaining the original bug and why the current order prevents it.

- [ ] **43.** Open `app/src/test/java/com/example/todoapp/ui/main/MainScreenViewModelTest.kt`. Write a real unit test for `DailyChoresViewModel.daysLeft()`. Instantiate the function's logic directly (you don't need a full ViewModel — just copy the formula). Test three cases: a chore expiring in exactly 1 day, a chore already expired (negative diff), and a chore expiring in 0 ms (boundary). Assert the correct `Int` result for each.

- [ ] **44.** Open `data/WeatherApi.kt`. Read `fetchTodayForecast()` carefully and find where HTTP errors are now handled. Trace exactly what happens on a 401 response: which stream is read, how the OWM error JSON is parsed, and what `Exception` message is ultimately thrown. Then open `ui/weather/WeatherViewModel.kt` and trace that exception through the `catch` block into `WeatherUiState.Error`. Write a comment in `WeatherApi.kt` above the error-handling block explaining the full chain in your own words. Then answer: what would the old `URL(url).readText()` approach have shown the user instead, and why?

- [ ] **45.** Open `ui/specialtasks/SpecialTasksScreen.kt`. Find `TaskCard`. The `LaunchedEffect(dismissState.currentValue)` that triggers `onDelete()` runs every time `currentValue` changes — including when the state resets back to `Settled` after a failed swipe. Investigate whether this causes a double-delete bug. Add a `println()` to observe how many times `onDelete()` is actually called during a single swipe gesture and fix it if needed.

- [ ] **46.** Open `ui/dailychores/DailyChoresViewModel.kt`. The `today` property is a `val get() =` that calls `SimpleDateFormat(...).format(Date())` on every access. If the app is open across midnight, `today` will return a new date but any `completionsToday` map entries keyed to the old date will still show as complete. Write a `LaunchedEffect` or coroutine in the ViewModel that detects a date change and calls a new `refreshCompletions()` function to rebuild the map. (Hint: use a `while(true)` loop with `delay()` calculated to the next midnight.)

- [ ] **47.** Open `ui/weather/WeatherViewModel.kt`. The `WeatherViewModel` holds a raw `Context` reference, which can leak the Activity if the ViewModel outlives it. Refactor it to use `applicationContext` defensively: change the constructor parameter type from `Context` to `Application` and update `MainActivity.kt` to pass `application` instead of `applicationContext`. Update `getCurrentLocation()` to use the `Application` instance as the context.

- [ ] **48.** Open `data/Entities.kt` and `data/AppDatabase.kt`. The `DailyChoreCompletion` entity has no cascade delete configured — if you delete a `DailyChore`, its orphaned `DailyChoreCompletion` rows stay in the database forever. Add a `ForeignKey` constraint to `DailyChoreCompletion` referencing `DailyChore` with `onDelete = ForeignKey.CASCADE`. Update the `@Entity` annotation accordingly and bump the DB version with a migration.

- [ ] **49.** Open `ui/dailychores/DailyChoresScreen.kt` and `ui/specialtasks/SpecialTasksScreen.kt`. Both files define nearly identical `SwipeToDismissBox` + red-background + delete-icon patterns in `ChoreCard` and `TaskCard`. Extract this repeated pattern into a shared `@Composable` function `SwipeToDeleteBox(onDelete: () -> Unit, content: @Composable () -> Unit)` in a new file `ui/common/SwipeToDeleteBox.kt`, then replace both usages with it.

- [ ] **50.** Open `data/WeatherApi.kt`. The `fetchTodayForecast()` function mixes two responsibilities: networking (opening the connection, checking the response code, reading the body) and JSON parsing (already in `parseForecast()`). Refactor the networking half into a private function `fetchRaw(lat: Double, lon: Double, apiKey: String): String` that handles only the HTTP call and error checking, returning the raw JSON string. The public `fetchTodayForecast()` should then be a thin orchestrator: call `fetchRaw()`, then pass its result to `parseForecast()`. Verify behavior is identical after the refactor.

---

> **How to use this list:** Work through tasks in order — do not skip phases. Each task should take 20–60 minutes. When you're stuck, read the surrounding code in the named file before searching online. The goal of Phase 1 is to *understand before changing*. By Task 50 you will have touched every layer of the app.
