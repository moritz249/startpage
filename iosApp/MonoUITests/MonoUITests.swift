import XCTest

/// Walks through the app as a person would and takes the screenshots for the App Store on the way.
/// Every test starts with its own empty data (see Demo.swift). Sync is only opened, never turned on: no test
/// talks to the real server.
final class MonoUITests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() { continueAfterFailure = false }

    private func launch(demo: Bool = false, language: String = "en", dark: Bool = false, theme: String = "papier", textSize: String? = nil) {
        app.launchArguments = ["-uitest", "-AppleLanguages", "(\(language))", "-AppleLocale", language == "de" ? "de_DE" : "en_US",
                               "-theme", theme, "-mode", dark ? "dark" : "light", "-timerOn", "YES", "-taskScale", "1"]
        if demo { app.launchArguments.append("-demo") }
        if let textSize { app.launchArguments += ["-UIPreferredContentSizeCategoryName", textSize] }
        app.launch()
    }

    private func shot(_ name: String) {
        let picture = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        picture.name = name
        picture.lifetime = .keepAlways
        add(picture)
    }

    private func tab(_ index: Int) { app.tabBars.buttons.element(boundBy: index).tap() }

    func testFirstTaskUntilDone() {
        launch()
        app.buttons["newTask"].tap()
        let field = app.descendants(matching: .any)["newTaskText"].firstMatch
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.typeText("Write letter")
        app.buttons["addAsFocus"].tap()
        XCTAssertTrue(app.buttons["focusTask"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["focusTask"].label.contains("Write letter"))

        // the same text again is refused
        app.buttons["newTask"].tap()
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.typeText("Write letter")
        app.buttons["addToNext"].tap()
        XCTAssertTrue(app.staticTexts["“Write letter” is already in Now."].waitForExistence(timeout: 3))
        app.buttons["Cancel"].tap()

        // timer: start, pause
        app.buttons["startTimer"].tap()
        let toggle = app.buttons["toggleTimer"]
        XCTAssertTrue(toggle.waitForExistence(timeout: 3))
        XCTAssertEqual(toggle.label, "Pause")
        toggle.tap()
        XCTAssertEqual(toggle.label, "Resume")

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

    /// Hold and drag, within a section and into another one.
    func testDraggingOnTheBoard() {
        launch(demo: true)
        tab(1)
        XCTAssertTrue(app.buttons["Prepare taxes"].waitForExistence(timeout: 5))
        drag("Prepare taxes", to: "Go shopping") { self.isInOrder("Call the dentist", "Prepare taxes", "Repair the bike") }
        XCTAssertTrue(app.staticTexts["2/3"].exists)
        shot("check-drag-within")
        drag("Prepare taxes", to: "Check invoice") { self.isInOrder("Prepare taxes", "Check invoice", "Call the dentist", "Go shopping") }
        XCTAssertTrue(app.staticTexts["3/3"].exists)
        shot("check-drag-into-now")
    }

    /// On a slow Mac the first drag can come too early to lift the row; then nothing has moved and this tries again.
    /// A task in a wrong place fails at once.
    private func drag(_ task: String, to target: String, until done: () -> Bool) {
        let before = order()
        for _ in 1...3 {
            app.buttons[task].press(forDuration: 2, thenDragTo: app.buttons[target], withVelocity: .slow, thenHoldForDuration: 1)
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
        ["Write proposal", "Check invoice", "Prepare taxes", "Call the dentist", "Go shopping", "Repair the bike"]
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
        tab(2)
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
            tab(2)
            app.buttons["appearance"].tap()
            sleep(1)
            shot("\(language)-4-themes")
            launch(demo: true, language: language, dark: true, theme: "nord")
            shot("\(language)-5-dark")
        }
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
        launch(demo: true, language: "de", theme: "anksbanks")
        app.buttons["done"].tap()
        sleep(1)
        shot("check-done")
        tab(2)
        sleep(1)
        shot("check-settings")
        launch(demo: true, language: "de", textSize: "UICTContentSizeCategoryAccessibilityXL")
        shot("check-large-start")
        tab(1)
        sleep(1)
        shot("check-large-board")
    }

    /// Apple's own check for contrast, touch targets, labels and text that is cut off.
    func testAccessibility() throws {
        launch(demo: true)
        for index in 0..<3 {
            tab(index)
            sleep(1)
            try app.performAccessibilityAudit(for: [.sufficientElementDescription, .hitRegion, .trait])
        }
    }
}
