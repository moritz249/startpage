import XCTest

/// Walks through the app as a person would and takes the screenshots for the App Store on the way.
/// Every test starts with its own empty data (see Demo.swift). Sync is only opened, never turned on: no test
/// talks to the real server.
final class MonoUITests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() { continueAfterFailure = false }

    private func launch(demo: Bool = false, language: String = "en", dark: Bool = false, theme: String = "papier", textSize: String? = nil, simple: Bool = false, welcomed: Bool = true, liveTimer: Bool = false, tour: Int = 3, timer: Bool = true, newTask: Bool = false, extra: [String] = []) {
        app.launchArguments = ["-uitest", "-AppleLanguages", "(\(language))", "-AppleLocale", language == "de" ? "de_DE" : "en_US",
                               "-theme", theme, "-mode", dark ? "dark" : "light", "-timerOn", timer ? "YES" : "NO", "-liveTimer", liveTimer ? "YES" : "NO", "-taskScale", "1", "-routinesOn", "YES", "-runTimer", "YES", "-runNext", "NO", "-runScale", "1", "-rowNotes", "YES", "-rowDue", "YES", "-startNote", "YES", "-startDue", "YES", "-startDone", "YES",
                               "-simple", simple ? "YES" : "NO", "-welcomed", welcomed ? "YES" : "NO", "-focusExplained", "NO", "-upNext", "YES",
                               "-somedayOn", "YES", "-somedayOpen", "YES", "-simpleLater", "NO", "-simpleDone", "YES", "-simpleOnTop", "NO",
                               "-emoji", "NO", "-iconsOff", "NO", "-shapes", "NO", "-noteFolded", "NO", "-wallpaperSpeed", "1", "-wallpaperStrength", "1", "-tour", "\(tour)"]
        if demo { app.launchArguments.append("-demo") }
        if newTask { app.launchArguments.append("-newTask") }
        app.launchArguments += extra
        if let textSize { app.launchArguments += ["-UIPreferredContentSizeCategoryName", textSize] }
        app.launch()
    }

    private func shot(_ name: String) {
        let picture = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        picture.name = name
        picture.lifetime = .keepAlways
        add(picture)
    }

    /// 0 Start, 1 Board, 2 Routines, 3 Settings
    private func tab(_ index: Int) { app.tabBars.buttons.element(boundBy: index).tap() }

    private func any(_ id: String) -> XCUIElement { app.descendants(matching: .any)[id].firstMatch }

    private func anyLabel(containing text: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@", text)).firstMatch
    }

    /// Rows further down in a list only exist once they are scrolled into view.
    private func scroll(to element: XCUIElement) {
        for _ in 1...8 where !(element.exists && element.isHittable) { app.swipeUp() }
    }

    /// The middle of a switch’s row does nothing, only the switch itself on the right.
    private func flip(_ id: String) { app.switches[id].coordinate(withNormalizedOffset: CGVector(dx: 0.93, dy: 0.5)).tap() }

    func testFirstTaskUntilDone() {
        launch()
        app.buttons["newTask"].tap()
        let field = app.descendants(matching: .any)["newTaskText"].firstMatch
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.tap()   // a slow Mac may not have focused it yet
        field.typeText("Write letter")
        app.buttons["addAsFocus"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["focusTask"].label.contains("Write letter"))

        // the same text again is refused
        app.buttons["newTask"].tap()
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.tap()   // a slow Mac may not have focused it yet
        field.typeText("Write letter")
        app.buttons["addToNext"].tap()
        XCTAssertTrue(app.staticTexts["“Write letter” is already in Now."].waitForExistence(timeout: 3))
        discard()

        // timer: start, pause
        app.buttons["startTimer"].tap()
        let toggle = app.buttons["toggleTimer"]
        XCTAssertTrue(toggle.waitForExistence(timeout: 3))
        XCTAssertEqual(toggle.label, "Pause")
        toggle.tap()
        XCTAssertEqual(toggle.label, "Resume")
        shot("check-paused")

        // done, undo, done again
        app.buttons["done"].tap()
        app.buttons["undo"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        app.buttons["done"].tap()
        XCTAssertTrue(app.staticTexts["Nothing to do right now."].waitForExistence(timeout: 6))
        tab(1)
        app.buttons["doneList"].tap()
        XCTAssertTrue(app.staticTexts["Write letter"].waitForExistence(timeout: 5))
    }

    /// Cancel asks first, because something was typed.
    private func discard() {
        app.buttons["Cancel"].firstMatch.tap()
        XCTAssertTrue(app.buttons["Discard"].waitForExistence(timeout: 5))
        shot("check-discard")
        app.buttons["Discard"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["Discard"])
        waitForExpectations(timeout: 5)
    }

    /// Undo is still there when the notice is gone, but not once something else was changed.
    func testUndoLater() {
        launch(demo: true)
        let task = app.buttons["focusTask"].label
        app.buttons["done"].tap()
        XCTAssertTrue(app.buttons["undo"].waitForExistence(timeout: 5))
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["undo"])
        waitForExpectations(timeout: 15)
        app.buttons["startMenu"].tap()
        XCTAssertTrue(app.buttons["undoLast"].waitForExistence(timeout: 5))
        shot("check-undo-menu")
        app.buttons["undoLast"].tap()
        expectation(for: NSPredicate(format: "label == %@", task), evaluatedWith: app.buttons["focusTask"])
        waitForExpectations(timeout: 5)
        app.buttons["startMenu"].tap()
        XCTAssertTrue(any("Focus timer").waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["undoLast"].exists)
    }

    /// Cancel leaves the task as it was, also what isn't text. Pulled down, a new task with text stays open.
    func testCancelWhileEditing() {
        launch(demo: true)
        let task = app.buttons["focusTask"].label
        app.buttons["focusTask"].tap()
        XCTAssertTrue(app.buttons["dueRemove"].waitForExistence(timeout: 5))
        app.buttons["dueRemove"].tap()
        discard()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertEqual(app.buttons["focusTask"].label, task)

        app.buttons["newTask"].tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        any("newTaskText").tap()
        any("newTaskText").typeText("Half a thought")
        app.navigationBars["New task"].swipeDown()
        sleep(1)
        XCTAssertTrue(any("newTaskText").exists)
        discard()
    }

    /// As Siri or the app icon start it: the timer was off, now it runs.
    func testStartFocusFromOutside() {
        launch(demo: true, timer: false, extra: ["-startFocus"])
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 10))
        XCTAssertEqual(app.buttons["toggleTimer"].label, "Pause")
        app.buttons["startMenu"].tap()
        XCTAssertTrue(app.buttons["Skip to break"].waitForExistence(timeout: 5))
        shot("check-start-menu-running")
        app.buttons["Reset timer"].tap()
        XCTAssertTrue(app.buttons["startTimer"].waitForExistence(timeout: 5))
    }

    /// The app icon held down offers the same two.
    func testQuickActions() {
        launch(demo: true, timer: false)
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 10))
        XCUIDevice.shared.press(.home)
        let springboard = XCUIApplication(bundleIdentifier: "com.apple.springboard")
        let icon = springboard.icons["Mono"].firstMatch
        XCTAssertTrue(icon.waitForExistence(timeout: 10))
        for _ in 1...4 where !icon.isHittable { springboard.swipeLeft() }
        icon.press(forDuration: 1.5)
        XCTAssertTrue(springboard.buttons["New task"].waitForExistence(timeout: 5))
        shot("check-quick-actions")
        springboard.buttons["Start focus"].tap()
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 10))
    }

    func testEditingATask() {
        launch(demo: true)
        app.buttons["focusTask"].tap()
        let name = app.descendants(matching: .any)["taskName"].firstMatch
        XCTAssertTrue(name.waitForExistence(timeout: 5))
        name.tap()
        name.typeText(" today")
        app.buttons["saveTask"].tap()
        let focus = app.buttons["focusTask"]
        let renamed = NSPredicate(format: "label CONTAINS 'today'")
        expectation(for: renamed, evaluatedWith: focus)
        waitForExpectations(timeout: 5)
    }

    /// “Dentist tomorrow 3pm”: the date leaves the text and becomes the due date.
    func testDateInTheText() {
        launch()
        app.buttons["newTask"].tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        any("newTaskText").tap()
        any("newTaskText").typeText("Dentist tomorrow 3pm")
        XCTAssertTrue(app.buttons["foundDate"].waitForExistence(timeout: 3))
        shot("check-found-date")
        app.buttons["addAsFocus"].tap()
        let focus = app.buttons["focusTask"]
        XCTAssertTrue(focus.waitForExistence(timeout: 5))
        XCTAssertTrue(focus.label.contains("Dentist"))
        XCTAssertFalse(focus.label.contains("3pm"))
        XCTAssertTrue(focus.label.contains("Due: Tomorrow, 3:00"), focus.label)

        // icon, and the date removed again
        focus.tap()
        scroll(to: app.buttons["iconRow"])
        app.buttons["iconRow"].tap()
        XCTAssertTrue(app.buttons["icon-bed"].waitForExistence(timeout: 5) || app.searchFields.firstMatch.exists)
        app.searchFields.firstMatch.tap()
        app.searchFields.firstMatch.typeText("phone")
        XCTAssertTrue(app.buttons["icon-phone"].waitForExistence(timeout: 3))
        shot("check-icons")
        app.buttons["icon-phone"].tap()
        XCTAssertTrue(app.buttons["dueRemove"].waitForExistence(timeout: 5))
        shot("check-due")
        app.buttons["dueRemove"].tap()
        XCTAssertTrue(app.buttons["duePick"].waitForExistence(timeout: 3))
        XCTAssertFalse(app.buttons["due-1"].isSelected)
        // one tap for a usual day, a calendar for the others
        app.buttons["due-7"].tap()
        XCTAssertTrue(app.buttons["due-7"].isSelected)
        app.buttons["duePick"].tap()
        XCTAssertTrue(any("dueDay").waitForExistence(timeout: 3))
        shot("check-due-calendar")
        scroll(to: app.buttons["dueRemove"])
        app.buttons["dueRemove"].tap()
        app.buttons["saveTask"].tap()
        XCTAssertTrue(focus.waitForExistence(timeout: 5))
        XCTAssertFalse(anyLabel(containing: "Due: Tomorrow").exists)
    }

    /// A routine of one's own: create it, run it, skip a step and do it afterwards.
    func testOwnRoutine() {
        launch()
        tab(2)
        shot("check-routines-first")
        app.buttons["newRoutine"].tap()
        XCTAssertTrue(app.buttons["emptyRoutine"].waitForExistence(timeout: 5))
        app.buttons["emptyRoutine"].tap()
        XCTAssertTrue(any("routineName").waitForExistence(timeout: 5))
        any("routineName").tap()
        any("routineName").typeText("Evening")
        any("addStep").tap()
        any("addStep").typeText("Water plants\n")
        any("addStep").typeText("Stretch\n")
        app.buttons["closeKeyboard"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["closeKeyboard"])
        waitForExpectations(timeout: 5)
        shot("check-routine-editor")
        scroll(to: anyLabel(containing: "Stretch"))
        app.buttons["Stretch"].tap()
        XCTAssertTrue(app.pickerWheels.firstMatch.waitForExistence(timeout: 5), "Minutes are a wheel")
        shot("check-step")
        app.buttons["Cancel"].tap()
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertTrue(anyLabel(containing: "Evening").waitForExistence(timeout: 5))
        XCTAssertTrue(anyLabel(containing: "2 steps").exists)

        app.buttons["startRoutine"].tap()
        let step = any("runText")
        XCTAssertTrue(step.waitForExistence(timeout: 5))
        XCTAssertEqual(step.label, "Water plants")
        XCTAssertFalse(app.buttons["stepBack"].isEnabled)
        sleep(1)   // a second tap within 0.6 s doesn't count
        app.buttons["skipStep"].tap()
        expectation(for: NSPredicate(format: "label == 'Stretch'"), evaluatedWith: step)
        waitForExpectations(timeout: 5)
        app.buttons["stepBack"].tap()
        expectation(for: NSPredicate(format: "label == 'Water plants'"), evaluatedWith: step)
        waitForExpectations(timeout: 5)
        sleep(1)
        app.buttons["skipStep"].tap()
        expectation(for: NSPredicate(format: "label == 'Stretch'"), evaluatedWith: step)
        waitForExpectations(timeout: 5)
        sleep(1)
        app.buttons["stepDone"].tap()
        XCTAssertTrue(any("runDone").waitForExistence(timeout: 5))
        shot("check-routine-done")
        app.buttons["Do skipped step"].tap()
        XCTAssertTrue(step.waitForExistence(timeout: 5))
        XCTAssertEqual(step.label, "Water plants")
        sleep(1)
        app.buttons["stepDone"].tap()
        XCTAssertTrue(app.buttons["closeRun"].waitForExistence(timeout: 5))
        app.buttons["closeRun"].tap()
        XCTAssertTrue(app.buttons["newTask"].waitForExistence(timeout: 5))
        tab(2)
        XCTAssertTrue(anyLabel(containing: "done today").waitForExistence(timeout: 5))
    }

    /// A step with a timer: pause, look at the board meanwhile, end it and resume.
    func testRoutineWithTimer() {
        launch(demo: true)
        tab(2)
        app.buttons["startRoutine"].firstMatch.tap()
        let clock = app.buttons["pauseStep"]
        XCTAssertTrue(clock.waitForExistence(timeout: 5))
        XCTAssertFalse(app.tabBars.firstMatch.exists, "Only the step is there")
        shot("check-run")
        clock.tap()
        XCTAssertEqual(clock.label, "Resume")
        // the arrow and pulling down both lead to the board, where a task can be added; the routine stays as it is
        app.buttons["leaveRun"].tap()
        XCTAssertTrue(app.buttons["runBar"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.tabBars.buttons.element(boundBy: 1).isSelected)
        app.buttons["runBar"].tap()
        XCTAssertTrue(clock.waitForExistence(timeout: 5))
        app.swipeDown()
        XCTAssertTrue(app.buttons["runBar"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.tabBars.buttons.element(boundBy: 1).isSelected)
        XCTAssertTrue(app.buttons["newTaskBoard"].isHittable)
        shot("check-run-bar")
        app.buttons["runBar"].tap()
        XCTAssertTrue(clock.waitForExistence(timeout: 5))
        XCTAssertEqual(clock.label, "Resume", "Pulling down doesn't touch the timer")

        // the timer and what comes next can be chosen right here
        XCTAssertTrue(app.buttons["runMore"].waitForExistence(timeout: 5))
        app.buttons["runMore"].tap()
        XCTAssertTrue(app.switches["runTimer"].waitForExistence(timeout: 5))
        flip("runTimer")
        flip("runNext")
        shot("check-run-options")
        app.buttons["runSheetDone"].tap()
        XCTAssertTrue(anyLabel(containing: "Then: ").waitForExistence(timeout: 5))
        XCTAssertFalse(clock.exists)
        shot("check-run-without-timer")
        app.buttons["runMore"].tap()
        XCTAssertTrue(app.switches["runTimer"].waitForExistence(timeout: 5))
        flip("runTimer")
        scroll(to: app.buttons["endRun"])
        app.buttons["endRun"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        app.buttons["undo"].tap()
        XCTAssertTrue(clock.waitForExistence(timeout: 5))
    }

    /// Add a theme from the store, remove it, and look at one without choosing it.
    func testThemeStore() {
        launch(demo: true)
        tab(3)
        app.buttons["appearance"].tap()
        scroll(to: app.buttons["themeStore"])
        shot("check-appearance")
        app.buttons["themeStore"].tap()
        let revue = app.buttons["get-revue"]
        XCTAssertTrue(revue.waitForExistence(timeout: 5))
        if revue.isSelected { revue.tap() }   // left from an earlier run
        shot("check-theme-store")
        app.buttons["try-revue"].tap()
        XCTAssertTrue(app.buttons["tryAdd"].waitForExistence(timeout: 5))
        sleep(1)
        shot("check-try-theme")
        app.buttons["Dark"].tap()
        sleep(1)
        shot("check-try-theme-dark")
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertTrue(revue.waitForExistence(timeout: 5))
        XCTAssertFalse(revue.isSelected, "Looking at a theme doesn't add it")
        app.buttons["try-revue"].tap()
        XCTAssertTrue(app.buttons["tryAdd"].waitForExistence(timeout: 5))
        app.buttons["tryAdd"].tap()
        XCTAssertTrue(revue.waitForExistence(timeout: 5))
        XCTAssertTrue(revue.isSelected)
        sleep(1)
        shot("check-theme-store-added")
        revue.tap()
        XCTAssertFalse(revue.isSelected)
    }

    func testOwnTheme() {
        launch(demo: true, theme: "nord")
        tab(3)
        app.buttons["appearance"].tap()
        scroll(to: app.buttons["newTheme"])
        app.buttons["newTheme"].tap()
        scroll(to: app.buttons["editTheme"])   // below the themes, so it may only exist once it is in view
        XCTAssertTrue(app.buttons["editTheme"].waitForExistence(timeout: 5))
        shot("check-own-theme")
        app.buttons["editTheme"].tap()
        let name = any("themeName")
        XCTAssertTrue(name.waitForExistence(timeout: 5))
        name.tap()
        name.typeText(" blue")
        shot("check-theme-editor")
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertTrue(anyLabel(containing: "blue").waitForExistence(timeout: 5))
    }

    /// The very first start: welcome, the simple list, and from there to the full Mono.
    func testWelcomeAndSimpleList() {
        launch(simple: true, welcomed: false)
        XCTAssertTrue(app.buttons["welcomeGo"].waitForExistence(timeout: 5))
        shot("check-welcome")
        app.buttons["welcomeGo"].tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        any("newTaskText").tap()
        any("newTaskText").typeText("Buy milk")
        XCTAssertFalse(app.buttons["addAsFocus"].exists)
        app.buttons["addToNext"].tap()
        XCTAssertTrue(app.buttons["Buy milk"].waitForExistence(timeout: 5))
        app.buttons["newTask"].tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        any("newTaskText").tap()
        any("newTaskText").typeText("Read book")
        app.buttons["addToNext"].tap()
        XCTAssertTrue(app.buttons["Read book"].waitForExistence(timeout: 5))
        XCTAssertTrue(isInOrder("Buy milk", "Read book"))

        // up and down without dragging
        app.buttons["More for Read book"].tap()
        app.buttons["Move up"].tap()
        expectation(for: NSPredicate { _, _ in self.isInOrder("Read book", "Buy milk") }, evaluatedWith: nil)
        waitForExpectations(timeout: 5)
        shot("check-simple")

        // done, and the Done list emptied and brought back
        app.buttons["Complete Buy milk"].tap()
        XCTAssertTrue(app.buttons["doneList"].waitForExistence(timeout: 5))
        app.buttons["doneList"].tap()
        XCTAssertTrue(app.staticTexts["Buy milk"].waitForExistence(timeout: 5))
        app.buttons["doneMore"].tap()
        app.buttons["Clear the list"].tap()
        XCTAssertTrue(app.staticTexts["Completed tasks land here."].waitForExistence(timeout: 5))
        app.buttons["undo"].tap()
        XCTAssertTrue(app.staticTexts["Buy milk"].waitForExistence(timeout: 5))
    }

    /// Changing the mode: the explanation comes once, then Start and the board are there.
    func testFromSimpleToFocus() {
        launch(demo: true, simple: true, tour: 0, timer: false)
        app.buttons["listMenu"].tap()
        XCTAssertTrue(app.buttons["By date"].waitForExistence(timeout: 5))
        shot("check-list-menu")
        app.buttons["View"].tap()
        XCTAssertTrue(app.buttons["Show completed tasks"].waitForExistence(timeout: 5) || app.switches["Show completed tasks"].exists)
        shot("check-list-view")
        app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.93)).tap()   // closes the menu
        sleep(1)
        // the row's label also has the date and the note
        XCTAssertTrue(app.buttons.matching(NSPredicate(format: "label BEGINSWITH 'Write proposal, '")).firstMatch.waitForExistence(timeout: 5))
        shot("check-simple-demo")
        tab(2)   // Tasks, Routines, Settings
        app.buttons["With focus"].tap()
        XCTAssertTrue(app.buttons["introGo"].waitForExistence(timeout: 5))
        shot("check-intro")
        app.buttons["introGo"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        // There are tasks already, so only the board is left to show
        XCTAssertTrue(anyLabel(containing: "All other tasks wait on the board").waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["startTimer"].exists, "The timer is off until it is wanted")
        shot("check-tour-first")
        app.buttons["tourSkip"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["tourGo"])
        waitForExpectations(timeout: 5)
    }

    /// The tour with an empty board, every hint followed.
    func testTour() {
        launch(tour: 0, timer: false)
        let go = app.buttons["tourGo"]
        XCTAssertTrue(go.waitForExistence(timeout: 5))
        shot("check-tour-add")
        go.tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        any("newTaskText").tap()
        any("newTaskText").typeText("Write letter")
        app.buttons["addToNext"].tap()
        XCTAssertTrue(app.buttons["pullNext"].waitForExistence(timeout: 5))
        XCTAssertTrue(anyLabel(containing: "waiting in “Next”").waitForExistence(timeout: 5))
        shot("check-tour-pull")
        go.tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertTrue(anyLabel(containing: "All other tasks wait on the board").waitForExistence(timeout: 5))
        shot("check-tour-board")
        go.tap()
        XCTAssertTrue(app.buttons["newTaskBoard"].waitForExistence(timeout: 5))
        tab(0)
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertFalse(go.exists)
    }

    /// ⋯ has the minutes and the switch of the timer; held down, the time offers the rest.
    func testSwitchingTheTimerOff() {
        launch(demo: true)
        app.buttons["startTimer"].tap()
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 5))
        shot("check-focus-running")
        app.buttons["toggleTimer"].press(forDuration: 1.5)
        XCTAssertTrue(app.buttons["Reset timer"].waitForExistence(timeout: 5))
        shot("check-timer-menu")
        app.buttons["Reset timer"].tap()
        XCTAssertTrue(app.buttons["startTimer"].waitForExistence(timeout: 5))
        app.buttons["startTimer"].tap()
        openMinutes()
        XCTAssertTrue(app.switches["timerSwitch"].waitForExistence(timeout: 5))
        flip("timerSwitch")
        shot("check-timer-switch")
        app.buttons["minutesDone"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["toggleTimer"])
        waitForExpectations(timeout: 5)
        XCTAssertTrue(app.buttons["done"].exists)
        shot("check-timer-off")
        app.buttons["startMenu"].tap()
        XCTAssertTrue(any("Focus timer").waitForExistence(timeout: 5))
        any("Focus timer").tap()
        XCTAssertTrue(app.buttons["startTimer"].waitForExistence(timeout: 5), "It starts from the beginning again")
    }

    private func openMinutes() {
        app.buttons["startMenu"].tap()
        let minutes = app.buttons.matching(NSPredicate(format: "label BEGINSWITH 'Duration: '")).firstMatch
        XCTAssertTrue(minutes.waitForExistence(timeout: 5))
        minutes.tap()
    }

    /// “New task” on the Lock Screen: only a field, and the keyboard is there without a tap.
    func testNewTaskFromOutside() {
        launch(timer: false, newTask: true)
        let field = app.textFields["quickText"]
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        expectation(for: NSPredicate(format: "hasKeyboardFocus == YES"), evaluatedWith: field)
        waitForExpectations(timeout: 5)
        field.typeText("Buy milk tomorrow")
        sleep(1)
        shot("check-quick-add")
        field.typeText("\n")
        XCTAssertTrue(app.buttons["pullNext"].waitForExistence(timeout: 5))
        XCTAssertFalse(field.exists)
        tab(1)
        XCTAssertTrue(anyLabel(containing: "Buy milk").waitForExistence(timeout: 5))
        XCTAssertTrue(anyLabel(containing: "Due: Tomorrow").exists)

        // the way to everything else keeps the text
        launch(timer: false, newTask: true)
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        expectation(for: NSPredicate(format: "hasKeyboardFocus == YES"), evaluatedWith: field)
        waitForExpectations(timeout: 5)
        field.typeText("Call mum")
        any("quickNote").tap()
        any("quickNote").typeText("About Sunday")
        app.buttons["quickMore"].tap()
        XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
        XCTAssertEqual(any("newTaskText").value as? String, "Call mum")
        XCTAssertEqual(any("newTaskNote").value as? String, "About Sunday")
        shot("check-new-task-note")
        app.buttons["addAsFocus"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["About Sunday"].exists)
    }

    /// “New task” on the Lock Screen, with a note right away.
    func testNoteFromOutside() {
        launch(timer: false, newTask: true)
        let field = app.textFields["quickText"]
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        field.tap()
        field.typeText("Buy milk")
        any("quickNote").tap()
        any("quickNote").typeText("Two bottles")
        sleep(1)
        shot("check-quick-note")
        app.buttons["quickAdd"].tap()
        XCTAssertTrue(app.buttons["pullNext"].waitForExistence(timeout: 5))
        app.buttons["pullNext"].tap()
        XCTAssertTrue(app.staticTexts["Two bottles"].waitForExistence(timeout: 5))
    }

    /// A list, and bold text with the button above the keyboard. Return goes on with the list, on an empty point it ends it.
    func testFormattedNote() {
        launch(timer: false, newTask: true)
        let field = app.textFields["quickText"]
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        field.tap()
        field.typeText("Go shopping")
        let note = any("quickNote")
        note.tap()
        note.typeText("- Milk\nBread\n\n")
        XCTAssertTrue(app.buttons["noteBold"].waitForExistence(timeout: 5))
        app.buttons["noteBold"].tap()
        note.typeText("Today")
        XCTAssertEqual(note.value as? String, "• Milk\n• Bread\nToday")
        shot("check-note-format")
        app.buttons["quickAdd"].tap()
        XCTAssertTrue(app.buttons["pullNext"].waitForExistence(timeout: 5))
        app.buttons["pullNext"].tap()
        XCTAssertTrue(app.staticTexts["Bread"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["Today"].exists, "The marks of bold text are not shown")
        shot("check-note-start")
        // It is read again as it was written
        app.buttons["focusTask"].tap()
        XCTAssertTrue(any("taskNote").waitForExistence(timeout: 5))
        XCTAssertEqual(any("taskNote").value as? String, "• Milk\n• Bread\nToday")
    }

    /// Without the circle a task is completed in its menu; a tap on the icon changes it.
    func testRowWithoutCircle() {
        launch(demo: true, extra: ["-rowCircle", "NO"])
        tab(1)
        XCTAssertTrue(app.buttons["More for Prepare taxes"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["Complete Prepare taxes"].exists)
        shot("check-board-without-circle")
        app.buttons["Change the icon of Prepare taxes"].tap()
        XCTAssertTrue(app.buttons["icon-house"].waitForExistence(timeout: 5))
        app.buttons["icon-house"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["icon-house"])
        waitForExpectations(timeout: 5)
        app.buttons["More for Prepare taxes"].tap()
        XCTAssertTrue(app.buttons["Complete"].waitForExistence(timeout: 5))
        app.buttons["Complete"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["More for Prepare taxes"])
        waitForExpectations(timeout: 5)
    }

    /// Done can be hidden on Start and at the end of the board; both are then in the menu.
    func testHidingDone() {
        launch(demo: true)
        let task = app.buttons["focusTask"].label
        app.buttons["startMenu"].tap()
        XCTAssertTrue(any("Show “Done”").waitForExistence(timeout: 5))
        any("Show “Done”").tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["done"])
        waitForExpectations(timeout: 5)
        XCTAssertTrue(app.buttons["newTask"].exists)
        shot("check-start-without-done")
        app.buttons["startMenu"].tap()
        XCTAssertTrue(app.buttons["menuDone"].waitForExistence(timeout: 5))
        app.buttons["menuDone"].tap()
        expectation(for: NSPredicate(format: "exists == YES AND label != %@", task), evaluatedWith: app.buttons["focusTask"])
        waitForExpectations(timeout: 10)

        launch(demo: true, extra: ["-boardDone", "NO"])
        tab(1)
        XCTAssertTrue(app.buttons["boardMenu"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["doneList"].exists)
        app.buttons["boardMenu"].tap()
        XCTAssertTrue(app.buttons["openDone"].waitForExistence(timeout: 5))
        app.buttons["openDone"].tap()
        XCTAssertTrue(anyLabel(containing: "Answer emails").waitForExistence(timeout: 5))
    }

    /// The pause button in the widget and in the Live Activity runs in the app.
    func testPauseFromOutside() {
        launch(demo: true, timer: false, extra: ["-startFocus", "-pauseOutside"])
        let timer = app.buttons["toggleTimer"]
        XCTAssertTrue(timer.waitForExistence(timeout: 10))
        expectation(for: NSPredicate(format: "label == 'Resume'"), evaluatedWith: timer)
        waitForExpectations(timeout: 15)
    }

    func testCalmViewNoteAndMinutes() {
        launch(demo: true)
        XCTAssertTrue(app.buttons["hideNote"].waitForExistence(timeout: 5))
        app.buttons["hideNote"].tap()
        XCTAssertTrue(app.buttons["showNote"].waitForExistence(timeout: 3))
        app.buttons["showNote"].tap()
        app.buttons["startTimer"].tap()
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 3))
        openMinutes()
        XCTAssertTrue(app.buttons["minutesDone"].waitForExistence(timeout: 5))
        shot("check-minutes")
        app.buttons["minutesDone"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        sleep(1)
        app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.25)).doubleTap()
        XCTAssertTrue(app.buttons["endQuiet"].waitForExistence(timeout: 5))
        sleep(1)
        shot("check-calm")
        app.buttons["endQuiet"].tap()
        XCTAssertTrue(app.buttons["done"].waitForExistence(timeout: 5))
    }

    /// Accent colour, wallpaper, font and icons of a theme. OpenDyslexic also shows that iOS reads the web's font format.
    func testLook() {
        launch(demo: true, theme: "dracula")   // a theme no other test uses, because its look is kept
        tab(3)
        app.buttons["appearance"].tap()
        scroll(to: app.buttons["#ea7a1a"])
        app.buttons["#ea7a1a"].tap()
        XCTAssertTrue(app.buttons["#ea7a1a"].isSelected)
        scroll(to: app.buttons["wallpaper"])
        app.buttons["wallpaper"].tap()
        XCTAssertTrue(app.buttons["wallpaper-berge"].waitForExistence(timeout: 5))
        shot("check-wallpapers")
        app.buttons["wallpaper-berge"].tap()
        XCTAssertTrue(app.buttons["wallpaper-berge"].isSelected)
        for choice in ["Strong", "Lively"] {
            scroll(to: app.buttons[choice])
            app.buttons[choice].tap()
            XCTAssertTrue(app.buttons[choice].isSelected)
        }
        shot("check-wallpaper-strong")
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertTrue(app.buttons["font"].waitForExistence(timeout: 5))
        app.buttons["font"].tap()
        XCTAssertTrue(app.buttons["font-Theme"].waitForExistence(timeout: 5))
        shot("check-fonts")
        scroll(to: app.buttons["font-OpenDyslexic"])
        shot("check-fonts-easy")
        app.buttons["font-Lexend"].tap()
        XCTAssertTrue(app.buttons["font-OpenDyslexic"].exists, "iOS didn't take the woff2 fonts")
        app.navigationBars.buttons.firstMatch.tap()
        app.buttons["icons"].tap()
        XCTAssertTrue(app.switches["emoji"].waitForExistence(timeout: 5))
        flip("emoji")
        tab(0)
        sleep(1)
        shot("check-look-start")
        tab(1)
        sleep(1)
        shot("check-look-board")
        // The wallpaper has to be whole after coming back, too: no gaps, no edges
        tab(0)
        sleep(4)
        shot("check-wallpaper-after-tab")
        XCUIDevice.shared.press(.home)
        sleep(2)
        app.activate()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        sleep(4)
        shot("check-wallpaper-after-home")
    }

    /// Another icon for the Home Screen: iOS confirms the change with an alert of its own.
    func testAppIcon() {
        launch(demo: true)
        tab(3)
        app.buttons["appearance"].tap()
        for name in ["AppIconSignal", "AppIcon"] {
            scroll(to: app.buttons["icon-" + name])
            app.buttons["icon-" + name].tap()
            let ok = XCUIApplication(bundleIdentifier: "com.apple.springboard").alerts.buttons.firstMatch
            XCTAssertTrue(ok.waitForExistence(timeout: 10) || app.alerts.buttons.firstMatch.waitForExistence(timeout: 2))
            (ok.exists ? ok : app.alerts.buttons.firstMatch).tap()
            expectation(for: NSPredicate(format: "isSelected == YES"), evaluatedWith: app.buttons["icon-" + name])
            waitForExpectations(timeout: 5)
            shot("check-icon-\(name)")
        }
    }

    /// The tasks as a link; an invalid one is refused. The link itself is tested in the core.
    func testCopyOnce() {
        launch(demo: true)
        tab(3)
        app.buttons["sync"].tap()
        scroll(to: any("takeLink"))
        any("takeLink").tap()
        any("takeLink").typeText("https://example.org/#take=zzz\n")
        XCTAssertTrue(app.staticTexts["There are no tasks in this link."].waitForExistence(timeout: 5))
        app.buttons["sendTasks"].tap()
        XCTAssertTrue(any("shareTasks").waitForExistence(timeout: 5))
        shot("check-send")
    }

    /// Sharing Mono is one tap away from the settings: the app or its info page.
    func testShareMono() {
        launch(demo: true)
        tab(3)
        scroll(to: app.buttons["share"])
        app.buttons["share"].tap()
        XCTAssertTrue(any("shareApp").waitForExistence(timeout: 5))
        XCTAssertTrue(any("shareInfo").exists)
        shot("check-share")
    }

    func testSomedayCanBeFoldedAndSwitchedOff() {
        launch(demo: true)
        tab(1)
        scroll(to: app.buttons["foldSomeday"])
        XCTAssertTrue(app.buttons["Repair the bike"].waitForExistence(timeout: 5))
        app.buttons["foldSomeday"].tap()
        expectation(for: NSPredicate(format: "exists == NO"), evaluatedWith: app.buttons["Repair the bike"])
        waitForExpectations(timeout: 5)
        app.buttons["foldSomeday"].tap()
        tab(3)
        app.buttons["boardOptions"].tap()
        XCTAssertTrue(app.switches["somedayOn"].waitForExistence(timeout: 5))
        shot("check-board-options")
        flip("somedayOn")
        XCTAssertTrue(anyLabel(containing: "tasks are now in Next").waitForExistence(timeout: 5))
        tab(1)
        XCTAssertFalse(app.buttons["foldSomeday"].exists)
    }

    /// Hold and drag, within a section and into another one.
    func testDraggingOnTheBoard() {
        launch(demo: true)
        tab(1)
        XCTAssertTrue(app.buttons["Prepare taxes"].waitForExistence(timeout: 5))
        drag("Prepare taxes", to: "Go shopping") { self.isInOrder("Call the dentist", "Prepare taxes", "Repair the bike") }
        XCTAssertTrue(isAboveNext("Check invoice") && !isAboveNext("Prepare taxes"))
        shot("check-drag-within")
        drag("Prepare taxes", to: "Check invoice") { self.isInOrder("Prepare taxes", "Check invoice", "Call the dentist", "Go shopping") }
        XCTAssertTrue(isAboveNext("Prepare taxes") && isAboveNext("Check invoice") && !isAboveNext("Call the dentist"))
        shot("check-drag-into-now")
    }

    /// New tasks go to Next, so Now and Someday are empty; both can be filled by dragging, and Next can become empty.
    func testDraggingIntoEmptySections() {
        launch()
        tab(1)
        for text in ["Water plants", "Call mum"] {
            app.buttons["newTaskBoard"].tap()
            XCTAssertTrue(any("newTaskText").waitForExistence(timeout: 5))
            any("newTaskText").tap()
            any("newTaskText").typeText(text)
            app.buttons["addToNext"].tap()
            XCTAssertTrue(app.buttons[text].waitForExistence(timeout: 5))
        }
        let now = app.staticTexts["Drag a task here to start with it."], someday = app.staticTexts["For anything that can wait."]
        XCTAssertTrue(now.exists && someday.exists)
        drag("Call mum", to: now) { self.isAboveNext("Call mum") && !self.isAboveNext("Water plants") && self.isInOrder("Call mum", "Water plants") }
        XCTAssertFalse(now.exists)
        shot("check-drag-into-empty")
        drag("Water plants", to: someday) { !someday.exists }
        XCTAssertTrue(app.staticTexts["New tasks land here."].waitForExistence(timeout: 5))
        XCTAssertTrue(isInOrder("Call mum", "Water plants"))
        // A heading can be lifted, but it goes back
        app.staticTexts["Next"].press(forDuration: 2, thenDragTo: app.buttons["Call mum"], withVelocity: .slow, thenHoldForDuration: 1)
        sleep(2)
        XCTAssertGreaterThan(app.staticTexts["Next"].frame.minY, app.buttons["Call mum"].frame.minY)
    }

    /// Sorting by name and by date, and the filter with its way back.
    func testSortAndFilter() {
        launch(demo: true)
        tab(1)
        XCTAssertTrue(app.buttons["Prepare taxes"].waitForExistence(timeout: 5))
        app.buttons["boardMenu"].tap()
        XCTAssertTrue(app.buttons["By name"].waitForExistence(timeout: 5))
        shot("check-board-menu")
        app.buttons["By name"].tap()
        expectation(for: NSPredicate { _, _ in self.isInOrder("Call the dentist", "Go shopping", "Prepare taxes", "Repair the bike") }, evaluatedWith: nil)
        waitForExpectations(timeout: 5)
        app.buttons["undo"].tap()
        expectation(for: NSPredicate { _, _ in self.isInOrder("Prepare taxes", "Call the dentist", "Go shopping") }, evaluatedWith: nil)
        waitForExpectations(timeout: 5)

        app.buttons["boardMenu"].tap()
        XCTAssertTrue(app.buttons["Due today"].waitForExistence(timeout: 5))
        app.buttons["Due today"].tap()
        XCTAssertTrue(app.buttons["filterOff"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["Go shopping"].exists)
        sleep(1)
        shot("check-filter")
        app.buttons["filterOff"].tap()
        XCTAssertTrue(app.buttons["Go shopping"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["filterOff"].exists)
    }

    /// ⋯ on Start switches off what stands around the task.
    func testStartMenu() {
        launch(demo: true)
        XCTAssertTrue(app.buttons["hideNote"].waitForExistence(timeout: 5))
        for option in ["Show note", "Focus timer"] {
            app.buttons["startMenu"].tap()
            XCTAssertTrue(any(option).waitForExistence(timeout: 5))
            if option == "Show note" { shot("check-start-menu") }
            any(option).tap()
            sleep(1)
        }
        XCTAssertFalse(app.buttons["hideNote"].exists)
        XCTAssertFalse(app.buttons["startTimer"].exists)
        XCTAssertTrue(app.buttons["done"].exists)
        shot("check-start-plain")
    }

    /// Swiping sideways changes the tab, but not on a task that has its own buttons there, and it presses nothing on the way.
    func testSwipingBetweenTabs() {
        launch(demo: true)
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        swipe(app.buttons["focusTask"], by: -200)
        XCTAssertTrue(app.buttons["newTaskBoard"].waitForExistence(timeout: 5))
        XCTAssertFalse(any("taskName").exists)
        app.buttons["Go shopping"].swipeLeft()
        XCTAssertTrue(app.buttons["Delete"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["newTaskBoard"].exists)
        app.buttons["Go shopping"].swipeRight()
        sleep(1)
        XCTAssertTrue(app.buttons["newTaskBoard"].exists)
        swipe(app.staticTexts["Next"], by: -200)
        XCTAssertTrue(app.buttons["startRoutine"].firstMatch.waitForExistence(timeout: 5))
        let free = app.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.75))
        free.press(forDuration: 0.05, thenDragTo: free.withOffset(CGVector(dx: 220, dy: 0)))
        XCTAssertTrue(app.buttons["newTaskBoard"].waitForExistence(timeout: 5))
        swipe(app.staticTexts["Next"], by: 200)
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
    }

    private func swipe(_ element: XCUIElement, by width: Double) {
        let start = element.coordinate(withNormalizedOffset: CGVector(dx: width < 0 ? 0.8 : 0.1, dy: 0.5))
        start.press(forDuration: 0.05, thenDragTo: start.withOffset(CGVector(dx: width, dy: 0)))
    }

    /// Whether a task stands in Now.
    private func isAboveNext(_ task: String) -> Bool { app.buttons[task].frame.minY < app.staticTexts["Next"].frame.minY }

    /// On a slow Mac the first drag can come too early to lift the row; then nothing has moved and this tries again.
    /// A task in a wrong place fails at once.
    private func drag(_ task: String, to target: String, until done: () -> Bool) { drag(task, to: app.buttons[target], until: done) }

    private func drag(_ task: String, to target: XCUIElement, until done: () -> Bool) {
        let before = order()
        for _ in 1...3 {
            app.buttons[task].press(forDuration: 2, thenDragTo: target, withVelocity: .slow, thenHoldForDuration: 1)
            let end = Date(timeIntervalSinceNow: 5)
            while Date() < end {
                if done() { return }
                usleep(300_000)
            }
            if order() != before { break }
        }
        shot("failed-drag")
        XCTFail("“\(task)” didn't get to “\(target)”. Before: \(before). After: \(order())")
    }

    private func order() -> String {
        ["Write proposal", "Check invoice", "Prepare taxes", "Call the dentist", "Go shopping", "Repair the bike", "Water plants", "Call mum"]
            .filter { app.buttons[$0].exists }
            .sorted { app.buttons[$0].frame.minY < app.buttons[$1].frame.minY }
            .joined(separator: ", ")
    }

    private func isInOrder(_ tasks: String...) -> Bool {
        let tops = tasks.map { app.buttons[$0].frame.minY }
        return zip(tops, tops.dropFirst()).allSatisfy { $0 < $1 }
    }

    func testSyncRefusesAWrongCode() {
        launch()
        tab(3)
        app.buttons["sync"].tap()
        let code = app.textFields["syncCode"]
        XCTAssertTrue(code.waitForExistence(timeout: 5))
        code.tap()
        code.typeText("abc\n")
        XCTAssertTrue(app.staticTexts["Not a valid code"].waitForExistence(timeout: 3))
        shot("check-sync")
    }

    /// The screens in the App Store, in both languages.
    func testScreenshots() {
        for language in ["en", "de"] {
            launch(demo: true, language: language)
            shot("\(language)-1-start")
            app.buttons["startTimer"].tap()
            XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 3))
            shot("\(language)-2-focus")
            tab(1)
            XCTAssertTrue(app.buttons["newTaskBoard"].waitForExistence(timeout: 3))
            shot("\(language)-3-board")
            tab(3)
            app.buttons["appearance"].tap()
            sleep(1)
            shot("\(language)-4-themes")
            tab(2)
            XCTAssertTrue(app.buttons["startRoutine"].firstMatch.waitForExistence(timeout: 3))
            shot("\(language)-6-routines")
            app.buttons["startRoutine"].firstMatch.tap()
            XCTAssertTrue(app.buttons["stepDone"].waitForExistence(timeout: 3))
            sleep(1)
            app.buttons["stepDone"].tap()
            sleep(2)
            shot("\(language)-7-routine")
            launch(demo: true, language: language, dark: true, theme: "nord")
            shot("\(language)-5-dark")
        }
    }

    /// The picture shows whether the timer is in the Dynamic Island; the test itself can't look into it.
    func testTimerOutsideTheApp() {
        launch(demo: true, language: "de", liveTimer: true)
        app.buttons["startTimer"].tap()
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 3))
        sleep(1)
        XCUIDevice.shared.press(.home)
        sleep(2)
        shot("check-dynamic-island")
        app.activate()
        XCTAssertTrue(app.buttons["toggleTimer"].waitForExistence(timeout: 5))
        tab(3)
        app.buttons["startOptions"].tap()
        scroll(to: app.switches["taskWhenLocked"])
        XCTAssertTrue(app.switches["liveTimer"].exists)
        XCTAssertTrue(app.switches["taskWhenLocked"].exists)
        shot("check-live-timer")
    }

    /// Not for the store: to look at the rest, and at very large text.
    func testCheckOtherScreens() {
        launch(demo: true, language: "de")
        app.buttons["focusTask"].tap()
        sleep(1)
        shot("check-task")
        launch(demo: true, language: "de")
        app.buttons["newTask"].tap()
        sleep(1)
        shot("check-new-task")
        lookAtOptions()
        launch(demo: true, language: "de", theme: "anksbanks")
        app.buttons["done"].tap()
        sleep(1)
        shot("check-done")
        tab(2)
        app.buttons["newRoutine"].tap()
        sleep(1)
        shot("check-templates")
        tab(3)
        sleep(1)
        shot("check-settings")
        launch(demo: true, language: "de", textSize: "UICTContentSizeCategoryAccessibilityXL")
        shot("check-large-start")
        tab(1)
        sleep(1)
        shot("check-large-board")
        tab(2)
        app.buttons["startRoutine"].firstMatch.tap()
        sleep(1)
        shot("check-large-routine")
    }

    /// The pages in the settings, one after the other.
    private func lookAtOptions() {
        for id in ["startOptions", "routineOptions"] {
            launch(demo: true, language: "de")
            tab(3)
            app.buttons[id].tap()
            sleep(1)
            shot("check-\(id)")
        }
        launch(demo: true, language: "de", dark: true)
        tab(1)
        sleep(1)
        shot("check-board-dark")
        launch(demo: true, language: "de", extra: ["-contrast"])
        tab(1)
        sleep(1)
        shot("check-board-contrast")
    }

    /// Apple's own check for contrast, touch targets, labels and text that is cut off.
    func testAccessibility() throws {
        launch(demo: true)
        XCTAssertEqual(app.tabBars.buttons.allElementsBoundByIndex.map(\.label), ["Start", "Board", "Routines", "Settings"], "Icons without text keep their names")
        for index in 0..<4 {
            tab(index)
            sleep(1)
            try app.performAccessibilityAudit(for: [.sufficientElementDescription, .hitRegion, .trait]) { issue in
                // Every issue still fails the test; this only says where it is
                XCTFail("Tab \(index): \(issue.compactDescription): \(issue.element?.debugDescription.prefix(300) ?? "unknown element")")
                return false
            }
        }
    }
}
