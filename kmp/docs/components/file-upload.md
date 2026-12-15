# File upload

Lets people add one or more files and shows how far each one is. Code: `FileUpload`, `FileUploadItem` and `FileUploadMedia` in
`io.baseui.components`. Base status: current, v1.0. Also called file drop, file input, drop zone.

Source: https://base.uber.com/6d2425e9f/p/5555b5-file-upload

## Use it for

- Photos and videos: a damaged car, a missing item, a menu, a product.
- Files that belong to a form: a receipt, a license, a logo, a document.
- A profile picture.

## Use something else

| Need | Use |
|---|---|
| Typing a long answer | `TextArea`, see [Text field](text-field.md) |
| Showing a picture of a person that is already there | [Avatar](avatar.md) |
| Progress of something that is not a file | [Progress bar](progress-bar.md), [Progress circle](progress-circle.md) |

## Code

The library draws the buttons and the files. It does not open the file picker or the camera: do that in `onUpload` and
`onCapture` with the API of the platform.

```kotlin
// top level
class Attachment(val id: String, val name: String, val size: String, val status: UploadStatus, val progress: Float? = null)

@Composable
fun Receipts(files: List<Attachment>, onPick: () -> Unit, onPhoto: () -> Unit, onRemove: (Attachment) -> Unit, onRetry: (Attachment) -> Unit) {
    Column {
        FileUpload(
            onUpload = onPick,
            label = "Receipts",
            hint = "JPG, PNG or PDF. Up to 5 files, 10 MB each",
            onCapture = onPhoto,
            captureText = "Take photo",
            enabled = files.size < 5,
        )
        Column(Modifier.padding(horizontal = 16.dp).border(2.dp, BaseTheme.colors.borderOpaque, BaseRadius.radius16)) {
            files.forEachIndexed { index, file ->
                if (index > 0) Divider()
                FileUploadItem(
                    name = file.name,
                    onRemove = { onRemove(file) },
                    description = file.size,
                    status = file.status,
                    progress = file.progress,
                    message = if (file.status == UploadStatus.Error) "No connection" else "Uploaded",
                    onRetry = { onRetry(file) },
                )
            }
        }
    }
}
```

- `status` of `FileUpload` is a `FieldStatus`: use `Error` with a `hint` when people picked too many files or the wrong kind.
- `message` takes the place of `description` after success and after an error. "Upload successful" and "Couldn't upload" by default.
- `preview` adds a thumbnail, cropped to 64 x 64: `preview = { Image(photo, null, contentScale = ContentScale.Crop) }`.
- `onClick` opens the file, `selected = true` marks the one that is open. `enabled = false` locks an item.

One file only: the file takes the place of the buttons, and label and hint stay.

```kotlin
var contract by remember { mutableStateOf<String?>(null) }
val file = contract

if (file == null) {
    FileUpload(onUpload = { contract = "contract.pdf" }, label = "Contract", hint = "One PDF, up to 10 MB")
} else {
    FormControl(label = "Contract", modifier = Modifier.padding(16.dp), hint = "One PDF, up to 10 MB") {
        Box(Modifier.border(2.dp, BaseTheme.colors.borderOpaque, BaseRadius.radius16)) {
            FileUploadItem(file, onRemove = { contract = null }, status = UploadStatus.Success)
        }
    }
}
```

## Anatomy

1. Label: what the files are for.
2. Action zone: the buttons.
3. Hint: formats, size and number of files.
4. Added files, below.

`FileUploadItem`, from start to end: artwork (optional), name (required) with a description or message below it (optional), one or
two action buttons (required).

## Variants

Action zone:

| Variant | Build it with |
|---|---|
| Two round buttons, "Upload" and "Capture" | `FileUpload` with `onCapture` |
| One round button | `FileUpload` |
| "Upload" across the width and a square icon button for the camera or a link, 8 apart | `FileUpload(stretched = true)` with `onCapture`. `captureIcon` is its icon, a camera by default; `captureText` is only spoken |
| Drop zone | Web only: files are dragged into a gray box that also holds a button |

Files:

| | List item, standard | List item, compact | Media item |
|---|---|---|---|
| Shows | artwork, name, size, state as text, one or two actions | name, state as icon, one action | the picture, one action on top |
| Use it when | name, format, size or state matter as much as the picture | there are many documents, or the state needs no text | the picture is what counts: menus, products, vehicles |
| File name | yes | yes | no |
| Size of the preview | fixed, 64 | none | free |
| Code | `FileUploadItem` | `FileUploadItem(compact = true)` | `FileUploadMedia` |

A grid of pictures. The width of the item comes from `modifier`; `aspectRatio = 4f / 3f` makes it wider than high:

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

class Photo(val picture: Painter, val status: UploadStatus, val progress: Float? = null)

@Composable
fun PhotoGrid(photos: List<Photo>, onRemove: (Int) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        photos.withIndex().chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (index, photo) ->
                    FileUploadMedia(
                        name = "Photo ${index + 1}", // spoken, also in the name of the button
                        onRemove = { onRemove(index) }, // stops the upload while it runs
                        modifier = Modifier.weight(1f),
                        status = photo.status,
                        progress = photo.progress,
                    ) { Image(photo.picture, contentDescription = null, contentScale = ContentScale.Crop) }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
```

## Rules

- MUST say in the hint, before people pick a file, which files are accepted: format, size, number, and dimensions for pictures. MUST
  NOT write something vague such as "Add valid files".
- MUST use singular words when one file is allowed, and give the maximum number when several are.
- SHOULD have one file upload per screen. When a screen really needs more, each MUST have a label and a hint of its own.
- MUST NOT add several file uploads for files that belong together. Use one that takes several files.
- SHOULD show the progress of each file while it uploads, such as with a progress bar or a status message, then its success or
  error.
- MUST show an error when a file does not meet the requirements, or when there are more files than allowed.
- SHOULD let people retry a failed file and remove every file, as all of Base's state pictures do (the library's own rule).
- SHOULD use list items with artwork for files with data that matters. For documents full of text a preview does not help: leave
  `preview` out.
- SHOULD use large previews when people must check that the picture is sharp and shows what is needed.
- SHOULD NOT show a large preview of private data, such as an ID. Others may look at the screen.

Several files:

| Layout | For | Details |
|---|---|---|
| List | list items | one box around all items: outline 2 in `borderOpaque`, corners 16 |
| Grid | media items | 2 or 3 in a row, never more than 3 on a phone, all the same size, 8 apart |
| Carousel | media items, when height is short | scrolls sideways, 8 apart. At least 16 of the next item stays visible |

## Specs

Action zone:

| Part | Value |
|---|---|
| Space to the screen edge | 16, built in |
| Label to buttons, buttons to hint | 16 |
| Between two buttons | 8 |
| Button | 48 high, fully round, icon at the start |
| Button color | fill `backgroundTertiary`, text and icon `contentPrimary` |
| Label, hint | like a [text field](text-field.md): label `contentPrimary`, hint `contentTertiary` |

Standard list item, 96 high with artwork. Without it at least 72 in the library:

| Part | Value |
|---|---|
| Padding | 16 at the start, top and bottom. At the end 8 to the touch target of the action; 16 with two actions |
| Artwork | 64 x 64, corners 8 |
| Artwork to text | 16 |
| Text to the action | 8 to its touch target (14 to the visible button). With two actions 4, and 4 between their touch targets |
| Name to description | 4 |
| Progress bar | 4 thick, between name and description, 4 to both |
| State icon | 14, before the message |
| Action | round, 36, in a touch target of 48. Fill `backgroundTertiary`, icon `contentPrimary` |
| On error | two actions: retry and delete |

Compact list item, 52 high: padding 16, name, a state icon or a progress circle of 24, then the action (36 in a touch target of 48).

Media item: square (1:1) by default, or 4:3. Corners 16, a round button of 36 in the center.

## States

| State | Standard | Compact | Media |
|---|---|---|---|
| Page is loading | [placeholders](placeholder.md) on `backgroundSecondary` | same | placeholder |
| Uploading | artwork filled gray with an outline of 2 in `borderTransparent`, progress bar | progress circle before the action | fill `backgroundPrimary`, outline 3 in `borderTransparent`, progress circle of 36 with a cancel button in it |
| Success | message and icon `contentPositive` | check icon `contentPositive` before the action | the picture with its button |
| Error | artwork: fill `backgroundNegativeLight`, outline 2 in `borderNegative`; message and icon `contentNegative` | error icon `contentNegative`; the action is retry | fill `backgroundPrimary`, outline 3 in `borderNegative`, error icon `contentNegative` in the top end corner |
| Selected | outline 3 in `borderSelected` | same | same |
| Pressed | black 8% on top | same | - |
| Focused | outline 3 in `borderAccent` | same | same |
| Disabled | all faded | text and icon `contentStateDisabled`, button `backgroundStateDisabled` | picture at 40% opacity, icon and button as for compact |

- The action zone itself: `FieldStatus.Error` and `Success` color the hint and its icon. Disabled fades label, hint and buttons.
- Not in the library: the loading view of the items. Build it with placeholders of the same size.

## Behavior

- "Upload" opens the files or photos of the device, "Capture" the camera or scanner.
- The file appears in the list as soon as it is picked. The upload starts by itself; a step in between to confirm or crop is fine.
- `progress` goes from 0 to 1. Pass `null` while it is unknown.
- A long file name is cut in the middle, so that the ending stays: "insurance-poli...2026.pdf".
- A failed compact item shows retry in place of delete, as long as `onRetry` is set. The standard one shows both.
- The preview is hidden while the file uploads and after an error.

## Accessibility

- The site has no screen reader spec for this component. The library does this:
- "Upload successful" and "Couldn't upload" are announced when they appear.
- Name and description are read in one go, "receipt.pdf, 1.2 MB", then the buttons.
- The delete button is read as "Remove" with the file name, so that people know which file goes. While a picture uploads, its button
  says "Cancel the upload of" and the name.
- All words come from `BaseStrings` (`upload`, `capture`, `uploadSuccessful`, `uploadFailed`, `retry`, `cancelUpload`, `remove`): translate them
  once with `BaseTheme(strings = ...)`.
- `name` of a media item MUST say what the picture shows, or at least which one it is: "Photo 2". The picture itself then has
  `contentDescription = null`.
- With several failed files, SHOULD say in `retryLabel` which one: "Retry receipt.pdf".
