Here's everything from the SOP in text form:

---

# SHILPA-KALA — Standard Operating Procedure
**SOP v1.0 | Android App | April 2026**

---

## 1. PROJECT OVERVIEW

Shilpa-Kala is a native Android app that helps rural artisans in Karnataka (Channapatna, Kinnala) take professional product photos without any photography skills, studio, or designer. The app guides them to capture, brand, and share catalog-quality photos directly from their phone.

**Core Goals:**
- **Economic Empowerment** — Let artisans charge premium prices through professional visual branding
- **Digital Literacy** — Intuitive enough for basic smartphone users
- **Brand India** — Consistent "Handmade in Karnataka" identity across all products

**In Scope:** Native Android (Kotlin), CameraX, Bitmap compositing, Local storage, Share Intent, Artisan input form, Preloaded branding asset

**Out of Scope (v1):** Backend/cloud, Login/auth, Payments, iOS, Internet requirement, Multi-language

---

## 2. SCREEN INVENTORY

| ID | Screen Name | Purpose |
|---|---|---|
| SCR-01 | Splash / Onboarding | App launch, brand intro, one-time name setup |
| SCR-02 | Home Dashboard | Entry point — start capture or view gallery |
| SCR-03 | Camera Capture | Live camera with product alignment overlay |
| SCR-04 | Background & Brand Editor | Apply clean bg + "Handmade in Karnataka" stamp |
| SCR-05 | Product Details Input | Enter name, wood type, price |
| SCR-06 | Preview & Finalize | Review final branded photo before saving |
| SCR-07 | Gallery & Share | View saved photos, share via WhatsApp/FB/IG |

---

## 3. SCREEN-BY-SCREEN PROMPTS

---

### SCR-01 — Splash / Onboarding Screen

**Purpose:** Introduce the app on first launch. Collect artisan's name for personalised branding on all future photos.

**User Goal:** Understand what the app does and complete a one-time name setup.

**UI Elements:**
- App Logo + Name — Centred "Shilpa-Kala" logo with tagline "Your Craft. Your Brand."
- Tagline — "Professional Product Photos for Every Artisan"
- Artisan Name Field — EditText, placeholder: "Enter your name (e.g., Raju Karigar)"
- Get Started Button — Large, full-width, Primary. Disabled until name has 2+ characters
- Skip Link — Small TextButton, only shown on re-opens (not first launch)

**Behaviour:**
- Shown only on first launch. On re-launch if name is saved, auto-navigate to SCR-02 after 1.5s
- Artisan name persisted in SharedPreferences, pre-filled on future visits
- Keyboard auto-focuses name field after logo animation
- No internet required

**Transitions:**
- Tap "Get Started" → SCR-02 Home Dashboard (passes: artisan_name)
- Re-launch with name already saved → SCR-02 auto after 1.5s splash

**Developer Prompt:**
```
Build an Android Splash/Onboarding screen in Kotlin using Jetpack Compose.
Layout: Full-screen. Background: warm cream (#FDF6EC). Centered column layout.
Top: App logo (drawable/ic_shilpakala) at 120dp, followed by app name 'Shilpa-Kala'
  in bold 28sp, color #3B1F0A. Tagline below in 14sp, color #C9A86C.
Middle: OutlinedTextField for artisan name. Placeholder: 'Your name (e.g. Raju Karigar)'.
  On focus, border turns saffron (#E8640A).
Bottom: Full-width ElevatedButton 'Get Started', color #E8640A.
  Disabled state: grey. Enabled only when name.length >= 2.
On button click: save name to SharedPreferences key 'artisan_name',
  then navigate to HomeScreen using NavController.
First-launch detection: if SharedPreferences 'artisan_name' is non-empty, skip to HomeScreen.
No network calls. No login. No backend.
```

**Dev Notes:**
- Use SharedPreferences (or DataStore) to persist artisan_name
- Use SplashScreen API for Android 12+ compliance
- ViewModel: OnboardingViewModel holds nameState and isNameValid LiveData

---

### SCR-02 — Home Dashboard Screen

**Purpose:** Central hub. Allows artisan to begin a new product photo session or access previously saved photos.

**User Goal:** Quickly decide whether to take a new product photo or review/share previous ones.

**UI Elements:**
- Top App Bar — Title "Shilpa-Kala", right icon: Settings (to edit artisan name)
- Welcome Banner — "Namaste, [Artisan Name]! Ready to showcase your craft?"
- Start Capture Button — Large primary. Icon: camera. Label: "New Product Photo". Full-width, saffron
- My Gallery Button — Outlined secondary. Icon: photo library. Label: "My Gallery". Full-width
- Recent Photos Strip — Horizontal RecyclerView, last 3 branded photos as thumbnails
- Tip Card — Rotating tip: "Place your product on a plain surface for best results"

**Behaviour:**
- If no photos yet, hide Recent Photos strip and show placeholder: "Your branded photos will appear here"
- Artisan name pulled from SharedPreferences
- Settings icon opens an in-app screen to edit artisan name
- Recent photos loaded from Shilpa-Kala local folder via MediaStore

**Transitions:**
- Tap "New Product Photo" → SCR-03 Camera Capture
- Tap "My Gallery" → SCR-07 Gallery & Share
- Tap a recent photo thumbnail → SCR-07 Gallery & Share (passes: selected_photo_uri)
- Tap Settings → Settings screen (passes: artisan_name, editable)

**Developer Prompt:**
```
Build a Home Dashboard screen in Kotlin Jetpack Compose.
TopAppBar: title 'Shilpa-Kala' bold, saffron. Right: IconButton (settings icon).
Body — vertical Column with padding 16dp:
  1. Greeting Card: rounded 12dp, background #FDF6EC, border #DDB97A.
     Text: 'Namaste, {artisanName}! Ready to showcase your craft?' — 16sp bold.
  2. Spacer 20dp.
  3. ElevatedButton 'New Product Photo' — full width, 56dp height, bg #E8640A,
     white text, camera icon left. onClick -> navigate to CameraScreen.
  4. Spacer 12dp.
  5. OutlinedButton 'My Gallery' — full width, 56dp height, saffron border,
     photo library icon left. onClick -> navigate to GalleryScreen.
  6. Spacer 20dp.
  7. If recentPhotos.isNotEmpty(): Text 'Recent Photos' 14sp bold #3B1F0A,
     then LazyRow of last 3 photos as 90x90dp rounded ImageViews.
  8. Tip Card at bottom with rotating tip strings.
Load artisan_name from SharedPreferences.
Load recent photos via MediaStore query sorted by DATE_MODIFIED DESC, limit 3.
```

**Dev Notes:**
- HomeViewModel: exposes artisanName (StateFlow) and recentPhotos (StateFlow<List<Uri>>)
- MediaStore: filter by relative_path containing "Shilpa-Kala", sort DATE_MODIFIED DESC, limit 3

---

### SCR-03 — Camera Capture Screen

**Purpose:** Guided camera experience with a product alignment overlay so the artisan captures a well-framed photo of their craft item.

**User Goal:** Align craft item within the dashed guide and tap once to capture.

**UI Elements:**
- Camera Preview — CameraX PreviewView, full-screen, rear camera
- Alignment Overlay — Custom Canvas View. Semi-transparent dashed rectangle guide, centred, square
- Shutter Button — Large circle FAB at bottom-centre. Saffron. Camera icon
- Back Button — Top-left. Navigates to SCR-02 with discard confirmation
- Guide Text — "Align your product inside the box" in white, below overlay box
- Flash Toggle — Top-right. Toggles flash. Icon reflects state

**Behaviour:**
- Request CAMERA permission on entry. Show rationale dialog if denied
- Overlay drawn as a Custom View on top of CameraX PreviewView — does not block camera feed
- Shutter triggers CameraX ImageCapture.takePicture(), saves to temp file
- Brief white flash animation after capture, then navigate to SCR-04
- Back button shows dialog: "Discard photo? Your progress will be lost." — Cancel/Discard
- Screen orientation locked to portrait

**Transitions:**
- Tap Shutter → SCR-04 Brand Editor (passes: captured_image_uri)
- Tap Back / Discard confirmed → SCR-02 Home Dashboard (temp file discarded)

**Developer Prompt:**
```
Build a CameraScreen in Kotlin using Jetpack CameraX and Compose.
Structure: Box layout, full screen, dark background.
Layer 1 (bottom): AndroidView wrapping CameraX PreviewView. Fill max size.
Layer 2 (overlay): Custom Canvas-based Composable drawn on top.
  Draw: semi-transparent black scrim outside guide box (alpha 0.35).
  Draw: dashed rectangle outline, stroke #E8640A, dash interval 12dp/6dp,
    strokeWidth 2.5dp, centred, size = 70% of screen width (square).
  Below box: Text 'Align your product inside the box', white, 12sp.
Layer 3 (controls):
  Top bar: back arrow (top-left), flash toggle (top-right), both white icons.
  Bottom: Shutter FAB — 72dp circle, bg #E8640A, white camera icon,
    centred horizontally, 32dp from bottom.
CameraX setup: bind to lifecycle, use ImageCapture use-case.
On shutter: takePicture() -> save to app cache dir -> navigate to BrandEditorScreen
  passing the Uri as NavArg.
Permission: request CAMERA at screen entry using rememberLauncherForActivityResult.
```

**Dev Notes:**
- Lock orientation: ActivityInfo.SCREEN_ORIENTATION_PORTRAIT in AndroidManifest
- CameraViewModel: holds imageCapture UseCase, flashMode state
- Temp file path: `context.cacheDir / "shilpakala_temp_${System.currentTimeMillis()}.jpg"`
- Clean up temp file if user discards from SCR-04

---

### SCR-04 — Background & Brand Editor Screen

**Purpose:** Automatically apply a clean professional background and overlay the "Handmade in Karnataka" branding stamp, transforming the raw photo into a catalog-grade image.

**User Goal:** Select a background style and confirm branding looks correct before adding product details.

**UI Elements:**
- Image Preview — Large ImageView showing composited image with selected background. Updates live
- Background Style Selector — Horizontal chips: White, Cream, Wooden Texture, Dark Charcoal. Selected = saffron border
- Brand Stamp Preview — "Handmade in Karnataka" logo + artisan name shown on image corner
- Brand Position Toggle — 4 toggle buttons for corners (TL, TR, BL, BR)
- Continue Button — "Add Product Details". Full-width, saffron. → SCR-05
- Retake Button — TextButton "Retake Photo". → SCR-03

**Behaviour:**
- On entry: auto-apply default background (White/Cream) via Bitmap compositing
- Background swap happens live when user taps a chip
- Brand stamp always applied in v1, cannot be removed
- Stamp = "Handmade in Karnataka" logo PNG + artisan name from SharedPreferences
- Bitmap compositing: load captured image → create new Bitmap → drawBitmap (bg) → drawBitmap (product) → drawBitmap (logo) → drawText (name)
- Compositing runs on Dispatchers.IO (background coroutine)

**Transitions:**
- Tap "Add Product Details" → SCR-05 Product Details (passes: branded_image_bitmap/uri)
- Tap "Retake Photo" → SCR-03 Camera Capture (current image discarded)

**Developer Prompt:**
```
Build a BrandEditorScreen in Kotlin Jetpack Compose.
Receive: capturedImageUri (NavArg).
State: selectedBg (enum: WHITE, CREAM, WOOD, CHARCOAL), stampPosition (enum: TL, TR, BL, BR).
Layout — vertical Column:
  1. Large Image preview (fill width, 1:1 ratio) showing composited bitmap. Updates on state change.
  2. Label 'Background Style', then LazyRow of 4 Chips:
     [White] [Cream] [Wood Texture] [Charcoal] — selected chip has saffron border.
  3. Label 'Brand Stamp Position', then 2x2 grid of corner toggle buttons.
  4. OutlinedButton 'Retake Photo' — full width, neutral.
  5. ElevatedButton 'Add Product Details' — full width, saffron.
Bitmap compositing (viewModelScope + Dispatchers.IO):
  a. Load captured image as Bitmap.
  b. Create new Bitmap same size, draw chosen background color/texture.
  c. Draw product bitmap centred on background.
  d. Draw 'Handmade in Karnataka' logo PNG (from drawable) at selected corner.
  e. Draw artisan name text using Paint.setTypeface(Typeface.DEFAULT_BOLD).
  f. Post result to UI via StateFlow<Bitmap?>.
```

**Dev Notes:**
- Background textures stored as drawables: bg_white.png, bg_cream.png, bg_wood.png, bg_charcoal.png
- Logo asset: ic_handmade_karnataka.png — minimum 200x200px
- Save composited bitmap to temp file before passing to SCR-05
- Optional stretch goal: ML Kit Selfie Segmentation for auto background removal

---

### SCR-05 — Product Details Input Screen

**Purpose:** Collect product name, wood type, and price to render as a clean price-tag label on the final branded photo.

**User Goal:** Fill in product details and proceed to preview the final photo.

**UI Elements:**
- Mini Image Preview — Small thumbnail of branded image at top (reminds artisan which product)
- Product Name Field — OutlinedTextField. Placeholder: "e.g., Dancing Gombe Doll". Required
- Wood Type Field — OutlinedTextField / Dropdown. Options: Soft Wood, Teak, Rosewood, Other. Required
- Price Field — OutlinedTextField (numeric). Placeholder: "₹0.00". Required
- Preview Button — "Preview Photo". Full-width, saffron. → SCR-06
- Back Button — Top App Bar back arrow. → SCR-04 (details preserved in ViewModel)

**Behaviour:**
- All three fields required. "Preview Photo" disabled until all are filled
- Price field: numeric keyboard, must be a positive number
- Wood Type: ExposedDropdownMenu recommended for consistency
- State preserved in ViewModel — if user goes back to SCR-04 and returns, details are retained
- Artisan name is NOT entered here — it comes from SharedPreferences

**Transitions:**
- Tap "Preview Photo" → SCR-06 Preview & Finalize (passes: product_name, wood_type, price)
- Tap Back → SCR-04 Brand Editor (ViewModel retains state)

**Developer Prompt:**
```
Build a ProductDetailsScreen in Kotlin Jetpack Compose.
Receive: brandedImageUri (NavArg from SCR-04).
ViewModel: ProductDetailsViewModel holds productName, woodType, price as MutableStateFlows.
Layout — vertical Column with padding 16dp, verticalScroll enabled:
  1. Small Image preview (120dp height, fill width, rounded 8dp) — branded image thumbnail.
  2. Spacer 20dp.
  3. OutlinedTextField for productName. Label: 'Product Name'.
     Placeholder: 'e.g., Dancing Gombe Doll'. singleLine. Max 50 chars.
  4. Spacer 12dp.
  5. ExposedDropdownMenuBox for woodType.
     Options: ['Soft Wood', 'Teak', 'Rosewood', 'Sandalwood', 'Other'].
  6. Spacer 12dp.
  7. OutlinedTextField for price. Label: 'Price (INR ₹)'.
     keyboardType = KeyboardType.Number. Show error if value <= 0.
  8. Spacer 24dp.
  9. ElevatedButton 'Preview Photo' — full width, saffron.
     Enabled only when: productName.isNotBlank() && woodType selected && price > 0.
On click: navigate to PreviewScreen with all values as NavArgs.
```

**Dev Notes:**
- ViewModel scoped to the NavGraph, not just the screen, so state survives back-navigation
- Price validation: show helper error text if non-numeric or zero
- Wood type options stored in res/values/arrays.xml as a string array

---

### SCR-06 — Preview & Finalize Screen

**Purpose:** Show the complete final branded product photo (background + brand stamp + price tag) before saving to device storage.

**User Goal:** Review the final photo and save it with one tap.

**UI Elements:**
- Full-Size Preview — Final composited Bitmap, full width, pinch-to-zoom supported
- Price Tag Overlay — Rendered on Bitmap: Product Name, Wood Type, ₹ Price. Luxury catalog tag style
- Save to Gallery Button — "Save Photo". Full-width, saffron. Saves to /Shilpa-Kala/ folder
- Edit Details Button — "Edit Details". Outlined. → SCR-05 with state preserved
- Retake Photo Button — TextButton. → SCR-03. Shows confirmation dialog
- Success Snackbar — "Photo saved to Shilpa-Kala gallery! Tap to view." shown after save

**Behaviour:**
- On entry: render final Bitmap by compositing branded image + price tag overlay (run on Dispatchers.IO)
- Price tag: white rounded rectangle with product name (bold), wood type (italic), price (large, saffron ₹)
- Save uses MediaStore.Images API (Android 10+) or File API (older)
- After successful save: Snackbar shown, then auto-navigate to SCR-07 after 1.5s
- "Retake Photo" shows confirmation: "This will discard all your work. Are you sure?" — Cancel/Retake
- Pinch-to-zoom for artisan to inspect quality

**Transitions:**
- Tap "Save Photo" (success) → SCR-07 Gallery & Share (passes: saved_photo_uri)
- Tap "Edit Details" → SCR-05 Product Details (ViewModel state retained)
- Tap "Retake Photo" (confirmed) → SCR-03 Camera Capture (all state discarded)

**Developer Prompt:**
```
Build a PreviewScreen in Kotlin Jetpack Compose.
Receive: brandedImageUri, productName, woodType, price (NavArgs).
ViewModel: PreviewViewModel — compose final bitmap in viewModelScope (Dispatchers.IO):
  a. Load branded image bitmap.
  b. Create price-tag overlay: white rounded rectangle (bottom corner of choice),
     draw productName bold 16sp, woodType italic 12sp, '₹{price}' bold 22sp saffron.
  c. Composite price-tag onto branded image.
  d. Expose finalBitmap: StateFlow<Bitmap?> to UI.
Layout:
  Box layout full screen:
  1. Large zoomable Image (transformable modifier for pinch-to-zoom).
  2. Sticky bottom action bar:
     Row: [Retake TextButton] [Edit Details OutlinedButton] [Save ElevatedButton (saffron)]
Save action:
  Android 10+: ContentValues + MediaStore.Images.Media.EXTERNAL_CONTENT_URI.
    RELATIVE_PATH = 'Pictures/Shilpa-Kala'.
  Show CircularProgressIndicator while saving.
  On success: show Snackbar 'Saved!' then navigate to GalleryScreen after 1.5s delay.
  On failure: show error Snackbar with retry option.
```

**Dev Notes:**
- Final Bitmap rendering always on Dispatchers.IO, never on main thread
- MediaStore save: use withContext(Dispatchers.IO), handle IOException
- Android < 10: use Environment.getExternalStoragePublicDirectory(DIRECTORY_PICTURES) + "Shilpa-Kala"
- Bitmap compression: JPEG quality 92

---

### SCR-07 — Gallery & Share Screen

**Purpose:** Display all branded product photos saved in the Shilpa-Kala local folder, and allow sharing to WhatsApp, Facebook, Instagram, or any app via Android's native share sheet.

**User Goal:** View their portfolio of branded photos and share them to buyers in one tap.

**UI Elements:**
- Top App Bar — Title "My Gallery". Back arrow
- Photo Grid — LazyVerticalGrid, 2 columns, most recent first
- Photo Thumbnail — Card with rounded corners. Tap = full-screen. Long-press = select
- Share Button (per photo) — Small share icon overlay on each thumbnail. Triggers share sheet
- Empty State View — Shown when no photos: "No photos yet. Start with New Product Photo!"
- Delete Option — Long-press context menu with delete confirmation

**Behaviour:**
- Load all photos from Shilpa-Kala folder via MediaStore, sort DATE_MODIFIED DESC
- Tapping a photo opens full-screen viewer with share and delete options
- Share uses Intent.ACTION_SEND + image/jpeg MIME + FileProvider URI (never raw file:// URI)
- FileProvider configured in AndroidManifest with authority "com.shilpakala.app.fileprovider"
- Gallery refreshes automatically when screen is opened or returned to

**Transitions:**
- Tap Back → SCR-02 Home Dashboard
- Tap photo thumbnail → Full-Screen Photo Viewer (passes: photo_uri)
- Tap Share icon → Android Share Sheet (WhatsApp, Facebook, etc.)
- Tap "New Product Photo" (empty state) → SCR-03 Camera Capture

**Developer Prompt:**
```
Build a GalleryScreen in Kotlin Jetpack Compose.
ViewModel: GalleryViewModel — loads photos from MediaStore:
  Query: MediaStore.Images.Media.EXTERNAL_CONTENT_URI
  WHERE RELATIVE_PATH LIKE '%Shilpa-Kala%'
  ORDER BY DATE_MODIFIED DESC
  Expose: photos: StateFlow<List<Uri>>
Layout:
  If photos.isEmpty():
    Centered column: illustration, text 'No photos yet',
    Button 'New Product Photo' -> navigate to CameraScreen.
  Else:
    LazyVerticalGrid(columns = GridCells.Fixed(2), gap 8dp):
      Each item: Card(rounded 10dp, elevation 2dp) with AsyncImage (Coil).
      Aspect ratio 1:1.
      Box overlay bottom-right: share IconButton (white, 24dp).
      Card tap: navigate to full-screen viewer.
      Share icon tap: call sharePhoto(uri, context).
sharePhoto function:
  val shareUri = FileProvider.getUriForFile(
    context, "com.shilpakala.app.fileprovider", file)
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "image/jpeg"
    putExtra(Intent.EXTRA_STREAM, shareUri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(intent, "Share via"))
FileProvider: configure in AndroidManifest.
Add res/xml/file_paths.xml with external-files-path for Pictures/Shilpa-Kala.
```

**Dev Notes:**
- Permissions: READ_MEDIA_IMAGES (Android 13+) or READ_EXTERNAL_STORAGE (Android < 13)
- Use Coil (io.coil-kt:coil-compose) for async image loading
- Never use file:// URIs on Android 7+ — always FileProvider content:// URIs

---

## 4. SCREEN NAVIGATION FLOW

```
[SCR-01 Splash / Onboarding]
          ↓  (Get Started / Auto on re-launch)
[SCR-02 Home Dashboard]
          ↓  (Tap "New Product Photo")
[SCR-03 Camera Capture]
          ↓  (Tap Shutter)
[SCR-04 Background & Brand Editor]
          ↓  (Tap "Add Product Details")
[SCR-05 Product Details Input]
          ↓  (Tap "Preview Photo")
[SCR-06 Preview & Finalize]
          ↓  (Tap "Save Photo")
[SCR-07 Gallery & Share]
```

**Back Navigation & Secondary Paths:**
- SCR-03 → Back → SCR-02 (discard capture)
- SCR-04 → "Retake" → SCR-03 (discard image)
- SCR-05 → Back → SCR-04 (details cleared, branding retained)
- SCR-06 → "Edit Details" → SCR-05 (editable)
- SCR-06 → "Retake Photo" → SCR-03 (full restart)
- SCR-07 → Back → SCR-02
- SCR-02 → "My Gallery" → SCR-07 (direct jump, skips capture flow)

---

## 5. TECHNICAL STACK

| Component | Technology | Notes |
|---|---|---|
| Camera | Jetpack CameraX | PreviewView + Canvas overlay, lifecycle-aware |
| Overlay | Android Canvas API | Custom View over PreviewView, dashed rect via Paint/Path |
| Image Processing | Android Bitmap API | Canvas.drawBitmap() for compositing bg, logo, text |
| Logo Assets | Drawable Resources | BitmapFactory.decodeResource() to load |
| Storage | MediaStore / File API | /Pictures/Shilpa-Kala folder, Android 10+ = MediaStore |
| User Input | EditText + ViewModel | Fields: artisan name, product name, wood type, price |
| Share | Android Intent API | Intent.ACTION_SEND + image/* MIME + FileProvider URI |
| UI Framework | Jetpack Compose + Material3 | Single primary action button, minimal clutter |
| GenAI (Optional) | Gemini Vision API | Price range suggestions; ML Kit for bg removal |

**Target:** Android API 26+. Kotlin. Fully offline. Rear camera required.

---

## 6. SUCCESS CRITERIA CHECKLIST

1. **Camera Overlay** — Product outline guide renders correctly on top of live camera preview without obstructing usability
2. **Logo / Text Overlay** — "Handmade in Karnataka" branding consistently positioned on captured photo using Bitmap manipulation
3. **Artisan Input** — App renders artisan name, product name, wood type, and price correctly on the final photo
4. **Save to Gallery** — Branded photo saves successfully to a local device folder accessible from gallery
5. **Clean UI** — Interface is focused on camera view, usable by someone with basic smartphone literacy
6. **Crash-Free Flow** — App does not crash on: capture → brand → save → share
7. **Share Functionality** — Share feature successfully invokes Android share sheet and sends image to WhatsApp and Facebook

---

*Shilpa-Kala · SOP v1.0 · April 2026 · Made with ♥ for Indian Artisans*