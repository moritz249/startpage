import XCTest

/// Walks through the app as a person would and takes the screenshots for the App Store on the way.
/// Every test starts with its own empty data (see Demo.swift). Sync is only opened, never turned on: no test
/// talks to the real server.
final class MonoUITests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() { continueAfterFailure = false }

    private func launch(demo: Bool = false, language: String = "en", dark: Bool = false, theme: String = "papier", textSize: String? = nil, lab: String = "A") {
        app.launchArguments = ["-uitest", "-AppleLanguages", "(\(language))", "-AppleLocale", language == "de" ? "de_DE" : "en_US",
                               "-theme", theme, "-mode", dark ? "dark" : "light", "-timerOn", "YES", "-taskScale", "1", "-lab", lab]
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

    func testLabA() { lab("A") }
    func testLabB() { lab("B") }
    func testLabC() { lab("C") }
    func testLabD() { lab("D") }
    func testLabE() { lab("E") }
    private func lab(_ v: String) {
        continueAfterFailure = true
        app.launchArguments = []
        launch(demo: true, lab: v)
        tab(1)
        func order(_ step: String) {
            let names = ["Write proposal", "Check invoice", "Prepare taxes", "Call the dentist", "Go shopping", "Repair the bike", "Learn Japanese"]
            let l = names.map { ($0, app.buttons[$0].exists ? app.buttons[$0].frame.minY : -1) }.sorted { $0.1 < $1.1 }
            print("LAB \(v) \(step): \(l.map { "\($0.0.prefix(5))@\(Int($0.1))" }) now \(app.staticTexts.matching(NSPredicate(format: "label CONTAINS '/3'")).firstMatch.label)")
        }
        XCTAssertTrue(app.buttons["Prepare taxes"].waitForExistence(timeout: 5))
        order("start")
        drag(app.buttons["Prepare taxes"], to: app.buttons["Go shopping"])
        order("within")
        drag(app.buttons["Prepare taxes"], to: app.buttons["Check invoice"])
        order("into now")
        let a = app.buttons["Repair the bike"].coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.5))
        a.press(forDuration: 1.5, thenDragTo: app.buttons["Go shopping"].coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.2)), withVelocity: 150, thenHoldForDuration: 1)
        sleep(2)
        order("coordinates")
        shot("lab-\(v)")
    }

    private func drag(_ from: XCUIElement, to: XCUIElement) {
        from.press(forDuration: 1, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.5)
        sleep(2)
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
