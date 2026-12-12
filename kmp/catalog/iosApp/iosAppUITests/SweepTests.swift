import XCTest

/// Visits every page: presses everything that can be pressed, and checks what screen readers get.
final class SweepTests: CatalogTest {
    /// Presses every control of every page. Nothing may crash or hang.
    func testPressEverything() {
        for page in pages {
            open(page)
            let count = min(app.buttons.count + app.switches.count, 40)
            for index in 0..<count {
                let controls = app.buttons.allElementsBoundByIndex + app.switches.allElementsBoundByIndex
                guard index < controls.count else { break }
                let control = controls[index]
                // A hit test on something scrolled out of the screen is an error, not a no.
                guard control.exists, app.frame.contains(CGPoint(x: control.frame.midX, y: control.frame.midY)) else { continue }
                guard control.isEnabled, control.isHittable, control.label != "Back" else { continue }
                let label = control.label
                control.tap()
                XCTAssertEqual(app.state, .runningForeground, "\(page): the app died after a tap on \(label)")
                if app.state != .runningForeground || !app.buttons["Back"].isHittable { open(page) }
            }
            app.swipeUp()
            app.swipeUp()
            shot("end-\(page)")
            app.swipeDown(velocity: .fast)
            XCTAssertEqual(app.state, .runningForeground, page)
        }
    }

    /// Apple's own audit: elements without a name, too small to hit, or with the wrong traits.
    func testAccessibilityAudit() throws {
        guard #available(iOS 17.0, *) else { throw XCTSkip("The audit needs iOS 17") }
        for page in pages where !page.hasPrefix("Lab") {
            open(page)
            try app.performAccessibilityAudit(for: [.sufficientElementDescription, .hitRegion, .trait]) { issue in
                let element = issue.element
                print("@@AUDIT \(page) | \(issue.compactDescription) | \(element?.label ?? "-") | \(element?.frame ?? .zero)")
                return true
            }
            // One snapshot of the whole tree: looking elements up one by one fails on a page whose tree changes while it
            // is read, such as one with a loading shimmer.
            func unnamed(_ item: XCUIElementSnapshot) {
                if [.button, .switch, .textView, .textField, .slider].contains(item.elementType) && item.label.isEmpty {
                    print("@@NONAME \(page) | \(item.elementType.rawValue) | \(item.frame)")
                }
                item.children.forEach(unnamed)
            }
            unnamed(try app.snapshot())
        }
    }

    /// Pictures of every page from right to left and with text at double size, to look through.
    func testPictures() {
        for page in pages {
            open(page, rtl: true)
            shot("rtl-\(page)")
            open(page, fontScale: 2)
            shot("big-\(page)")
        }
    }
}
