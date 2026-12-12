import XCTest

/// Real touches on real screens: taps, long presses, drags, flicks, typing, rotation and edge gestures.
final class GestureTests: CatalogTest {
    func testTapsReachOnlyWhatIsEnabled() {
        open("Lab taps")
        let targets = ["Count", "Plus one", "Counting link", "Counting tile", "Counting card", "Counting tag", "Counting row"]
        for (index, target) in targets.enumerated() {
            element(target).tap()
            expect("Taps", "\(index + 1)", "after a tap on \(target)")
        }
        element("Count").press(forDuration: 1.2)
        expect("Taps", "\(targets.count + 1)", "a slow tap still counts")
        for target in ["Off", "Disabled row"] { element(target).tap() }
        expect("Wrong", "0", "disabled things ignore taps")
        // A press that slides off the button does not count.
        let button = element("Count").frame
        drag(from: button.center, to: CGPoint(x: button.midX, y: button.midY + 250))
        expect("Taps", "\(targets.count + 1)", "a press that leaves the button is cancelled")
        for _ in 0..<5 { element("Count").tap() }
        expect("Taps", "\(targets.count + 6)", "quick taps all count")
        shot("lab-taps")
    }

    func testSliderAndPageScrollDoNotFight() {
        open("Lab scroll")
        let volume = element("Volume").frame
        drag(from: volume.center, to: CGPoint(x: 360, y: volume.midY), velocity: .slow)
        XCTAssertGreaterThan(Int(readout("Volume")) ?? 0, 85, "the slider follows the finger")
        shot("slider-dragged")
        // A vertical drag that starts on the slider scrolls the page and leaves the value alone.
        let before = readout("Volume")
        let thumb = element("Volume").frame
        drag(from: thumb.center, to: CGPoint(x: thumb.midX, y: thumb.midY - 200), velocity: .slow)
        XCTAssertLessThan(element("Volume").frame.minY, thumb.minY - 100, "the page scrolls")
        app.swipeDown(velocity: .fast)
        expect("Volume", before, "a vertical drag leaves the slider alone")
        sleep(1) // a tap while the page still moves only stops the page
        // A tap on the track moves the thumb there.
        let track = element("Volume").frame
        point(100, track.midY).tap()
        usleep(500_000)
        XCTAssertLessThan(Int(readout("Volume")) ?? 100, 35, "a tap on the track moves the thumb")
    }

    func testRangeThumbsDoNotCross() {
        open("Lab scroll")
        let low = element("From").frame, high = element("To").frame
        drag(from: low.center, to: CGPoint(x: high.midX + 60, y: low.midY), velocity: .slow)
        let parts = readout("Range").components(separatedBy: " to ").compactMap(Int.init)
        XCTAssertEqual(parts.count, 2)
        XCTAssertLessThanOrEqual(parts[0], parts[1], "the thumbs keep their order: \(readout("Range"))")
        shot("range-crossed")
    }

    func testSlidingButtonNeedsTheWholeWay() {
        open("Lab scroll")
        let button = element("Slide to start").frame
        let start = CGPoint(x: button.minX + 28, y: button.midY)
        drag(from: start, to: CGPoint(x: button.midX - 20, y: button.midY), velocity: .slow)
        expect("Slid", "0", "half the way springs back")
        drag(from: start, to: CGPoint(x: button.maxX - 4, y: button.midY), velocity: .slow)
        expect("Slid", "1", "the whole way completes")
        shot("slid")
    }

    func testHorizontalListsAndPinwheel() {
        open("Lab scroll")
        let group = element("Option 0").frame
        drag(from: CGPoint(x: 350, y: group.midY), to: CGPoint(x: 40, y: group.midY), velocity: .fast)
        let last = element("Option 4")
        XCTAssertTrue(last.isHittable, "the button group scrolls")
        last.tap()
        expect("Group", "4")
        let tabs = element("Section 0").frame
        drag(from: CGPoint(x: 350, y: tabs.midY), to: CGPoint(x: 40, y: tabs.midY), velocity: .fast)
        element("Section 4").tap()
        expect("Tab", "4")
        // The pinwheel keeps vertical drags for itself and stops on a row.
        let page = element("Section 4").frame.minY
        let wheel = element("Hour").frame
        drag(from: wheel.center, to: CGPoint(x: wheel.midX, y: wheel.midY - 100), velocity: .slow)
        sleep(1)
        XCTAssertGreaterThan(Int(readout("Hour")) ?? 0, 5, "the pinwheel turns")
        XCTAssertEqual(element("Section 4").frame.minY, page, accuracy: 2, "the page stays while the pinwheel turns")
        shot("pinwheel")
    }

    func testSheetKeyboardMenuDialogStack() {
        open("Lab stack")
        element("Open sheet").tap()
        expectShown("Trip name")
        shot("stack-1-sheet")
        // Typing: the field stays above the keyboard.
        let field = field("Trip name")
        field.tap()
        XCTAssertTrue(app.keyboards.firstMatch.waitForExistence(timeout: 5), "the keyboard opens")
        sleep(1)
        shot("stack-2-keyboard")
        XCTAssertLessThanOrEqual(field.frame.maxY, app.keyboards.firstMatch.frame.minY + 1, "the keyboard does not cover the field")
        field.typeText("42")
        // A select opens above the sheet.
        app.buttons.matching(NSPredicate(format: "label BEGINSWITH 'Ride'")).firstMatch.tap()
        expectShown("Comfort")
        shot("stack-3-select")
        element("Comfort").tap()
        expectGone("Black")
        element("Sheet menu").tap()
        expectShown("Duplicate")
        shot("stack-4-menu")
        element("Delete").tap()
        expectShown("Delete this trip?")
        shot("stack-5-dialog")
        element("Keep trip").tap()
        expectGone("Delete this trip?")
        element("Sheet menu").tap()
        element("Delete").tap()
        element("Delete trip").tap()
        expectShown("Trip deleted")
        shot("stack-6-snackbar")
        element("Undo").tap()
        expect("Log", "snackbar ActionPerformed")
        expect("Name", "42")
        expect("Ride", "Comfort")
        expectGone("Trip name")
    }

    func testSheetGestures() {
        open("Sheet")
        element("Content height").tap()
        expectShown("Payment")
        point(200, 150).tap() // the scrim
        expectGone("Payment")
        element("Content height").tap()
        expectShown("Payment")
        let title = element("Payment").frame
        drag(from: title.center, to: CGPoint(x: title.midX, y: title.midY + 60), velocity: .slow)
        sleep(1)
        XCTAssertEqual(element("Payment").frame.minY, title.minY, accuracy: 3, "a short drag springs back")
        app.swipeDown(velocity: .fast)
        if element("Payment").exists { drag(from: title.center, to: CGPoint(x: title.midX, y: 850), velocity: .fast) }
        expectGone("Payment")
        // Two resting heights, and a list inside that scrolls only at the top height.
        element("With detents").tap()
        expectShown("Stops")
        sleep(1)
        let middle = element("Stops").frame.minY
        shot("detent-middle")
        drag(from: element("Stops").frame.center, to: CGPoint(x: 200, y: 80), velocity: .default)
        sleep(1)
        let top = element("Stops").frame.minY
        XCTAssertLessThan(top, middle - 100, "the sheet goes up")
        shot("detent-top")
        app.swipeUp()
        sleep(1)
        XCTAssertEqual(element("Stops").frame.minY, top, accuracy: 3, "the header stays while the list scrolls")
        XCTAssertFalse(element("Stop 1").isHittable, "the list scrolled")
        shot("detent-scrolled")
    }

    func testEdges() {
        open("Lab edges")
        let screen = app.frame
        element("Top menu").tap()
        expectShown("Top item 3")
        shot("edge-top-menu")
        XCTAssertLessThanOrEqual(element("Top item 3").frame.maxX, screen.maxX, "the menu stays on screen")
        element("Top item 3").tap()
        expect("Log", "top 3")
        element("Tip").tap()
        expectShown("A tip that is long enough to need two lines")
        shot("edge-tip")
        element("A tip that is long enough to need two lines").tap()
        expectGone("A tip that is long enough to need two lines")
        element("Bottom menu").tap()
        expectShown("Bottom item 0")
        shot("edge-bottom-menu")
        let first = element("Bottom item 0").frame
        XCTAssertGreaterThanOrEqual(first.minY, 40, "the menu stays below the status bar")
        for _ in 0..<3 where !element("Bottom item 13").exists {
            drag(from: CGPoint(x: first.midX, y: first.midY + 220), to: CGPoint(x: first.midX, y: first.midY), velocity: .fast)
            sleep(1)
        }
        element("Bottom item 13").tap()
        expect("Log", "bottom 13", "a long menu scrolls to its last item")
        element("Pop").tap()
        expectShown("At the edge")
        shot("edge-popover")
        element("Got it").tap()
        expect("Log", "got it")
    }

    func testSnackbarQueueAndSwipe() {
        open("Lab snackbars")
        element("One").tap()
        expectShown("First message")
        element("Undo").tap()
        expect("Log", "one ActionPerformed")
        expectGone("First message")
        element("One").tap()
        expectShown("First message")
        sleep(2)
        let bar = element("First message").frame
        drag(from: bar.center, to: CGPoint(x: bar.midX, y: bar.midY - 60), velocity: .fast)
        expectGone("First message")
        shot("snackbar-swiped")
        element("Three in a row").tap()
        for n in 0..<3 { expectShown("Message \(n)", timeout: 8) }
    }

    func testDraggableListReorders() {
        open("Draggable list")
        let order = { ["Airport", "Hotel", "Museum", "Station"].sorted { self.element($0).frame.minY < self.element($1).frame.minY } }
        XCTAssertEqual(order(), ["Airport", "Hotel", "Museum", "Station"])
        let handle = element("Reorder Airport").frame.center
        let target = element("Reorder Museum").frame.center
        drag(from: handle, to: CGPoint(x: target.x, y: target.y + 8), velocity: .slow, hold: 0.6)
        sleep(1)
        XCTAssertEqual(order(), ["Hotel", "Museum", "Airport", "Station"])
        shot("reordered")
        element("Remove Hotel").tap()
        expectGone("Hotel")
    }

    func testBackSwipeAndRotation() {
        open("Calendar")
        element("December 24, 2026").firstMatch.tap()
        XCUIDevice.shared.orientation = .landscapeLeft
        sleep(2)
        shot("calendar-landscape")
        XCTAssertTrue((element("Date").value as? String ?? "").contains("Dec 24, 2026"), "rotation keeps the chosen day")
        XCUIDevice.shared.orientation = .portrait
        sleep(2)
        drag(from: CGPoint(x: 1, y: 400), to: CGPoint(x: 360, y: 400), velocity: .default)
        XCTAssertTrue(element("Dark theme").waitForExistence(timeout: 4), "a swipe from the edge goes back")
        shot("after-back-swipe")
    }

    func testWeeksFollowTheFinger() {
        open("Week calendar")
        let row = element("December 9, 2026").frame.center.y
        let (left, right) = (CGPoint(x: 60, y: row), CGPoint(x: 320, y: row))
        drag(from: left, to: right)
        expectShown("December 6 – December 12, 2026")
        drag(from: right, to: left, velocity: .fast)
        expectShown("December 13 – December 19, 2026")
        sleep(1)
        shot("week-swiped")
        drag(from: right, to: CGPoint(x: right.x - 60, y: row), velocity: .slow)
        sleep(1)
        expectShown("December 13 – December 19, 2026")
        element("December 16, 2026").tap()
        XCTAssertTrue(element("December 16, 2026").isSelected, "a tap after a swipe picks the day")
        element("Next week").tap()
        element("Next week").tap()
        expectShown("December 27, 2026 – January 2, 2027")
        let before = element("Next week").frame.midY
        drag(from: CGPoint(x: 200, y: row), to: CGPoint(x: 200, y: row - 150))
        XCTAssertLessThan(element("Next week").frame.midY, before - 30, "a vertical drag on the days scrolls the page")
    }

    func testTextEntry() {
        open("Text field")
        let name = field("Full name")
        name.tap()
        name.typeText("123 456")
        XCTAssertEqual(name.value as? String, "123 456")
        name.doubleTap()
        sleep(1)
        shot("text-selection")
        element("Clear text").tap()
        XCTAssertNotEqual(name.value as? String, "123 456")
        open("PIN code")
        shot("pin-before")
        let pin = field("Enter the 4-digit code")
        pin.tap()
        pin.typeText("19")
        sleep(1)
        shot("pin-after")
    }

    func testFieldsKeepWhatIsTyped() {
        open("Lab fields")
        let search = field("Search trips")
        search.tap()
        search.typeText("airport\n")
        expect("Query", "airport")
        expect("Searched", "airport")
        XCTAssertTrue(app.keyboards.firstMatch.waitForNonExistence(timeout: 4), "a search closes the keyboard")
        field("Nick").tap()
        field("Nick").typeText("a long nick")
        expect("Nick", "a long nick", "the limit only counts")
        shot("fields-over-limit")
        field("Nick").typeText(XCUIKeyboardKey.delete.rawValue)
        expect("Nick", "a long nic")
        for _ in 0..<3 where !field("Password").isHittable { drag(from: CGPoint(x: 10, y: 450), to: CGPoint(x: 10, y: 250)) }
        sleep(1) // a tap while the page still moves only stops the page
        shot("fields-scrolled")
        field("Password").tap()
        field("Password").typeText("secret1")
        expect("Password", "7")
        element("Show password").tap()
        usleep(500_000)
        XCTAssertEqual(field("Password").value as? String, "secret1", "the eye shows the password")
        shot("fields-password")
        // The keyboard moves the page, so that the field in use stays visible.
        for (name, text, shown) in [("Code", "1x23", "123"), ("Phone", "4155550132", "+1 4155550132"), ("Card", "4242424242424242", "4242424242424242")] {
            let item = field(name)
            for _ in 0..<3 where !item.isHittable { drag(from: CGPoint(x: 10, y: 450), to: CGPoint(x: 10, y: 250)) }
            sleep(1)
            item.tap()
            usleep(700_000)
            XCTAssertLessThanOrEqual(item.frame.maxY, app.keyboards.firstMatch.frame.minY + 1, "\(name) hides behind the keyboard")
            item.typeText(text)
            shot("fields-\(name)")
            app.swipeDown(velocity: .fast)
            app.swipeDown(velocity: .fast)
            expect(name == "Code" ? "Pin" : name, shown)
        }
    }

    func testNavigationPieces() {
        open("Lab navigation")
        element("Next page").firstMatch.tap()
        expect("Page", "2")
        element("Previous page").firstMatch.tap()
        expect("Page", "1")
        let dots = element("Page").frame
        point(dots.midX + 12, dots.midY).tap()
        XCTAssertNotEqual(readout("Dot"), "0", "a tap on a dot turns the page")
        element(startingWith: "Length").tap()
        expect("Sort", "1")
        element(startingWith: "Airport").tap()
        expect("Row", "Airport")
        element("Question 0").tap()
        expectShown("Answer 0")
        element("Question 2").tap()
        expectShown("Answer 2")
        expectGone("Answer 0")
        shot("navigation-pieces")
        app.swipeUp()
        sleep(1)
        shot("navigation-end")
        element(startingWith: "Area 2").tap()
        app.swipeDown()
        expect("Tab", "2")
    }

    func testStackedModalAndDrawer() {
        open("Drawer and full screen modal")
        element("Stacked modal").tap()
        expectShown("Trip details")
        sleep(1)
        shot("modal-stacked")
        let title = element("Trip details").frame
        drag(from: title.center, to: CGPoint(x: title.midX, y: title.midY + 60), velocity: .slow)
        sleep(1)
        XCTAssertEqual(element("Trip details").frame.minY, title.minY, accuracy: 3, "a short drag springs back")
        drag(from: title.center, to: CGPoint(x: title.midX, y: 840), velocity: .fast)
        expectGone("Trip details")
        // After a swipe closed it, it used to open as a scrim alone.
        element("Stacked modal").tap()
        expectShown("Trip details")
        sleep(1)
        XCTAssertEqual(element("Trip details").frame.minY, title.minY, accuracy: 3, "it opens again after a swipe closed it")
        element("Cancel").tap() // The X of a full-screen modal is named "Cancel", as Base gives.
        expectGone("Trip details")
        element("Modal").tap()
        expectShown("Add a card")
        sleep(1)
        shot("modal-full")
        element("Cancel").tap()
        expectGone("Add a card")
        element("Drawer").tap()
        expectShown("Filters")
        sleep(1)
        shot("drawer")
        point(200, 600).tap()
        sleep(1)
        XCTAssertTrue(element("Filters").exists, "a tap on the drawer itself does nothing")
        element("Close").tap()
        expectGone("Filters")
    }

    func testSheetThatLeavesTheScreenUsable() {
        open("Sheet over a map")
        expectShown("Nearby")
        sleep(1)
        shot("sheet-not-modal")
        element("Map button").tap()
        expect("Taps", "1", "the map behind stays usable")
        let title = element("Nearby").frame
        drag(from: title.center, to: CGPoint(x: title.midX, y: 300), velocity: .default)
        sleep(1)
        XCTAssertLessThan(element("Nearby").frame.minY, title.minY - 100, "the sheet goes up")
        shot("sheet-not-modal-up")
    }

    func testPopoversAndTips() {
        open("Tooltip and popover")
        element("Spotlight").tap()
        expectShown("New: pay together")
        sleep(1)
        shot("popover-spotlight")
        element("Got it").tap()
        expectGone("New: pay together")
        element("With a chevron").tap()
        expectShown("Your friends see where you are")
        sleep(1)
        shot("tip-button")
        element("Open sharing settings").tap()
        expectGone("Your friends see where you are")
    }

    func testOpenSurfacesSurviveTheSystem() {
        open("Lab stack")
        element("Open sheet").tap()
        expectShown("Trip name")
        XCUIDevice.shared.orientation = .landscapeLeft
        sleep(2)
        shot("system-sheet-landscape")
        XCTAssertTrue(element("Edit trip").exists, "the sheet stays open when the phone turns")
        XCUIDevice.shared.orientation = .portrait
        sleep(1)
        XCUIDevice.shared.press(.home)
        sleep(1)
        app.activate()
        sleep(1)
        expectShown("Edit trip")
        if #available(iOS 15.0, *) {
            XCUIDevice.shared.appearance = .dark
            sleep(1)
            shot("system-sheet-dark")
            XCUIDevice.shared.appearance = .light
        }
        element("Sheet menu").tap()
        expectShown("Duplicate")
        XCUIDevice.shared.orientation = .landscapeLeft
        sleep(2)
        shot("system-menu-landscape")
        XCUIDevice.shared.orientation = .portrait
        sleep(1)
        XCTAssertEqual(app.state, .runningForeground)
    }

    func testSeveralFingers() {
        open("Lab scroll")
        element("Volume").pinch(withScale: 1.5, velocity: 1)
        element("Slide to start").twoFingerTap()
        element("Hour").rotate(1, withVelocity: 1)
        XCTAssertEqual(app.state, .runningForeground, "gestures with two fingers do no harm")
        open("Lab taps")
        element("Count").twoFingerTap()
        XCTAssertLessThanOrEqual(Int(readout("Taps")) ?? 9, 1, "two fingers are at most one tap")
    }
}
