package app.lunogram.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Тонкие контурные значки интерфейса. Рисунки — Lucide (ISC),
 * https://lucide.dev — один вес линии на весь Lunogram.
 */
object LunarIcons {
    val Add: ImageVector by lazy { lunar("Add", false, "M5 12h14" to false, "M12 5v14" to false) }
    val AlternateEmail: ImageVector by lazy { lunar("AlternateEmail", false, "M8 12A4 4 0 1 0 16 12A4 4 0 1 0 8 12Z" to false, "M16 8v5a3 3 0 0 0 6 0v-1a10 10 0 1 0-4 8" to false) }
    val Apps: ImageVector by lazy { lunar("Apps", false, "M4 3H9A1 1 0 0 1 10 4V9A1 1 0 0 1 9 10H4A1 1 0 0 1 3 9V4A1 1 0 0 1 4 3Z" to false, "M15 3H20A1 1 0 0 1 21 4V9A1 1 0 0 1 20 10H15A1 1 0 0 1 14 9V4A1 1 0 0 1 15 3Z" to false, "M15 14H20A1 1 0 0 1 21 15V20A1 1 0 0 1 20 21H15A1 1 0 0 1 14 20V15A1 1 0 0 1 15 14Z" to false, "M4 14H9A1 1 0 0 1 10 15V20A1 1 0 0 1 9 21H4A1 1 0 0 1 3 20V15A1 1 0 0 1 4 14Z" to false) }
    val Archive: ImageVector by lazy { lunar("Archive", false, "M3 3H21A1 1 0 0 1 22 4V7A1 1 0 0 1 21 8H3A1 1 0 0 1 2 7V4A1 1 0 0 1 3 3Z" to false, "M4 8v11a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8" to false, "M10 12h4" to false) }
    val ArrowBack: ImageVector by lazy { lunar("ArrowBack", true, "m12 19-7-7 7-7" to false, "M19 12H5" to false) }
    val ArrowForward: ImageVector by lazy { lunar("ArrowForward", true, "M5 12h14" to false, "m12 5 7 7-7 7" to false) }
    val AttachFile: ImageVector by lazy { lunar("AttachFile", false, "m16 6-8.414 8.586a2 2 0 0 0 2.829 2.829l8.414-8.586a4 4 0 1 0-5.657-5.657l-8.379 8.551a6 6 0 1 0 8.485 8.485l8.379-8.551" to false) }
    val AutoStories: ImageVector by lazy { lunar("AutoStories", false, "M12 7v14" to false, "M3 18a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h5a4 4 0 0 1 4 4 4 4 0 0 1 4-4h5a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-6a3 3 0 0 0-3 3 3 3 0 0 0-3-3z" to false) }
    val Backspace: ImageVector by lazy { lunar("Backspace", true, "M10 5a2 2 0 0 0-1.344.519l-6.328 5.74a1 1 0 0 0 0 1.481l6.328 5.741A2 2 0 0 0 10 19h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2z" to false, "m12 9 6 6" to false, "m18 9-6 6" to false) }
    val BarChart: ImageVector by lazy { lunar("BarChart", false, "M3 3v16a2 2 0 0 0 2 2h16" to false, "M18 17V9" to false, "M13 17V5" to false, "M8 17v-3" to false) }
    val BatterySaver: ImageVector by lazy { lunar("BatterySaver", false, "M 22 14 L 22 10" to false, "M4 6H16A2 2 0 0 1 18 8V16A2 2 0 0 1 16 18H4A2 2 0 0 1 2 16V8A2 2 0 0 1 4 6Z" to false) }
    val Block: ImageVector by lazy { lunar("Block", false, "M4.929 4.929 19.07 19.071" to false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false) }
    val Bluetooth: ImageVector by lazy { lunar("Bluetooth", false, "m7 7 10 10-5 5V2l5 5L7 17" to false) }
    val BlurOn: ImageVector by lazy { lunar("BlurOn", false, "M2 9A7 7 0 1 0 16 9A7 7 0 1 0 2 9Z" to false, "M8 15A7 7 0 1 0 22 15A7 7 0 1 0 8 15Z" to false) }
    val Bolt: ImageVector by lazy { lunar("Bolt", false, "M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1 .86.46l-1.92 6.02A1 1 0 0 0 13 10h7a1 1 0 0 1 .78 1.63l-9.9 10.2a.5.5 0 0 1-.86-.46l1.92-6.02A1 1 0 0 0 11 14z" to false) }
    val Bookmark: ImageVector by lazy { lunar("Bookmark", false, "m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z" to false) }
    val Build: ImageVector by lazy { lunar("Build", false, "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.106-3.105c.32-.322.863-.22.983.218a6 6 0 0 1-8.259 7.057l-7.91 7.91a1 1 0 0 1-2.999-3l7.91-7.91a6 6 0 0 1 7.057-8.259c.438.12.54.662.219.984z" to false) }
    val Cake: ImageVector by lazy { lunar("Cake", false, "M20 21v-8a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8" to false, "M4 16s.5-1 2-1 2.5 2 4 2 2.5-2 4-2 2.5 2 4 2 2-1 2-1" to false, "M2 21h20" to false, "M7 8v3" to false, "M12 8v3" to false, "M17 8v3" to false, "M7 4h.01" to false, "M12 4h.01" to false, "M17 4h.01" to false) }
    val Call: ImageVector by lazy { lunar("Call", false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val CallEnd: ImageVector by lazy { lunar("CallEnd", false, "M10.1 13.9a14 14 0 0 0 3.732 2.668 1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2 18 18 0 0 1-12.728-5.272" to false, "M22 2 2 22" to false, "M4.76 13.582A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 .244.473" to false) }
    val CallMade: ImageVector by lazy { lunar("CallMade", true, "m16 8 6-6" to false, "M22 8V2h-6" to false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val CallMissed: ImageVector by lazy { lunar("CallMissed", true, "m16 2 6 6" to false, "m22 2-6 6" to false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val CallReceived: ImageVector by lazy { lunar("CallReceived", true, "M16 2v6h6" to false, "m22 2-6 6" to false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val CameraAlt: ImageVector by lazy { lunar("CameraAlt", false, "M13.997 4a2 2 0 0 1 1.76 1.05l.486.9A2 2 0 0 0 18.003 7H20a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h1.997a2 2 0 0 0 1.759-1.048l.489-.904A2 2 0 0 1 10.004 4z" to false, "M9 13A3 3 0 1 0 15 13A3 3 0 1 0 9 13Z" to false) }
    val Cameraswitch: ImageVector by lazy { lunar("Cameraswitch", false, "M11 19H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h5" to false, "M13 5h7a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-5" to false, "M9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12Z" to false, "m18 22-3-3 3-3" to false, "m6 2 3 3-3 3" to false) }
    val Campaign: ImageVector by lazy { lunar("Campaign", false, "M11 6a13 13 0 0 0 8.4-2.8A1 1 0 0 1 21 4v12a1 1 0 0 1-1.6.8A13 13 0 0 0 11 14H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z" to false, "M6 14a12 12 0 0 0 2.4 7.2 2 2 0 0 0 3.2-2.4A8 8 0 0 1 10 14" to false, "M8 6v8" to false) }
    val CardGiftcard: ImageVector by lazy { lunar("CardGiftcard", false, "M4 8H20A1 1 0 0 1 21 9V11A1 1 0 0 1 20 12H4A1 1 0 0 1 3 11V9A1 1 0 0 1 4 8Z" to false, "M12 8v13" to false, "M19 12v7a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-7" to false, "M7.5 8a2.5 2.5 0 0 1 0-5A4.8 8 0 0 1 12 8a4.8 8 0 0 1 4.5-5 2.5 2.5 0 0 1 0 5" to false) }
    val ChatBubble: ImageVector by lazy { lunar("ChatBubble", false, "M2.992 16.342a2 2 0 0 1 .094 1.167l-1.065 3.29a1 1 0 0 0 1.236 1.168l3.413-.998a2 2 0 0 1 1.099.092 10 10 0 1 0-4.777-4.719" to false) }
    val ChatBubbleOutline: ImageVector by lazy { lunar("ChatBubbleOutline", false, "M2.992 16.342a2 2 0 0 1 .094 1.167l-1.065 3.29a1 1 0 0 0 1.236 1.168l3.413-.998a2 2 0 0 1 1.099.092 10 10 0 1 0-4.777-4.719" to false) }
    val Check: ImageVector by lazy { lunar("Check", false, "M20 6 9 17l-5-5" to false) }
    val CheckBox: ImageVector by lazy { lunar("CheckBox", false, "M5 3H19A2 2 0 0 1 21 5V19A2 2 0 0 1 19 21H5A2 2 0 0 1 3 19V5A2 2 0 0 1 5 3Z" to false, "m9 12 2 2 4-4" to false) }
    val CheckBoxOutlineBlank: ImageVector by lazy { lunar("CheckBoxOutlineBlank", false, "M5 3H19A2 2 0 0 1 21 5V19A2 2 0 0 1 19 21H5A2 2 0 0 1 3 19V5A2 2 0 0 1 5 3Z" to false) }
    val Close: ImageVector by lazy { lunar("Close", false, "M18 6 6 18" to false, "m6 6 12 12" to false) }
    val Cloud: ImageVector by lazy { lunar("Cloud", false, "M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9Z" to false) }
    val Code: ImageVector by lazy { lunar("Code", false, "m16 18 6-6-6-6" to false, "m8 6-6 6 6 6" to false) }
    val Contacts: ImageVector by lazy { lunar("Contacts", false, "M16 2v2" to false, "M7 22v-2a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v2" to false, "M8 2v2" to false, "M9 11A3 3 0 1 0 15 11A3 3 0 1 0 9 11Z" to false, "M5 4H19A2 2 0 0 1 21 6V20A2 2 0 0 1 19 22H5A2 2 0 0 1 3 20V6A2 2 0 0 1 5 4Z" to false) }
    val ContentCopy: ImageVector by lazy { lunar("ContentCopy", false, "M10 8H20A2 2 0 0 1 22 10V20A2 2 0 0 1 20 22H10A2 2 0 0 1 8 20V10A2 2 0 0 1 10 8Z" to false, "M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2" to false) }
    val CreditCard: ImageVector by lazy { lunar("CreditCard", false, "M4 5H20A2 2 0 0 1 22 7V17A2 2 0 0 1 20 19H4A2 2 0 0 1 2 17V7A2 2 0 0 1 4 5Z" to false, "M2 10L22 10" to false) }
    val Crop: ImageVector by lazy { lunar("Crop", false, "M6 2v14a2 2 0 0 0 2 2h14" to false, "M18 22V8a2 2 0 0 0-2-2H2" to false) }
    val Delete: ImageVector by lazy { lunar("Delete", false, "M10 11v6" to false, "M14 11v6" to false, "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" to false, "M3 6h18" to false, "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" to false) }
    val DeleteForever: ImageVector by lazy { lunar("DeleteForever", false, "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" to false, "M3 6h18" to false, "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" to false) }
    val DeleteOutline: ImageVector by lazy { lunar("DeleteOutline", false, "M10 11v6" to false, "M14 11v6" to false, "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" to false, "M3 6h18" to false, "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" to false) }
    val DeleteSweep: ImageVector by lazy { lunar("DeleteSweep", false, "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" to false, "M3 6h18" to false, "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" to false) }
    val Description: ImageVector by lazy { lunar("Description", false, "M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" to false, "M14 2v4a2 2 0 0 0 2 2h4" to false, "M10 9H8" to false, "M16 13H8" to false, "M16 17H8" to false) }
    val Done: ImageVector by lazy { lunar("Done", false, "M20 6 9 17l-5-5" to false) }
    val DoneAll: ImageVector by lazy { lunar("DoneAll", false, "M18 6 7 17l-5-5" to false, "m22 10-7.5 7.5L13 16" to false) }
    val Download: ImageVector by lazy { lunar("Download", false, "M12 15V3" to false, "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" to false, "m7 10 5 5 5-5" to false) }
    val DragHandle: ImageVector by lazy { lunar("DragHandle", false, "M8 12A1 1 0 1 0 10 12A1 1 0 1 0 8 12Z" to false, "M8 5A1 1 0 1 0 10 5A1 1 0 1 0 8 5Z" to false, "M8 19A1 1 0 1 0 10 19A1 1 0 1 0 8 19Z" to false, "M14 12A1 1 0 1 0 16 12A1 1 0 1 0 14 12Z" to false, "M14 5A1 1 0 1 0 16 5A1 1 0 1 0 14 5Z" to false, "M14 19A1 1 0 1 0 16 19A1 1 0 1 0 14 19Z" to false) }
    val Edit: ImageVector by lazy { lunar("Edit", false, "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z" to false, "m15 5 4 4" to false) }
    val Email: ImageVector by lazy { lunar("Email", false, "m22 7-8.991 5.727a2 2 0 0 1-2.009 0L2 7" to false, "M4 4H20A2 2 0 0 1 22 6V18A2 2 0 0 1 20 20H4A2 2 0 0 1 2 18V6A2 2 0 0 1 4 4Z" to false) }
    val EmojiEmotions: ImageVector by lazy { lunar("EmojiEmotions", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M8 14s1.5 2 4 2 4-2 4-2" to false, "M9 9L9.01 9" to false, "M15 9L15.01 9" to false) }
    val ErrorOutline: ImageVector by lazy { lunar("ErrorOutline", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M12 8L12 12" to false, "M12 16L12.01 16" to false) }
    val ExitToApp: ImageVector by lazy { lunar("ExitToApp", true, "m16 17 5-5-5-5" to false, "M21 12H9" to false, "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" to false) }
    val ExpandLess: ImageVector by lazy { lunar("ExpandLess", false, "m18 15-6-6-6 6" to false) }
    val ExpandMore: ImageVector by lazy { lunar("ExpandMore", false, "m6 9 6 6 6-6" to false) }
    val Extension: ImageVector by lazy { lunar("Extension", false, "M15.39 4.39a1 1 0 0 0 1.68-.474 2.5 2.5 0 1 1 3.014 3.015 1 1 0 0 0-.474 1.68l1.683 1.682a2.414 2.414 0 0 1 0 3.414L19.61 15.39a1 1 0 0 1-1.68-.474 2.5 2.5 0 1 0-3.014 3.015 1 1 0 0 1 .474 1.68l-1.683 1.682a2.414 2.414 0 0 1-3.414 0L8.61 19.61a1 1 0 0 0-1.68.474 2.5 2.5 0 1 1-3.014-3.015 1 1 0 0 0 .474-1.68l-1.683-1.682a2.414 2.414 0 0 1 0-3.414L4.39 8.61a1 1 0 0 1 1.68.474 2.5 2.5 0 1 0 3.014-3.015 1 1 0 0 1-.474-1.68l1.683-1.682a2.414 2.414 0 0 1 3.414 0z" to false) }
    val Favorite: ImageVector by lazy { lunar("Favorite", false, "M2 9.5a5.5 5.5 0 0 1 9.591-3.676.56.56 0 0 0 .818 0A5.49 5.49 0 0 1 22 9.5c0 2.29-1.5 4-3 5.5l-5.492 5.313a2 2 0 0 1-3 .019L5 15c-1.5-1.5-3-3.2-3-5.5Z" to true) }
    val FavoriteBorder: ImageVector by lazy { lunar("FavoriteBorder", false, "M2 9.5a5.5 5.5 0 0 1 9.591-3.676.56.56 0 0 0 .818 0A5.49 5.49 0 0 1 22 9.5c0 2.29-1.5 4-3 5.5l-5.492 5.313a2 2 0 0 1-3 .019L5 15c-1.5-1.5-3-3.2-3-5.5" to false) }
    val FiberManualRecord: ImageVector by lazy { lunar("FiberManualRecord", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to true) }
    val FileDownload: ImageVector by lazy { lunar("FileDownload", false, "M12 15V3" to false, "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" to false, "m7 10 5 5 5-5" to false) }
    val FileOpen: ImageVector by lazy { lunar("FileOpen", false, "M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" to false, "M14 2v4a2 2 0 0 0 2 2h4" to false) }
    val FilterList: ImageVector by lazy { lunar("FilterList", false, "M2 5h20" to false, "M6 12h12" to false, "M9 19h6" to false) }
    val Fingerprint: ImageVector by lazy { lunar("Fingerprint", false, "M12 10a2 2 0 0 0-2 2c0 1.02-.1 2.51-.26 4" to false, "M14 13.12c0 2.38 0 6.38-1 8.88" to false, "M17.29 21.02c.12-.6.43-2.3.5-3.02" to false, "M2 12a10 10 0 0 1 18-6" to false, "M2 16h.01" to false, "M21.8 16c.2-2 .131-5.354 0-6" to false, "M5 19.5C5.5 18 6 15 6 12a6 6 0 0 1 .34-2" to false, "M8.65 22c.21-.66.45-1.32.57-2" to false, "M9 6.8a6 6 0 0 1 9 5.2v2" to false) }
    val Flame: ImageVector by lazy { lunar("Flame", false, "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z" to true) }
    val FlipCameraAndroid: ImageVector by lazy { lunar("FlipCameraAndroid", false, "M11 19H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h5" to false, "M13 5h7a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-5" to false, "M9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12Z" to false, "m18 22-3-3 3-3" to false, "m6 2 3 3-3 3" to false) }
    val Folder: ImageVector by lazy { lunar("Folder", false, "M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z" to false) }
    val FolderOpen: ImageVector by lazy { lunar("FolderOpen", false, "m6 14 1.5-2.9A2 2 0 0 1 9.24 10H20a2 2 0 0 1 1.94 2.5l-1.54 6a2 2 0 0 1-1.95 1.5H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H18a2 2 0 0 1 2 2v2" to false) }
    val Forum: ImageVector by lazy { lunar("Forum", false, "M16 10a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 14.286V4a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z" to false, "M20 9a2 2 0 0 1 2 2v10.286a.71.71 0 0 1-1.212.502l-2.202-2.202A2 2 0 0 0 17.172 19H10a2 2 0 0 1-2-2v-1" to false) }
    val Forward10: ImageVector by lazy { lunar("Forward10", false, "M12 6a2 2 0 0 1 3.414-1.414l6 6a2 2 0 0 1 0 2.828l-6 6A2 2 0 0 1 12 18z" to false, "M2 6a2 2 0 0 1 3.414-1.414l6 6a2 2 0 0 1 0 2.828l-6 6A2 2 0 0 1 2 18z" to false) }
    val Gesture: ImageVector by lazy { lunar("Gesture", false, "M17 5A2 2 0 1 0 21 5A2 2 0 1 0 17 5Z" to false, "M3 19A2 2 0 1 0 7 19A2 2 0 1 0 3 19Z" to false, "M5 17A12 12 0 0 1 17 5" to false) }
    val Group: ImageVector by lazy { lunar("Group", false, "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" to false, "M16 3.128a4 4 0 0 1 0 7.744" to false, "M22 21v-2a4 4 0 0 0-3-3.87" to false, "M5 7A4 4 0 1 0 13 7A4 4 0 1 0 5 7Z" to false) }
    val HelpOutline: ImageVector by lazy { lunar("HelpOutline", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3" to false, "M12 17h.01" to false) }
    val HideImage: ImageVector by lazy { lunar("HideImage", false, "M2 2L22 22" to false, "M10.41 10.41a2 2 0 1 1-2.83-2.83" to false, "M13.5 13.5L6 21" to false, "M18 12L21 15" to false, "M3.59 3.59A1.99 1.99 0 0 0 3 5v14a2 2 0 0 0 2 2h14c.55 0 1.052-.22 1.41-.59" to false, "M21 15V5a2 2 0 0 0-2-2H9" to false) }
    val History: ImageVector by lazy { lunar("History", false, "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" to false, "M3 3v5h5" to false, "M12 7v5l4 2" to false) }
    val Image: ImageVector by lazy { lunar("Image", false, "M5 3H19A2 2 0 0 1 21 5V19A2 2 0 0 1 19 21H5A2 2 0 0 1 3 19V5A2 2 0 0 1 5 3Z" to false, "M7 9A2 2 0 1 0 11 9A2 2 0 1 0 7 9Z" to false, "m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21" to false) }
    val Inbox: ImageVector by lazy { lunar("Inbox", false, "M22 12 L16 12 L14 15 L10 15 L8 12 L2 12" to false, "M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z" to false) }
    val Info: ImageVector by lazy { lunar("Info", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M12 16v-4" to false, "M12 8h.01" to false) }
    val Key: ImageVector by lazy { lunar("Key", false, "M2.586 17.414A2 2 0 0 0 2 18.828V21a1 1 0 0 0 1 1h3a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h1a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h.172a2 2 0 0 0 1.414-.586l.814-.814a6.5 6.5 0 1 0-4-4z" to false, "M16 7.5A0.5 0.5 0 1 0 17 7.5A0.5 0.5 0 1 0 16 7.5Z" to true) }
    val KeyboardArrowDown: ImageVector by lazy { lunar("KeyboardArrowDown", false, "m6 9 6 6 6-6" to false) }
    val KeyboardArrowRight: ImageVector by lazy { lunar("KeyboardArrowRight", true, "m9 18 6-6-6-6" to false) }
    val KeyboardArrowUp: ImageVector by lazy { lunar("KeyboardArrowUp", false, "m18 15-6-6-6 6" to false) }
    val Language: ImageVector by lazy { lunar("Language", false, "m5 8 6 6" to false, "m4 14 6-6 2-3" to false, "M2 5h12" to false, "M7 2h1" to false, "m22 22-5-10-5 10" to false, "M14 18h6" to false) }
    val Laptop: ImageVector by lazy { lunar("Laptop", false, "M18 5a2 2 0 0 1 2 2v8.526a2 2 0 0 0 .212.897l1.068 2.127a1 1 0 0 1-.9 1.45H3.62a1 1 0 0 1-.9-1.45l1.068-2.127A2 2 0 0 0 4 15.526V7a2 2 0 0 1 2-2z" to false, "M20.054 15.987H3.946" to false) }
    val Lightbulb: ImageVector by lazy { lunar("Lightbulb", false, "M15 14c.2-1 .7-1.7 1.5-2.5 1-.9 1.5-2.2 1.5-3.5A6 6 0 0 0 6 8c0 1 .2 2.2 1.5 3.5.7.7 1.3 1.5 1.5 2.5" to false, "M9 18h6" to false, "M10 22h4" to false) }
    val Link: ImageVector by lazy { lunar("Link", false, "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71" to false, "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" to false) }
    val LocationOn: ImageVector by lazy { lunar("LocationOn", false, "M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0" to false, "M9 10A3 3 0 1 0 15 10A3 3 0 1 0 9 10Z" to false) }
    val Lock: ImageVector by lazy { lunar("Lock", false, "M5 11H19A2 2 0 0 1 21 13V20A2 2 0 0 1 19 22H5A2 2 0 0 1 3 20V13A2 2 0 0 1 5 11Z" to false, "M7 11V7a5 5 0 0 1 10 0v4" to false) }
    val LockOpen: ImageVector by lazy { lunar("LockOpen", false, "M5 11H19A2 2 0 0 1 21 13V20A2 2 0 0 1 19 22H5A2 2 0 0 1 3 20V13A2 2 0 0 1 5 11Z" to false, "M7 11V7a5 5 0 0 1 9.9-1" to false) }
    val Logout: ImageVector by lazy { lunar("Logout", true, "m16 17 5-5-5-5" to false, "M21 12H9" to false, "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" to false) }
    val LooksTwo: ImageVector by lazy { lunar("LooksTwo", false, "M12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83z" to false, "M2 12a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 12" to false, "M2 17a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 17" to false) }
    val Map: ImageVector by lazy { lunar("Map", false, "M14.106 5.553a2 2 0 0 0 1.788 0l3.659-1.83A1 1 0 0 1 21 4.619v12.764a1 1 0 0 1-.553.894l-4.553 2.277a2 2 0 0 1-1.788 0l-4.212-2.106a2 2 0 0 0-1.788 0l-3.659 1.83A1 1 0 0 1 3 19.381V6.618a1 1 0 0 1 .553-.894l4.553-2.277a2 2 0 0 1 1.788 0z" to false, "M15 5.764v15" to false, "M9 3.236v15" to false) }
    val Menu: ImageVector by lazy { lunar("Menu", false, "M4 5h16" to false, "M4 12h16" to false, "M4 19h16" to false) }
    val Mic: ImageVector by lazy { lunar("Mic", false, "M12 19v3" to false, "M19 10v2a7 7 0 0 1-14 0v-2" to false, "M12 2H12A3 3 0 0 1 15 5V12A3 3 0 0 1 12 15H12A3 3 0 0 1 9 12V5A3 3 0 0 1 12 2Z" to false) }
    val MicOff: ImageVector by lazy { lunar("MicOff", false, "M12 19v3" to false, "M15 9.34V5a3 3 0 0 0-5.68-1.33" to false, "M16.95 16.95A7 7 0 0 1 5 12v-2" to false, "M18.89 13.23A7 7 0 0 0 19 12v-2" to false, "m2 2 20 20" to false, "M9 9v3a3 3 0 0 0 5.12 2.12" to false) }
    val MoreVert: ImageVector by lazy { lunar("MoreVert", false, "M11 12A1 1 0 1 0 13 12A1 1 0 1 0 11 12Z" to false, "M11 5A1 1 0 1 0 13 5A1 1 0 1 0 11 5Z" to false, "M11 19A1 1 0 1 0 13 19A1 1 0 1 0 11 19Z" to false) }
    val MusicNote: ImageVector by lazy { lunar("MusicNote", false, "M9 18V5l12-2v13" to false, "M3 18A3 3 0 1 0 9 18A3 3 0 1 0 3 18Z" to false, "M15 16A3 3 0 1 0 21 16A3 3 0 1 0 15 16Z" to false) }
    val NightsStay: ImageVector by lazy { lunar("NightsStay", false, "M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004.803.401" to false) }
    val NorthEast: ImageVector by lazy { lunar("NorthEast", true, "M7 7h10v10" to false, "M7 17 17 7" to false) }
    val Notifications: ImageVector by lazy { lunar("Notifications", false, "M10.268 21a2 2 0 0 0 3.464 0" to false, "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326" to false) }
    val NotificationsOff: ImageVector by lazy { lunar("NotificationsOff", false, "M10.268 21a2 2 0 0 0 3.464 0" to false, "M17 17H4a1 1 0 0 1-.74-1.673C4.59 13.956 6 12.499 6 8a6 6 0 0 1 .258-1.742" to false, "m2 2 20 20" to false, "M8.668 3.01A6 6 0 0 1 18 8c0 2.687.77 4.653 1.707 6.05" to false) }
    val OpenInBrowser: ImageVector by lazy { lunar("OpenInBrowser", false, "M15 3h6v6" to false, "M10 14 21 3" to false, "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6" to false) }
    val Palette: ImageVector by lazy { lunar("Palette", false, "M12 22a1 1 0 0 1 0-20 10 9 0 0 1 10 9 5 5 0 0 1-5 5h-2.25a1.75 1.75 0 0 0-1.4 2.8l.3.4a1.75 1.75 0 0 1-1.4 2.8z" to false, "M13 6.5A0.5 0.5 0 1 0 14 6.5A0.5 0.5 0 1 0 13 6.5Z" to true, "M17 10.5A0.5 0.5 0 1 0 18 10.5A0.5 0.5 0 1 0 17 10.5Z" to true, "M6 12.5A0.5 0.5 0 1 0 7 12.5A0.5 0.5 0 1 0 6 12.5Z" to true, "M8 7.5A0.5 0.5 0 1 0 9 7.5A0.5 0.5 0 1 0 8 7.5Z" to true) }
    val Pause: ImageVector by lazy { lunar("Pause", false, "M15 3H18A1 1 0 0 1 19 4V20A1 1 0 0 1 18 21H15A1 1 0 0 1 14 20V4A1 1 0 0 1 15 3Z" to false, "M6 3H9A1 1 0 0 1 10 4V20A1 1 0 0 1 9 21H6A1 1 0 0 1 5 20V4A1 1 0 0 1 6 3Z" to false) }
    val People: ImageVector by lazy { lunar("People", false, "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" to false, "M16 3.128a4 4 0 0 1 0 7.744" to false, "M22 21v-2a4 4 0 0 0-3-3.87" to false, "M5 7A4 4 0 1 0 13 7A4 4 0 1 0 5 7Z" to false) }
    val Person: ImageVector by lazy { lunar("Person", false, "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" to false, "M8 7A4 4 0 1 0 16 7A4 4 0 1 0 8 7Z" to false) }
    val PersonAdd: ImageVector by lazy { lunar("PersonAdd", false, "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" to false, "M5 7A4 4 0 1 0 13 7A4 4 0 1 0 5 7Z" to false, "M19 8L19 14" to false, "M22 11L16 11" to false) }
    val Phone: ImageVector by lazy { lunar("Phone", false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val PhoneInTalk: ImageVector by lazy { lunar("PhoneInTalk", false, "M13 2a9 9 0 0 1 9 9" to false, "M13 6a5 5 0 0 1 5 5" to false, "M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384" to false) }
    val PieChart: ImageVector by lazy { lunar("PieChart", false, "M21 12c.552 0 1.005-.449.95-.998a10 10 0 0 0-8.953-8.951c-.55-.055-.998.398-.998.95v8a1 1 0 0 0 1 1z" to false, "M21.21 15.89A10 10 0 1 1 8 2.83" to false) }
    val Pin: ImageVector by lazy { lunar("Pin", false, "M12 17v5" to false, "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z" to false) }
    val PlayArrow: ImageVector by lazy { lunar("PlayArrow", false, "M5 5a2 2 0 0 1 3.008-1.728l11.997 6.998a2 2 0 0 1 .003 3.458l-12 7A2 2 0 0 1 5 19z" to false) }
    val PlayCircleOutline: ImageVector by lazy { lunar("PlayCircleOutline", false, "M9 9.003a1 1 0 0 1 1.517-.859l4.997 2.997a1 1 0 0 1 0 1.718l-4.997 2.997A1 1 0 0 1 9 14.996z" to false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false) }
    val Poll: ImageVector by lazy { lunar("Poll", false, "M3 3v16a2 2 0 0 0 2 2h16" to false, "M7 16h8" to false, "M7 11h12" to false, "M7 6h3" to false) }
    val Public: ImageVector by lazy { lunar("Public", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20" to false, "M2 12h20" to false) }
    val PushPin: ImageVector by lazy { lunar("PushPin", false, "M12 17v5" to false, "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z" to false) }
    val QrCode2: ImageVector by lazy { lunar("QrCode2", false, "M4 3H7A1 1 0 0 1 8 4V7A1 1 0 0 1 7 8H4A1 1 0 0 1 3 7V4A1 1 0 0 1 4 3Z" to false, "M17 3H20A1 1 0 0 1 21 4V7A1 1 0 0 1 20 8H17A1 1 0 0 1 16 7V4A1 1 0 0 1 17 3Z" to false, "M4 16H7A1 1 0 0 1 8 17V20A1 1 0 0 1 7 21H4A1 1 0 0 1 3 20V17A1 1 0 0 1 4 16Z" to false, "M21 16h-3a2 2 0 0 0-2 2v3" to false, "M21 21v.01" to false, "M12 7v3a2 2 0 0 1-2 2H7" to false, "M3 12h.01" to false, "M12 3h.01" to false, "M12 16v.01" to false, "M16 12h1" to false, "M21 12v.01" to false, "M12 21v-1" to false) }
    val QrCodeScanner: ImageVector by lazy { lunar("QrCodeScanner", false, "M17 12v4a1 1 0 0 1-1 1h-4" to false, "M17 3h2a2 2 0 0 1 2 2v2" to false, "M17 8V7" to false, "M21 17v2a2 2 0 0 1-2 2h-2" to false, "M3 7V5a2 2 0 0 1 2-2h2" to false, "M7 17h.01" to false, "M7 21H5a2 2 0 0 1-2-2v-2" to false, "M8 7H11A1 1 0 0 1 12 8V11A1 1 0 0 1 11 12H8A1 1 0 0 1 7 11V8A1 1 0 0 1 8 7Z" to false) }
    val QuestionMark: ImageVector by lazy { lunar("QuestionMark", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3" to false, "M12 17h.01" to false) }
    val RadioButtonChecked: ImageVector by lazy { lunar("RadioButtonChecked", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false, "M11 12A1 1 0 1 0 13 12A1 1 0 1 0 11 12Z" to false) }
    val RadioButtonUnchecked: ImageVector by lazy { lunar("RadioButtonUnchecked", false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false) }
    val Refresh: ImageVector by lazy { lunar("Refresh", false, "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" to false, "M21 3v5h-5" to false, "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" to false, "M8 16H3v5" to false) }
    val Repeat: ImageVector by lazy { lunar("Repeat", false, "m17 2 4 4-4 4" to false, "M3 11v-1a4 4 0 0 1 4-4h14" to false, "m7 22-4-4 4-4" to false, "M21 13v1a4 4 0 0 1-4 4H3" to false) }
    val Replay10: ImageVector by lazy { lunar("Replay10", false, "M12 6a2 2 0 0 0-3.414-1.414l-6 6a2 2 0 0 0 0 2.828l6 6A2 2 0 0 0 12 18z" to false, "M22 6a2 2 0 0 0-3.414-1.414l-6 6a2 2 0 0 0 0 2.828l6 6A2 2 0 0 0 22 18z" to false) }
    val Reply: ImageVector by lazy { lunar("Reply", true, "M20 18v-2a4 4 0 0 0-4-4H4" to false, "m9 17-5-5 5-5" to false) }
    val RestartAlt: ImageVector by lazy { lunar("RestartAlt", false, "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" to false, "M3 3v5h5" to false) }
    val RotateRight: ImageVector by lazy { lunar("RotateRight", false, "M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8" to false, "M21 3v5h-5" to false) }
    val Save: ImageVector by lazy { lunar("Save", false, "M15.2 3a2 2 0 0 1 1.4.6l3.8 3.8a2 2 0 0 1 .6 1.4V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z" to false, "M17 21v-7a1 1 0 0 0-1-1H8a1 1 0 0 0-1 1v7" to false, "M7 3v4a1 1 0 0 0 1 1h7" to false) }
    val Schedule: ImageVector by lazy { lunar("Schedule", false, "M12 6v6l4 2" to false, "M2 12A10 10 0 1 0 22 12A10 10 0 1 0 2 12Z" to false) }
    val Search: ImageVector by lazy { lunar("Search", false, "m21 21-4.34-4.34" to false, "M3 11A8 8 0 1 0 19 11A8 8 0 1 0 3 11Z" to false) }
    val SearchOff: ImageVector by lazy { lunar("SearchOff", false, "m13.5 8.5-5 5" to false, "m8.5 8.5 5 5" to false, "M3 11A8 8 0 1 0 19 11A8 8 0 1 0 3 11Z" to false, "m21 21-4.3-4.3" to false) }
    val Send: ImageVector by lazy { lunar("Send", true, "M14.536 21.686a.5.5 0 0 0 .937-.024l6.5-19a.496.496 0 0 0-.635-.635l-19 6.5a.5.5 0 0 0-.024.937l7.93 3.18a2 2 0 0 1 1.112 1.11z" to false, "m21.854 2.147-10.94 10.939" to false) }
    val Settings: ImageVector by lazy { lunar("Settings", false, "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915" to false, "M9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12Z" to false) }
    val SettingsBackupRestore: ImageVector by lazy { lunar("SettingsBackupRestore", false, "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" to false, "M3 3v5h5" to false, "M12 7v5l4 2" to false) }
    val Share: ImageVector by lazy { lunar("Share", false, "M15 5A3 3 0 1 0 21 5A3 3 0 1 0 15 5Z" to false, "M3 12A3 3 0 1 0 9 12A3 3 0 1 0 3 12Z" to false, "M15 19A3 3 0 1 0 21 19A3 3 0 1 0 15 19Z" to false, "M8.59 13.51L15.42 17.49" to false, "M15.41 6.51L8.59 10.49" to false) }
    val ShoppingCart: ImageVector by lazy { lunar("ShoppingCart", false, "M7 21A1 1 0 1 0 9 21A1 1 0 1 0 7 21Z" to false, "M18 21A1 1 0 1 0 20 21A1 1 0 1 0 18 21Z" to false, "M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" to false) }
    val SignalCellularAlt: ImageVector by lazy { lunar("SignalCellularAlt", false, "M2 20h.01" to false, "M7 20v-4" to false, "M12 20v-8" to false, "M17 20V8" to false, "M22 4v16" to false) }
    val SmartToy: ImageVector by lazy { lunar("SmartToy", false, "M12 8V4H8" to false, "M6 8H18A2 2 0 0 1 20 10V18A2 2 0 0 1 18 20H6A2 2 0 0 1 4 18V10A2 2 0 0 1 6 8Z" to false, "M2 14h2" to false, "M20 14h2" to false, "M15 13v2" to false, "M9 13v2" to false) }
    val Sms: ImageVector by lazy { lunar("Sms", false, "M22 17a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 21.286V5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2z" to false) }
    val Speed: ImageVector by lazy { lunar("Speed", false, "m12 14 4-4" to false, "M3.34 19a10 10 0 1 1 17.32 0" to false) }
    val Star: ImageVector by lazy { lunar("Star", false, "M11.525 2.295a.53.53 0 0 1 .95 0l2.31 4.679a2.123 2.123 0 0 0 1.595 1.16l5.166.756a.53.53 0 0 1 .294.904l-3.736 3.638a2.123 2.123 0 0 0-.611 1.878l.882 5.14a.53.53 0 0 1-.771.56l-4.618-2.428a2.122 2.122 0 0 0-1.973 0L6.396 21.01a.53.53 0 0 1-.77-.56l.881-5.139a2.122 2.122 0 0 0-.611-1.879L2.16 9.795a.53.53 0 0 1 .294-.906l5.165-.755a2.122 2.122 0 0 0 1.597-1.16z" to false) }
    val Storage: ImageVector by lazy { lunar("Storage", false, "M22 12L2 12" to false, "M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z" to false, "M6 16L6.01 16" to false, "M10 16L10.01 16" to false) }
    val Storefront: ImageVector by lazy { lunar("Storefront", false, "M15 21v-5a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v5" to false, "M17.774 10.31a1.12 1.12 0 0 0-1.549 0 2.5 2.5 0 0 1-3.451 0 1.12 1.12 0 0 0-1.548 0 2.5 2.5 0 0 1-3.452 0 1.12 1.12 0 0 0-1.549 0 2.5 2.5 0 0 1-3.77-3.248l2.889-4.184A2 2 0 0 1 7 2h10a2 2 0 0 1 1.653.873l2.895 4.192a2.5 2.5 0 0 1-3.774 3.244" to false, "M4 10.95V19a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8.05" to false) }
    val SwitchAccount: ImageVector by lazy { lunar("SwitchAccount", false, "M18 21a8 8 0 0 0-16 0" to false, "M5 8A5 5 0 1 0 15 8A5 5 0 1 0 5 8Z" to false, "M22 20c0-3.37-2-6.5-4-8a5 5 0 0 0-.45-8.3" to false) }
    val Sync: ImageVector by lazy { lunar("Sync", false, "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" to false, "M21 3v5h-5" to false, "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" to false, "M8 16H3v5" to false) }
    val SystemUpdate: ImageVector by lazy { lunar("SystemUpdate", false, "M12 13v8l-4-4" to false, "m12 21 4-4" to false, "M4.393 15.269A7 7 0 1 1 15.71 8h1.79a4.5 4.5 0 0 1 2.436 8.284" to false) }
    val Tag: ImageVector by lazy { lunar("Tag", false, "M12.586 2.586A2 2 0 0 0 11.172 2H4a2 2 0 0 0-2 2v7.172a2 2 0 0 0 .586 1.414l8.704 8.704a2.426 2.426 0 0 0 3.42 0l6.58-6.58a2.426 2.426 0 0 0 0-3.42z" to false, "M7 7.5A0.5 0.5 0 1 0 8 7.5A0.5 0.5 0 1 0 7 7.5Z" to true) }
    val TextFields: ImageVector by lazy { lunar("TextFields", false, "M12 4v16" to false, "M4 7V5a1 1 0 0 1 1-1h14a1 1 0 0 1 1 1v2" to false, "M9 20h6" to false) }
    val Timer: ImageVector by lazy { lunar("Timer", false, "M10 2L14 2" to false, "M12 14L15 11" to false, "M4 14A8 8 0 1 0 20 14A8 8 0 1 0 4 14Z" to false) }
    val Tune: ImageVector by lazy { lunar("Tune", false, "M10 5H3" to false, "M12 19H3" to false, "M14 3v4" to false, "M16 17v4" to false, "M21 12h-9" to false, "M21 19h-5" to false, "M21 5h-7" to false, "M8 10v4" to false, "M8 12H3" to false) }
    val Unarchive: ImageVector by lazy { lunar("Unarchive", false, "M3 3H21A1 1 0 0 1 22 4V7A1 1 0 0 1 21 8H3A1 1 0 0 1 2 7V4A1 1 0 0 1 3 3Z" to false, "M4 8v11a2 2 0 0 0 2 2h2" to false, "M20 8v11a2 2 0 0 1-2 2h-2" to false, "m9 15 3-3 3 3" to false, "M12 12v9" to false) }
    val Upload: ImageVector by lazy { lunar("Upload", false, "M12 3v12" to false, "m17 8-5-5-5 5" to false, "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" to false) }
    val Verified: ImageVector by lazy { lunar("Verified", false, "M3.85 8.62a4 4 0 0 1 4.78-4.77 4 4 0 0 1 6.74 0 4 4 0 0 1 4.78 4.78 4 4 0 0 1 0 6.74 4 4 0 0 1-4.77 4.78 4 4 0 0 1-6.75 0 4 4 0 0 1-4.78-4.77 4 4 0 0 1 0-6.76Z" to false, "m9 12 2 2 4-4" to false) }
    val VerifiedUser: ImageVector by lazy { lunar("VerifiedUser", false, "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z" to false, "m9 12 2 2 4-4" to false) }
    val Vibration: ImageVector by lazy { lunar("Vibration", false, "m2 8 2 2-2 2 2 2-2 2" to false, "m22 8-2 2 2 2-2 2 2 2" to false, "M9 5H15A1 1 0 0 1 16 6V18A1 1 0 0 1 15 19H9A1 1 0 0 1 8 18V6A1 1 0 0 1 9 5Z" to false) }
    val Videocam: ImageVector by lazy { lunar("Videocam", false, "m16 13 5.223 3.482a.5.5 0 0 0 .777-.416V7.87a.5.5 0 0 0-.752-.432L16 10.5" to false, "M4 6H14A2 2 0 0 1 16 8V16A2 2 0 0 1 14 18H4A2 2 0 0 1 2 16V8A2 2 0 0 1 4 6Z" to false) }
    val VideocamOff: ImageVector by lazy { lunar("VideocamOff", false, "M10.66 6H14a2 2 0 0 1 2 2v2.5l5.248-3.062A.5.5 0 0 1 22 7.87v8.196" to false, "M16 16a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h2" to false, "m2 2 20 20" to false) }
    val Visibility: ImageVector by lazy { lunar("Visibility", false, "M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0" to false, "M9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12Z" to false) }
    val VisibilityOff: ImageVector by lazy { lunar("VisibilityOff", false, "M10.733 5.076a10.744 10.744 0 0 1 11.205 6.575 1 1 0 0 1 0 .696 10.747 10.747 0 0 1-1.444 2.49" to false, "M14.084 14.158a3 3 0 0 1-4.242-4.242" to false, "M17.479 17.499a10.75 10.75 0 0 1-15.417-5.151 1 1 0 0 1 0-.696 10.75 10.75 0 0 1 4.446-5.143" to false, "m2 2 20 20" to false) }
    val VolumeUp: ImageVector by lazy { lunar("VolumeUp", true, "M11 4.702a.705.705 0 0 0-1.203-.498L6.413 7.587A1.4 1.4 0 0 1 5.416 8H3a1 1 0 0 0-1 1v6a1 1 0 0 0 1 1h2.416a1.4 1.4 0 0 1 .997.413l3.383 3.384A.705.705 0 0 0 11 19.298z" to false, "M16 9a5 5 0 0 1 0 6" to false, "M19.364 18.364a9 9 0 0 0 0-12.728" to false) }
    val Warning: ImageVector by lazy { lunar("Warning", false, "m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3" to false, "M12 9v4" to false, "M12 17h.01" to false) }
    val Wifi: ImageVector by lazy { lunar("Wifi", false, "M12 20h.01" to false, "M2 8.82a15 15 0 0 1 20 0" to false, "M5 12.859a10 10 0 0 1 14 0" to false, "M8.5 16.429a5 5 0 0 1 7 0" to false) }
    val WifiOff: ImageVector by lazy { lunar("WifiOff", false, "M12 20h.01" to false, "M8.5 16.429a5 5 0 0 1 7 0" to false, "M5 12.859a10 10 0 0 1 5.17-2.69" to false, "M19 12.859a10 10 0 0 0-2.007-1.523" to false, "M2 8.82a15 15 0 0 1 4.177-2.643" to false, "M22 8.82a15 15 0 0 0-11.288-3.764" to false, "m2 2 20 20" to false) }

    private fun lunar(name: String, mirror: Boolean, vararg parts: Pair<String, Boolean>): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = mirror,
        ).apply {
            val ink = SolidColor(Color.Black)
            parts.forEach { (data, filled) ->
                addPath(
                    pathData = PathParser().parsePathString(data).toNodes(),
                    fill = if (filled) ink else null,
                    stroke = if (filled) null else ink,
                    strokeLineWidth = if (filled) 0f else 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
