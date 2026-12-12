import XCTest

/// Opens catalog pages and talks to Compose through the accessibility tree, the way VoiceOver does.
class CatalogTest: XCTestCase {
    let app = XCUIApplication()

    override func setUp() {
        continueAfterFailure = true
        XCUIDevice.shared.orientation = .portrait
    }

    func open(_ page: String, rtl: Bool = false, fontScale: Double = 1) {
        app.launchArguments = ["-page", page, "-rtl", rtl ? "YES" : "NO", "-fontScale", "\(fontScale)"]
        app.launch()
        XCTAssertTrue(app.buttons["Back"].waitForExistence(timeout: 15), "\(page) did not open")
    }

    /// The element that a screen reader announces as `label`.
    func element(_ label: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", label)).firstMatch
    }

    func element(startingWith label: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label BEGINSWITH %@", label)).firstMatch
    }

    /// The text field whose spoken name starts with `label`. A hint may follow the label.
    func field(_ label: String) -> XCUIElement {
        app.descendants(matching: .any)
            .matching(NSPredicate(format: "elementType IN %@ AND label BEGINSWITH %@", Self.fieldTypes, label)).firstMatch
    }

    private static let fieldTypes = [XCUIElement.ElementType.textField, .textView, .secureTextField, .searchField].map(\.rawValue)

    /// Taps an element where it is, also when the system thinks that it cannot be hit.
    func touch(_ element: XCUIElement) {
        let frame = element.frame
        guard frame.midX.isFinite, frame.midY.isFinite else { return }
        point(frame.midX, frame.midY).tap()
    }

    /// The value of a Lab readout, such as "3" for "Taps: 3".
    func readout(_ name: String) -> String {
        let text = element(startingWith: "\(name): ")
        return text.exists ? String(text.label.dropFirst(name.count + 2)) : "<none>"
    }

    func expect(_ name: String, _ value: String, _ message: String = "", file: StaticString = #filePath, line: UInt = #line) {
        let deadline = Date().addingTimeInterval(4)
        while readout(name) != value, Date() < deadline { usleep(150_000) }
        XCTAssertEqual(readout(name), value, message, file: file, line: line)
    }

    func expectGone(_ label: String, file: StaticString = #filePath, line: UInt = #line) {
        let deadline = Date().addingTimeInterval(4)
        while element(label).exists, Date() < deadline { usleep(150_000) }
        XCTAssertFalse(element(label).exists, "\(label) is still there", file: file, line: line)
    }

    func expectShown(_ label: String, timeout: Double = 4, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertTrue(element(label).waitForExistence(timeout: timeout), "\(label) did not show", file: file, line: line)
    }

    func point(_ x: CGFloat, _ y: CGFloat) -> XCUICoordinate {
        app.coordinate(withNormalizedOffset: .zero).withOffset(CGVector(dx: x, dy: y))
    }

    func drag(from: CGPoint, to: CGPoint, velocity: XCUIGestureVelocity = .default, hold: Double = 0.05) {
        point(from.x, from.y).press(forDuration: hold, thenDragTo: point(to.x, to.y), withVelocity: velocity, thenHoldForDuration: 0.1)
    }

    /// Saves a screenshot to $SHOTS (pass it as TEST_RUNNER_SHOTS=/folder to xcodebuild).
    func shot(_ name: String) {
        let shot = app.screenshot()
        guard let folder = ProcessInfo.processInfo.environment["SHOTS"] else {
            let attachment = XCTAttachment(screenshot: shot)
            attachment.name = name
            add(attachment)
            return
        }
        try? FileManager.default.createDirectory(atPath: folder, withIntermediateDirectories: true)
        try? shot.pngRepresentation.write(to: URL(fileURLWithPath: "\(folder)/\(name).png"))
    }
}

extension CGRect {
    var center: CGPoint { CGPoint(x: midX, y: midY) }
}
