package shiroikuma.kuruma

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.prototux.aare.R
import org.json.JSONObject

/**
 * Whether the black-yellow look is drawn here: always on the phone, and on the car screen while
 * the fork's own theme is the chosen one. The drop-in widgets draw Material's own while it is off.
 */
val LocalSkActive = staticCompositionLocalOf { false }

/** Whether this part of the screen is the car's (its roles and measures differ from the phone's). */
val LocalSkCar = staticCompositionLocalOf { false }

/** Inside the car screen's bar: its buttons have a frame width and colour of their own. */
val LocalSkBar = staticCompositionLocalOf { false }

/** The three kinds of item of the bar; each has its own position across it. */
enum class SkBarKind(val size: SkSize) { CLOCK(SkSize.CAR_BAR_CLOCK_ALIGN), STATUS(SkSize.CAR_BAR_STATUS_ALIGN), APPS(SkSize.CAR_BAR_ALIGN) }

/** Where the bar stands, inside the fork's bar; null anywhere else. */
class SkBarPlace(val horizontal: Boolean, val onRight: Boolean) {
    /** The bias of [kind] across the bar: 0 % stands at the screen's edge, 100 % at the edge towards the content. */
    fun bias(kind: SkBarKind): Float = ((SkUi.size(kind.size) - 50) / 50f).let { if (horizontal || onRight) -it else it }
}
val LocalSkBarPlace = staticCompositionLocalOf<SkBarPlace?> { null }

/** Where the bar's items stand across it, and an icon inside its button: the centre in upstream's themes. */
val LocalSkBarAlign = staticCompositionLocalOf<androidx.compose.ui.Alignment> { androidx.compose.ui.Alignment.Center }

/** The sections of the UI page a role, a measure or a font is set in. */
enum class SkGroup { FOUNDATION, TEXT, BUTTONS, SWITCHES, DIALOGS, MENUS, LISTS, FILTERS, FILES, CAR, SECTION_ICONS }

/**
 * The role table. The two primaries and the colours that carry a meaning are written here, once,
 * and nowhere else in the fork: everything the fork draws reads a role.
 */
enum class SkRole(val key: String, val group: SkGroup, val default: Int, @StringRes val label: Int) {
    // Foundation
    ACCENT("accent", SkGroup.FOUNDATION, Sk.YELLOW, R.string.sk_role_accent),
    GROUND("ground", SkGroup.FOUNDATION, Sk.BLACK, R.string.sk_role_ground),
    SELECTED_GROUND("selected_ground", SkGroup.FOUNDATION, 0xFF333300.toInt(), R.string.sk_role_selected_ground),
    SELECTED_TEXT("selected_text", SkGroup.FOUNDATION, Sk.YELLOW, R.string.sk_role_selected_text),
    WARNING("warning", SkGroup.FOUNDATION, Sk.RED, R.string.sk_role_warning),
    PROGRESS("progress", SkGroup.FOUNDATION, Sk.YELLOW, R.string.sk_role_progress),

    // Text
    TEXT_HEADING("text_heading", SkGroup.TEXT, Sk.YELLOW, R.string.sk_role_text_heading),
    TEXT_BODY("text_body", SkGroup.TEXT, Sk.YELLOW, R.string.sk_role_text_body),
    TEXT_NOTE("text_note", SkGroup.TEXT, Sk.DIM_GOLD, R.string.sk_role_text_note),
    TEXT_UNSET("text_unset", SkGroup.TEXT, Sk.RED, R.string.sk_role_text_unset),
    FIELD_FRAME("field_frame", SkGroup.TEXT, Sk.YELLOW, R.string.sk_role_field_frame),
    FIELD_TEXT("field_text", SkGroup.TEXT, Sk.YELLOW, R.string.sk_role_field_text),
    FIELD_CURSOR("field_cursor", SkGroup.TEXT, Sk.YELLOW, R.string.sk_role_field_cursor),

    // Buttons
    PILL_FRAME("pill_frame", SkGroup.BUTTONS, Sk.YELLOW, R.string.sk_role_pill_frame),
    PILL_TEXT("pill_text", SkGroup.BUTTONS, Sk.YELLOW, R.string.sk_role_pill_text),
    PILL_GROUND("pill_ground", SkGroup.BUTTONS, Sk.BLACK, R.string.sk_role_pill_ground),
    PILL_DESTRUCTIVE("pill_destructive", SkGroup.BUTTONS, Sk.RED, R.string.sk_role_pill_destructive),
    ICON_BUTTON("icon_button", SkGroup.BUTTONS, Sk.YELLOW, R.string.sk_role_icon_button),

    // Switches and selection marks
    SWITCH_ON("switch_on", SkGroup.SWITCHES, Sk.YELLOW, R.string.sk_role_switch_on),
    SWITCH_OFF("switch_off", SkGroup.SWITCHES, Sk.SWITCH_OFF, R.string.sk_role_switch_off),
    MARK_ON("mark_on", SkGroup.SWITCHES, Sk.YELLOW, R.string.sk_role_mark_on),
    MARK_OFF("mark_off", SkGroup.SWITCHES, Sk.SWITCH_OFF, R.string.sk_role_mark_off),
    CHIP_ON("chip_on", SkGroup.SWITCHES, Sk.YELLOW, R.string.sk_role_chip_on),
    CHIP_OFF("chip_off", SkGroup.SWITCHES, Sk.SWITCH_OFF, R.string.sk_role_chip_off),
    CHIP_GROUND("chip_ground", SkGroup.SWITCHES, Sk.BLACK, R.string.sk_role_chip_ground),
    SLIDER_ACTIVE("slider_active", SkGroup.SWITCHES, Sk.YELLOW, R.string.sk_role_slider_active),
    SLIDER_TRACK("slider_track", SkGroup.SWITCHES, Sk.SWITCH_OFF, R.string.sk_role_slider_track),

    // Dialogs
    DIALOG_GROUND("dialog_ground", SkGroup.DIALOGS, Sk.BLACK, R.string.sk_role_dialog_ground),
    DIALOG_FRAME("dialog_frame", SkGroup.DIALOGS, Sk.YELLOW, R.string.sk_role_dialog_frame),
    DIALOG_TITLE("dialog_title", SkGroup.DIALOGS, Sk.YELLOW, R.string.sk_role_dialog_title),
    DIALOG_TEXT("dialog_text", SkGroup.DIALOGS, Sk.YELLOW, R.string.sk_role_dialog_text),

    // Menus
    MENU_GROUND("menu_ground", SkGroup.MENUS, Sk.BLACK, R.string.sk_role_menu_ground),
    MENU_FRAME("menu_frame", SkGroup.MENUS, Sk.YELLOW, R.string.sk_role_menu_frame),
    MENU_LABEL("menu_label", SkGroup.MENUS, Sk.YELLOW, R.string.sk_role_menu_label),
    MENU_DIVIDER("menu_divider", SkGroup.MENUS, Sk.DARK_ACCENT, R.string.sk_role_menu_divider),
    ICON_VIEW("icon_view", SkGroup.MENUS, Sk.YELLOW, R.string.sk_role_icon_view),
    ICON_CALL("icon_call", SkGroup.MENUS, Sk.GREEN, R.string.sk_role_icon_call),
    ICON_MESSAGE("icon_message", SkGroup.MENUS, Sk.HEAVY_BLUE, R.string.sk_role_icon_message),
    ICON_CONTACT("icon_contact", SkGroup.MENUS, Sk.LIGHT_BLUE, R.string.sk_role_icon_contact),
    ICON_SHARE("icon_share", SkGroup.MENUS, Sk.ORANGE, R.string.sk_role_icon_share),
    ICON_BLOCK("icon_block", SkGroup.MENUS, Sk.ROSE, R.string.sk_role_icon_block),
    ICON_DELETE("icon_delete", SkGroup.MENUS, Sk.RED, R.string.sk_role_icon_delete),

    // Lists, cards and the page's own lines
    CARD_GROUND("card_ground", SkGroup.LISTS, Sk.BLACK, R.string.sk_role_card_ground),
    CARD_FRAME("card_frame", SkGroup.LISTS, Sk.YELLOW, R.string.sk_role_card_frame),
    LIST_PRIMARY("list_primary", SkGroup.LISTS, Sk.YELLOW, R.string.sk_role_list_primary),
    LIST_SECONDARY("list_secondary", SkGroup.LISTS, Sk.DIM_GOLD, R.string.sk_role_list_secondary),
    LIST_DIVIDER("list_divider", SkGroup.LISTS, Sk.DARK_ACCENT, R.string.sk_role_list_divider),
    ROW_RULE("row_rule", SkGroup.LISTS, Sk.DIM_GOLD, R.string.sk_role_row_rule),
    CHIP_FRAME("chip_frame", SkGroup.LISTS, Sk.YELLOW, R.string.sk_role_chip_frame),
    CHIP_TEXT("chip_text", SkGroup.LISTS, Sk.YELLOW, R.string.sk_role_chip_text),

    // The car screen
    CAR_GROUND("car_ground", SkGroup.CAR, Sk.BLACK, R.string.sk_role_car_ground),
    CAR_ACCENT("car_accent", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_accent),
    CAR_TEXT("car_text", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_text),
    CAR_NOTE("car_note", SkGroup.CAR, Sk.DIM_GOLD, R.string.sk_role_car_note),
    CAR_CLOCK("car_clock", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_clock),
    CAR_KANJI_CLOCK("car_kanji_clock", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_kanji_clock),
    CAR_CARD_GROUND("car_card_ground", SkGroup.CAR, Sk.BLACK, R.string.sk_role_car_card_ground),
    CAR_CARD_FRAME("car_card_frame", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_card_frame),
    CAR_BAR_GROUND("car_bar_ground", SkGroup.CAR, Sk.BLACK, R.string.sk_role_car_bar_ground),
    CAR_BAR_FRAME("car_bar_frame", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_bar_frame),
    CAR_BAR_RECORDING("car_bar_recording", SkGroup.CAR, Sk.RED, R.string.sk_role_car_bar_recording),
    CAR_BUTTON_FRAME("car_button_frame", SkGroup.CAR, Sk.YELLOW, R.string.sk_role_car_button_frame),
    CAR_BUTTON_GROUND("car_button_ground", SkGroup.CAR, Sk.BLACK, R.string.sk_role_car_button_ground),
    CAR_SELECTED_GROUND("car_selected_ground", SkGroup.CAR, 0xFF333300.toInt(), R.string.sk_role_car_selected_ground),
    CAR_DIVIDER("car_divider", SkGroup.CAR, Sk.DARK_ACCENT, R.string.sk_role_car_divider),
    CAR_WARNING("car_warning", SkGroup.CAR, Sk.RED, R.string.sk_role_car_warning),
    CAR_ACCEPT("car_accept", SkGroup.CAR, Sk.GREEN, R.string.sk_role_car_accept),
    CAR_DECLINE("car_decline", SkGroup.CAR, Sk.RED, R.string.sk_role_car_decline),

    // Section icons: what kind of thing a section of the page is
    // Filters (black-yellow skill, "Filters"): the head over a narrowed list.
    FILTER_ON("filter_on", SkGroup.FILTERS, Sk.YELLOW, R.string.sk_role_filter_on),
    FILTER_OFF("filter_off", SkGroup.FILTERS, Sk.DIM_GOLD, R.string.sk_role_filter_off),
    FILTER_COUNT("filter_count", SkGroup.FILTERS, Sk.YELLOW, R.string.sk_role_filter_count),
    FILTER_BADGE("filter_badge", SkGroup.FILTERS, Sk.YELLOW, R.string.sk_role_filter_badge),
    FILTER_HELP("filter_help", SkGroup.FILTERS, Sk.DIM_GOLD, R.string.sk_role_filter_help),
    FILTER_IN_CAR("filter_in_car", SkGroup.FILTERS, Sk.GREEN, R.string.sk_role_filter_in_car),
    FILTER_HIDDEN("filter_hidden", SkGroup.FILTERS, Sk.RED, R.string.sk_role_filter_hidden),
    FILTER_KIND("filter_kind", SkGroup.FILTERS, Sk.LIGHT_BLUE, R.string.sk_role_filter_kind),

    // The file dialog: what it is open for, the directories, and the files that cannot be taken
    FILE_SURROUND("file_surround", SkGroup.FILES, Sk.SURROUND, R.string.sk_role_file_surround),
    FILE_SAVE("file_save", SkGroup.FILES, Sk.ORANGE, R.string.sk_role_file_save),
    FILE_OPEN("file_open", SkGroup.FILES, Sk.LIGHT_BLUE, R.string.sk_role_file_open),
    FILE_DIRECTORY("file_directory", SkGroup.FILES, Sk.HEAVY_BLUE, R.string.sk_role_file_directory),
    FILE_NAME("file_name", SkGroup.FILES, Sk.LIGHT_BLUE, R.string.sk_role_file_name),
    FILE_BOX_FRAME("file_box_frame", SkGroup.FILES, Sk.DARK_ACCENT, R.string.sk_role_file_box_frame),
    FILE_MARK("file_mark", SkGroup.FILES, Sk.YELLOW, R.string.sk_role_file_mark),
    FILE_BACK("file_back", SkGroup.FILES, Sk.SWITCH_OFF, R.string.sk_role_file_back),
    FILE_TOOL("file_tool", SkGroup.FILES, Sk.YELLOW, R.string.sk_role_file_tool),
    FILE_ROW_LINE("file_row_line", SkGroup.FILES, Sk.ROW_LINE, R.string.sk_role_file_row_line),
    FILE_GRIP("file_grip", SkGroup.FILES, Sk.YELLOW, R.string.sk_role_file_grip),
    SEARCH_NAME("search_name", SkGroup.FILES, Sk.ROSE, R.string.sk_role_search_name),
    SEARCH_TAGS("search_tags", SkGroup.FILES, Sk.LIGHT_BLUE, R.string.sk_role_search_tags),
    SEARCH_REGEX("search_regex", SkGroup.FILES, Sk.ORANGE, R.string.sk_role_search_regex),
    SEARCH_HOW("search_how", SkGroup.FILES, Sk.HEAVY_BLUE, R.string.sk_role_search_how),
    FOUND_KINDS("found_kinds", SkGroup.FILES, Sk.HEAVY_BLUE, R.string.sk_role_found_kinds),
    FOUND_CODES("found_codes", SkGroup.FILES, Sk.YELLOW, R.string.sk_role_found_codes),
    FOUND_YEARS("found_years", SkGroup.FILES, Sk.ORANGE, R.string.sk_role_found_years),
    FOUND_DIRECTORIES("found_directories", SkGroup.FILES, Sk.WHITE, R.string.sk_role_found_directories),
    FOUND_PICTURES("found_pictures", SkGroup.FILES, Sk.LIGHT_BLUE, R.string.sk_role_found_pictures),
    FOUND_VIDEOS("found_videos", SkGroup.FILES, Sk.ROSE, R.string.sk_role_found_videos),
    FOUND_AUDIO("found_audio", SkGroup.FILES, Sk.ORANGE, R.string.sk_role_found_audio),
    FOUND_DOCUMENTS("found_documents", SkGroup.FILES, Sk.YELLOW, R.string.sk_role_found_documents),
    FOUND_ARCHIVES("found_archives", SkGroup.FILES, Sk.SWITCH_OFF, R.string.sk_role_found_archives),
    FOUND_APPS("found_apps", SkGroup.FILES, Sk.RED, R.string.sk_role_found_apps),
    FOUND_OTHER("found_other", SkGroup.FILES, Sk.GREY, R.string.sk_role_found_other),

    SEC_BASE("sec_base", SkGroup.SECTION_ICONS, Sk.YELLOW, R.string.sk_role_sec_base),
    SEC_CONTROLS("sec_controls", SkGroup.SECTION_ICONS, Sk.GREEN, R.string.sk_role_sec_controls),
    SEC_WORDS("sec_words", SkGroup.SECTION_ICONS, Sk.LIGHT_BLUE, R.string.sk_role_sec_words),
    SEC_FRAME("sec_frame", SkGroup.SECTION_ICONS, Sk.HEAVY_BLUE, R.string.sk_role_sec_frame),
    SEC_REACH("sec_reach", SkGroup.SECTION_ICONS, Sk.ORANGE, R.string.sk_role_sec_reach),
    SEC_WARN("sec_warn", SkGroup.SECTION_ICONS, Sk.RED, R.string.sk_role_sec_warn),
    SEC_FLASH("sec_flash", SkGroup.SECTION_ICONS, Sk.ROSE, R.string.sk_role_sec_flash),
}

/** How a measure is counted and shown. */
enum class SkUnit { DP_HUNDREDTHS, DP, SP, PERCENT, WEIGHT }

/** Every measure the page sets with a slider. Frame widths go down to 0. */
enum class SkSize(val key: String, val group: SkGroup, val default: Int, val min: Int, val max: Int, val step: Int, val unit: SkUnit, @StringRes val label: Int) {
    TEXT_SCALE("text_scale", SkGroup.TEXT, 100, 70, 160, 5, SkUnit.PERCENT, R.string.sk_size_text_scale),
    TEXT_WEIGHT("text_weight", SkGroup.TEXT, 400, 100, 900, 100, SkUnit.WEIGHT, R.string.sk_size_text_weight),
    HEADING_SIZE("heading_size", SkGroup.TEXT, 20, 12, 36, 1, SkUnit.SP, R.string.sk_size_heading_size),
    HEADING_WEIGHT("heading_weight", SkGroup.TEXT, 700, 100, 900, 100, SkUnit.WEIGHT, R.string.sk_size_heading_weight),
    LABEL_SIZE("label_size", SkGroup.TEXT, 16, 10, 28, 1, SkUnit.SP, R.string.sk_size_label_size),
    NOTE_SIZE("note_size", SkGroup.TEXT, 13, 8, 24, 1, SkUnit.SP, R.string.sk_size_note_size),

    PILL_MAIN("pill_main", SkGroup.BUTTONS, 300, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_pill_main),
    PILL_REGULAR("pill_regular", SkGroup.BUTTONS, 125, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_pill_regular),
    PILL_ROUNDNESS("pill_roundness", SkGroup.BUTTONS, 100, 0, 100, 5, SkUnit.PERCENT, R.string.sk_size_pill_roundness),

    SWITCH_OUTLINE("switch_outline", SkGroup.SWITCHES, 200, 0, 600, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_switch_outline),

    DIALOG_FRAME("dialog_frame_width", SkGroup.DIALOGS, 125, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_dialog_frame),
    DIALOG_RADIUS("dialog_radius", SkGroup.DIALOGS, 20, 0, 40, 1, SkUnit.DP, R.string.sk_size_dialog_radius),

    MENU_FRAME("menu_frame_width", SkGroup.MENUS, 125, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_menu_frame),

    CARD_FRAME("card_frame_width", SkGroup.LISTS, 125, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_card_frame),
    CARD_RADIUS("card_radius", SkGroup.LISTS, 20, 0, 40, 1, SkUnit.DP, R.string.sk_size_card_radius),
    DIVIDER("divider_width", SkGroup.LISTS, 100, 0, 400, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_divider),
    INDENT("indent", SkGroup.LISTS, 28, 8, 56, 2, SkUnit.DP, R.string.sk_size_indent),
    ROW_PADDING("row_padding", SkGroup.LISTS, 2, 0, 16, 1, SkUnit.DP, R.string.sk_size_row_padding),
    GROUP_SPACING("group_spacing", SkGroup.LISTS, 14, 0, 40, 1, SkUnit.DP, R.string.sk_size_group_spacing),

    FILTER_FRAME_OFF("filter_frame_off", SkGroup.FILTERS, 125, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_filter_frame_off),
    FILTER_FRAME_ON("filter_frame_on", SkGroup.FILTERS, 300, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_filter_frame_on),
    FILTER_GLOW("filter_glow", SkGroup.FILTERS, 100, 0, 200, 5, SkUnit.PERCENT, R.string.sk_size_filter_glow),
    FILTER_BAR("filter_bar", SkGroup.FILTERS, 7, 2, 24, 1, SkUnit.DP, R.string.sk_size_filter_bar),
    FILTER_BAR_CHOSEN("filter_bar_chosen", SkGroup.FILTERS, 12, 2, 32, 1, SkUnit.DP, R.string.sk_size_filter_bar_chosen),
    FILTER_DIM("filter_dim", SkGroup.FILTERS, 38, 0, 100, 1, SkUnit.PERCENT, R.string.sk_size_filter_dim),
    FILTER_BADGE("filter_badge", SkGroup.FILTERS, 18, 10, 32, 1, SkUnit.DP, R.string.sk_size_filter_badge),
    FILTER_CHIP("filter_chip", SkGroup.FILTERS, 32, 24, 56, 1, SkUnit.DP, R.string.sk_size_filter_chip),
    FILTER_PANEL_RADIUS("filter_panel_radius", SkGroup.FILTERS, 14, 0, 32, 1, SkUnit.DP, R.string.sk_size_filter_panel_radius),

    CAR_TEXT_SCALE("car_text_scale", SkGroup.CAR, 100, 70, 160, 5, SkUnit.PERCENT, R.string.sk_size_car_text_scale),
    CAR_TEXT_WEIGHT("car_text_weight", SkGroup.CAR, 500, 100, 900, 100, SkUnit.WEIGHT, R.string.sk_size_car_text_weight),
    CAR_CLOCK_SIZE("car_clock_size", SkGroup.CAR, 16, 8, 48, 1, SkUnit.SP, R.string.sk_size_car_clock_size),
    CAR_CLOCK_WEIGHT("car_clock_weight", SkGroup.CAR, 500, 100, 900, 100, SkUnit.WEIGHT, R.string.sk_size_car_clock_weight),
    CAR_BAR_WIDTH("car_bar_width", SkGroup.CAR, 96, 0, 240, 1, SkUnit.DP, R.string.sk_size_car_bar_width),
    CAR_BAR_PADDING("car_bar_padding", SkGroup.CAR, 16, 0, 40, 1, SkUnit.DP, R.string.sk_size_car_bar_padding),
    CAR_BAR_BUTTON("car_bar_button", SkGroup.CAR, 76, 24, 200, 1, SkUnit.DP, R.string.sk_size_car_bar_button),
    CAR_BAR_GAP("car_bar_gap", SkGroup.CAR, 8, 0, 40, 1, SkUnit.DP, R.string.sk_size_car_bar_gap),
    CAR_BAR_STATUS("car_bar_status", SkGroup.CAR, 22, 8, 64, 1, SkUnit.DP, R.string.sk_size_car_bar_status),
    CAR_MAP_RECORDING("car_map_recording", SkGroup.CAR, 20, 5, 60, 1, SkUnit.PERCENT, R.string.sk_size_car_map_recording),
    CAR_BAR_ICON("car_bar_icon", SkGroup.CAR, 100, 40, 400, 5, SkUnit.PERCENT, R.string.sk_size_car_bar_icon),
    CAR_BAR_CLOCK_ALIGN("car_bar_clock_align", SkGroup.CAR, 50, 0, 100, 5, SkUnit.PERCENT, R.string.sk_size_car_bar_clock_align),
    CAR_BAR_STATUS_ALIGN("car_bar_status_align", SkGroup.CAR, 50, 0, 100, 5, SkUnit.PERCENT, R.string.sk_size_car_bar_status_align),
    CAR_BAR_ALIGN("car_bar_align", SkGroup.CAR, 50, 0, 100, 5, SkUnit.PERCENT, R.string.sk_size_car_bar_align),
    CAR_BAR_FRAME("car_bar_frame_width", SkGroup.CAR, 0, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_car_bar_frame),
    CAR_GUTTER("car_gutter", SkGroup.CAR, 12, 0, 40, 1, SkUnit.DP, R.string.sk_size_car_gutter),
    CAR_SIDE_WIDTH("car_side_width", SkGroup.CAR, 62, 10, 100, 1, SkUnit.PERCENT, R.string.sk_size_car_side_width),
    CAR_CARD_FRAME("car_card_frame_width", SkGroup.CAR, 200, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_car_card_frame),
    CAR_CARD_RADIUS("car_card_radius", SkGroup.CAR, 28, 0, 48, 1, SkUnit.DP, R.string.sk_size_car_card_radius),
    CAR_BUTTON_FRAME("car_button_frame_width", SkGroup.CAR, 150, 0, 800, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_car_button_frame),
    CAR_MAIN_FRAME("car_main_frame_width", SkGroup.CAR, 400, 0, 1000, 25, SkUnit.DP_HUNDREDTHS, R.string.sk_size_car_main_frame),
}

/** The settable fonts. A value is an id of [SkFonts]. */
enum class SkFont(val key: String, @StringRes val label: Int) {
    PHONE_TEXT("phone_text", R.string.sk_font_phone_text),
    PHONE_HEADING("phone_heading", R.string.sk_font_phone_heading),
    CAR_TEXT("car_text", R.string.sk_font_car_text),
    CAR_CLOCK("car_clock", R.string.sk_font_car_clock),
    /** The brush face of the kanji clock card ([SkKanjiClock]). */
    CAR_KANJI("car_kanji", R.string.sk_font_car_kanji),
}

/** The values written once: the two primaries, and the colours that carry a meaning. */
object Sk {
    const val YELLOW = 0xFFFFFF00.toInt()
    const val WHITE = 0xFFFFFFFF.toInt()
    const val GREY = 0xFF9E9E9E.toInt()
    const val BLACK = 0xFF000000.toInt()
    /** The ground at 70 %: what a panel of almost the whole screen leaves of the app behind it. */
    const val SURROUND = 0xB3000000.toInt()
    const val DIM_GOLD = 0xFFC8C800.toInt()
    const val DARK_ACCENT = 0xFFB3B300.toInt()
    const val SWITCH_OFF = 0xFF8C8C00.toInt()
    const val RED = 0xFFFF0000.toInt()
    const val GREEN = 0xFF00A550.toInt()
    const val LIGHT_BLUE = 0xFF00B0FF.toInt()
    const val HEAVY_BLUE = 0xFF0066FF.toInt()
    const val ORANGE = 0xFFFF8000.toInt()
    const val ROSE = 0xFFFF3D7F.toInt()
    /** The accent mixed 30 in 100 into the ground. */
    const val ROW_LINE = 0xFF4D4D00.toInt()

    /** The id of the fork's car theme, stored in the settings: never change it. */
    const val CAR_THEME_ID = "shiroikuma"
}

/**
 * The store behind the UI page: every role, measure and font, the page's own arrangement and the
 * app's language, in one preferences file of the fork's ("shiroikuma_ui"), mirrored into Compose
 * state so that a change is drawn at once, on the phone and on the car screen.
 */
object SkUi {
    const val PREFS = "shiroikuma_ui"
    /** What the file dialog remembers — order, looks, the directories used last, the tag list's path —: things of this phone, in no export. */
    const val FILES_PREFS = "shiroikuma_files"
    private const val FILES_REFUSED = "files_refused"
    private const val RECENT = "recent_colors"
    private const val ORDER = "section_order"
    private const val OPEN = "sections_open"
    const val LANGUAGE = "app_language"
    private const val EXPORT_DIR = "export_dir"
    private const val MIC_BUTTON = "mic_button"
    private const val BAR_BELL = "bar_bell"
    private const val WHOLE_SCREEN = "whole_screen"
    private const val CLOCK_24 = "clock_24"
    private const val CAR_LINK = "car_link"
    private const val KANJI_CLOCK = "kanji_clock"
    private const val KANJI_LAYOUT = "kanji_layout"
    /** The dashboard of the UI page, JSON ([SkDash]); the car screen's size and the navigation apps seen, for its rows. */
    private const val DASHBOARD = "dashboard"
    private const val LAYOUTS = "layouts"
    private const val BAR_ON_HOME = "bar_on_home"
    private const val CAR_KEY_CODES = "car_key_codes"
    private const val CAR_KEY_HOLDS = "car_key_holds"
    private const val EXTRA_CHANNELS = "extra_channels"
    private const val DASH_SCREEN = "dash_screen"
    private const val DASH_APPS = "dash_apps"
    /** How high the pinned preview of a section was dragged ([skPreviewHeights]); this phone's, not exported. */
    private const val PREVIEW_HEIGHTS = "preview_heights"
    /** What the car's keys run in 白い熊 自由作業盤, JSON ([SkCarKeys]). */
    private const val CAR_KEY_TASKS = "car_key_tasks"
    /** The filter heads' order and pins, JSON per screen ([SkFilterLayout]). */
    private const val FILTER_LAYOUT = "filter_layout"
    /** Per screen: whether the fold-under is open, and whether it shows every chip ("flt_open_<screen>", "flt_wide_<screen>"). */
    private const val FILTER_FLAG = "flt_"
    private const val RECENT_MAX = 12

    private var prefs: SharedPreferences? = null
    private val colors = mutableStateMapOf<SkRole, Int>()
    private val sizes = mutableStateMapOf<SkSize, Int>()
    private val fonts = mutableStateMapOf<SkFont, String>()

    /** Bumped by every change: what a theme built from the roles is remembered against. */
    var revision by mutableIntStateOf(0)
        private set

    /** Bumped when a font file is imported or removed. */
    var fontRevision by mutableIntStateOf(0)
        private set

    var recentColors by mutableStateOf<List<Int>>(emptyList())
        private set
    var sectionOrder by mutableStateOf<List<String>>(emptyList())
        private set
    var openSections by mutableStateOf<Set<String>>(emptySet())
        private set

    /** The backup directory, as the tree address the system's directory picker gave; empty while none is set. */
    var exportDir by mutableStateOf("")
        private set

    /** Whether the car's bar shows the microphone button. Off by default (白い熊, 2026-12-04); the steering wheel's voice button works either way. */
    var micButton by mutableStateOf(false)
        private set

    /** Whether the car's bar shows the notification bell. On by default; the notifications stay in the apps list (白い熊, 2026-12-22). */
    var barBell by mutableStateOf(true)
        private set

    /** Whether the car screen also uses the insets the car asks to keep free ([skWholeScreen]). On by default (白い熊, 2026-12-25). */
    var wholeScreen by mutableStateOf(true)
        private set

    /** The filter heads' order and pins ([SkFilterLayout]); empty = every screen in its built-in order. */
    var filterLayout by mutableStateOf("")
        private set

    fun storeFilterLayout(encoded: String) {
        filterLayout = encoded
        prefs?.edit()?.putString(FILTER_LAYOUT, encoded)?.apply()
    }

    /** Maintenance → "Reset filter order": every head's groups, chips and pins back to the built-in order. */
    fun resetFilterLayout() {
        filterLayout = ""
        prefs?.edit()?.remove(FILTER_LAYOUT)?.apply()
    }

    fun filterFlag(name: String, screen: String): Boolean = (prefs?.getInt("$FILTER_FLAG${name}_$screen", 0) ?: 0) != 0

    fun storeFilterFlag(name: String, screen: String, on: Boolean) {
        prefs?.edit()?.putInt("$FILTER_FLAG${name}_$screen", if (on) 1 else 0)?.apply()
    }

    /**
     * Whether the car link goes through 考直 while 白い熊 車 is inside its VPN ([SkCarLink]). On by
     * default (白い熊, 2026-12-19); off = always connect to the car's Wi-Fi directly, as upstream does.
     */
    var carLink by mutableStateOf(true)
        private set

    fun storeCarLink(on: Boolean) {
        carLink = on
        prefs?.edit()?.putInt(CAR_LINK, if (on) 1 else 0)?.apply()
    }

    /** The car keys' tasks of 白い熊 自由作業盤, as [SkCarKeys.encode] writes them; empty = none. */
    var carKeyTasks by mutableStateOf("")
        private set

    fun storeCarKeyTasks(encoded: String) {
        carKeyTasks = encoded
        prefs?.edit()?.apply { if (encoded.isEmpty()) remove(CAR_KEY_TASKS) else putString(CAR_KEY_TASKS, encoded) }?.apply()
    }

    /** The places of the car screen that show 24-hour time whatever the phone's setting: one bit per [SkClockPlace]. 0 by default. */
    var clock24 by mutableStateOf(0)
        private set

    fun clock24(place: SkClockPlace): Boolean = skClockHas(clock24, place)

    fun storeClock24(place: SkClockPlace, on: Boolean) {
        clock24 = skClockSet(clock24, place, on)
        prefs?.edit()?.putInt(CLOCK_24, clock24)?.apply()
    }

    /**
     * Whether the clock card of the car's home screen is the kanji clock ([SkKanjiClock]). On by default
     * (白い熊, 2026-12-22); off, the style chosen on upstream's page "Clock and custom cards" is shown.
     */
    val kanjiClock: Boolean get() = if (SkDash.on) SkDash.active.kanji else kanjiClockAlone
    private var kanjiClockAlone by mutableStateOf(true)

    fun storeKanjiClock(on: Boolean) {
        kanjiClockAlone = on
        if (SkDash.on) SkDash.activeKanji(on)
        prefs?.edit()?.putInt(KANJI_CLOCK, if (on) 1 else 0)?.apply()
    }

    /** The kanji clock's form, one of [SK_KANJI_FORMS]. Chosen, never changed by the card's shape. */
    val kanjiLayout: Int get() = if (SkDash.on) SkDash.active.kanjiForm else kanjiLayoutAlone
    private var kanjiLayoutAlone by mutableStateOf(SK_KANJI_LOW)

    fun storeKanjiLayout(layout: Int) {
        kanjiLayoutAlone = layout.coerceIn(0, SK_KANJI_FORMS - 1)
        if (SkDash.on) SkDash.clockForm(SkDash.active.id, kanjiLayoutAlone)
        prefs?.edit()?.putInt(KANJI_LAYOUT, kanjiLayoutAlone)?.apply()
    }

    /** The bar on the car's home screen while a layout with the map or the music is there. Off by default (白い熊, 2026-12-23); every other screen has it always. */
    var barOnHome by mutableStateOf(false)
        private set

    fun storeBarOnHome(on: Boolean) {
        barOnHome = on
        prefs?.edit()?.putInt(BAR_ON_HOME, if (on) 1 else 0)?.apply()
    }

    /** The key codes the last car said it can send; this phone's note, not in the export. */
    var carKeyCodes by mutableStateOf<List<Int>>(emptyList())
        private set

    fun storeCarKeyCodes(codes: List<Int>) {
        carKeyCodes = codes
        prefs?.edit()?.putString(CAR_KEY_CODES, codes.joinToString(","))?.apply()
    }

    /** Which buttons the key test found able to be held ([skHoldTested]); about this phone's car, not in the export. */
    var carKeyHolds by mutableStateOf<Map<Int, Boolean>>(emptyMap())
        private set

    fun storeCarKeyHolds(tested: Map<Int, Boolean>) {
        if (tested == carKeyHolds) return
        carKeyHolds = tested
        prefs?.edit()?.putString(CAR_KEY_HOLDS, tested.entries.joinToString(",") { "${it.key}:${if (it.value) 1 else 0}" })?.apply()
    }

    private var app: Context? = null

    /** Upstream's setting follows the layout in use, so that its own page marks the right style. */
    internal fun stockClockChanged() {
        val c = app ?: return
        val face = SkDash.face ?: return
        val settings = net.prototux.aare.Settings(c)
        if (settings.clockFace != face) settings.clockFace = face
    }

    fun storeLayouts(encoded: String) { prefs?.edit()?.putString(LAYOUTS, encoded)?.apply() }
    fun storeDashScreen(size: String) { prefs?.edit()?.putString(DASH_SCREEN, size)?.apply() }
    fun storeDashApps(encoded: String) { prefs?.edit()?.putString(DASH_APPS, encoded)?.apply() }

    /** Per section of the page: the share of the screen its pinned preview was dragged to, per cent. */
    var previewHeights by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    fun storePreviewHeight(section: String, percent: Int) {
        previewHeights = previewHeights + (section to percent)
        prefs?.edit()?.putString(PREVIEW_HEIGHTS, previewHeights.entries.joinToString(",") { "${it.key}:${it.value}" })?.apply()
    }

    /** The test for the voice button ([SkExtraChannels]). A thing of this phone and its car, in no export. */
    var extraChannels by mutableStateOf(false)
        private set

    fun storeExtraChannels(on: Boolean) {
        extraChannels = on
        prefs?.edit()?.putInt(EXTRA_CHANNELS, if (on) 1 else 0)?.apply()
    }

    fun storeWholeScreen(on: Boolean) {
        wholeScreen = on
        prefs?.edit()?.putInt(WHOLE_SCREEN, if (on) 1 else 0)?.apply()
        SkCarScreen.changed()
    }

    fun storeBarBell(on: Boolean) {
        barBell = on
        prefs?.edit()?.putInt(BAR_BELL, if (on) 1 else 0)?.apply()
    }

    fun storeMicButton(on: Boolean) {
        micButton = on
        prefs?.edit()?.putInt(MIC_BUTTON, if (on) 1 else 0)?.apply()
    }

    fun storeExportDir(tree: String) {
        exportDir = tree
        prefs?.edit()?.putString(EXPORT_DIR, tree)?.apply()
    }

    /** Whether the access to all files was refused: Android's picker then comes without a question. A thing of this install, in no export. */
    var filesRefused by mutableStateOf(false)
        private set

    fun storeFilesRefused(refused: Boolean) {
        filesRefused = refused
        prefs?.edit()?.putBoolean(FILES_REFUSED, refused)?.apply()
    }

    /** Safe to call from anywhere, any number of times; the roles answer with their defaults before it. */
    fun init(context: Context) {
        if (prefs != null) return
        app = context.applicationContext
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        load()
        SkTagStore.load(context)
    }

    private fun load() {
        val p = prefs ?: return
        colors.clear(); sizes.clear(); fonts.clear()
        SkRole.entries.forEach { r -> if (p.contains("c_${r.key}")) colors[r] = p.getInt("c_${r.key}", r.default) }
        SkSize.entries.forEach { s -> if (p.contains("s_${s.key}")) sizes[s] = p.getInt("s_${s.key}", s.default).coerceIn(s.min, s.max) }
        SkFont.entries.forEach { f -> p.getString("f_${f.key}", null)?.let { fonts[f] = it } }
        recentColors = csv(p.getString(RECENT, "")).mapNotNull { it.toLongOrNull(16)?.toInt() }
        sectionOrder = csv(p.getString(ORDER, ""))
        openSections = csv(p.getString(OPEN, "")).toSet()
        exportDir = p.getString(EXPORT_DIR, "").orEmpty()
        filesRefused = p.getBoolean(FILES_REFUSED, false)
        micButton = p.getInt(MIC_BUTTON, 0) != 0
        barBell = p.getInt(BAR_BELL, 1) != 0
        wholeScreen = p.getInt(WHOLE_SCREEN, 1) != 0
        extraChannels = p.getInt(EXTRA_CHANNELS, 0) != 0
        clock24 = p.getInt(CLOCK_24, 0) and SK_CLOCK_ALL
        carLink = p.getInt(CAR_LINK, 1) != 0
        barOnHome = p.getInt(BAR_ON_HOME, 0) != 0
        carKeyCodes = csv(p.getString(CAR_KEY_CODES, "")).mapNotNull { it.toIntOrNull() }
        carKeyHolds = csv(p.getString(CAR_KEY_HOLDS, "")).mapNotNull { e -> e.substringBefore(':').toIntOrNull()?.let { it to e.endsWith(":1") } }.toMap()
        kanjiClockAlone = p.getInt(KANJI_CLOCK, 1) != 0
        kanjiLayoutAlone = p.getInt(KANJI_LAYOUT, SK_KANJI_LOW).coerceIn(0, SK_KANJI_FORMS - 1)
        filterLayout = p.getString(FILTER_LAYOUT, "").orEmpty()
        carKeyTasks = p.getString(CAR_KEY_TASKS, "").orEmpty()
        previewHeights = skPreviewHeights(p.getString(PREVIEW_HEIGHTS, "").orEmpty())
        val stored = p.getString(LAYOUTS, null)
        val first = SkLayout("first", SK_FIRST_LAYOUT, kanji = kanjiClockAlone, kanjiForm = kanjiLayoutAlone,
            face = app?.let { net.prototux.aare.Settings(it).clockFace } ?: net.prototux.aare.faces.FaceStore.PLAIN_CLOCK)
        SkDash.load(stored, p.getString(DASHBOARD, null), first, p.getString(DASH_SCREEN, null), p.getString(DASH_APPS, null))
        // The one arrangement of the builds before becomes the first layout, once.
        if (stored == null) storeLayouts(SkDash.encodeLayouts(SkDash.all))
        revision++
    }

    private fun csv(s: String?): List<String> = s.orEmpty().split(',').filter { it.isNotBlank() }

    fun argb(role: SkRole): Int = colors[role] ?: role.default
    fun color(role: SkRole): Color = Color(argb(role))
    fun isSet(role: SkRole): Boolean = role in colors

    fun setColor(role: SkRole, argb: Int) {
        colors[role] = argb
        prefs?.edit()?.putInt("c_${role.key}", argb)?.apply()
        revision++
    }

    fun resetColor(role: SkRole) {
        colors.remove(role)
        prefs?.edit()?.remove("c_${role.key}")?.apply()
        revision++
    }

    fun resetAllColors() {
        val e = prefs?.edit()
        SkRole.entries.forEach { e?.remove("c_${it.key}") }
        e?.apply()
        colors.clear()
        revision++
    }

    fun size(size: SkSize): Int = sizes[size] ?: size.default

    /** [size] in dp, for the measures counted in dp or hundredths of one. */
    fun dp(size: SkSize): Dp = if (size.unit == SkUnit.DP_HUNDREDTHS) (size(size) / 100f).dp else size(size).dp

    fun setSize(size: SkSize, value: Int) {
        val v = value.coerceIn(size.min, size.max)
        sizes[size] = v
        prefs?.edit()?.putInt("s_${size.key}", v)?.apply()
        revision++
    }

    fun resetSize(size: SkSize) {
        sizes.remove(size)
        prefs?.edit()?.remove("s_${size.key}")?.apply()
        revision++
    }

    fun font(font: SkFont): String = fonts[font] ?: SkFonts.SYSTEM

    fun setFont(font: SkFont, id: String) {
        fonts[font] = id
        prefs?.edit()?.putString("f_${font.key}", id)?.apply()
        revision++
    }

    fun fontsChanged() { fontRevision++; revision++ }

    /** Remembers [argb] as the colour chosen last: the one-tap boxes above the sliders. */
    fun rememberColor(argb: Int) {
        val next = (listOf(argb) + recentColors.filter { it != argb }).take(RECENT_MAX)
        recentColors = next
        prefs?.edit()?.putString(RECENT, next.joinToString(",") { Integer.toHexString(it) })?.apply()
    }

    fun storeSectionOrder(order: List<String>) {
        sectionOrder = order
        prefs?.edit()?.putString(ORDER, order.joinToString(","))?.apply()
    }

    fun resetSectionOrder() {
        sectionOrder = emptyList()
        prefs?.edit()?.remove(ORDER)?.apply()
    }

    fun setSectionOpen(key: String, open: Boolean) {
        val next = if (open) openSections + key else openSections - key
        openSections = next
        prefs?.edit()?.putString(OPEN, next.joinToString(","))?.apply()
    }

    var language: String
        get() = prefs?.getString(LANGUAGE, "").orEmpty()
        set(v) { prefs?.edit()?.putString(LANGUAGE, v)?.commit() }

    /** Everything back to what a new install shows; the app's language stays. */
    fun resetEverything() {
        val p = prefs ?: return
        val language = language
        // The backup directory stays too: it is a grant of this install, not a look.
        p.edit().clear().putString(LANGUAGE, language).putString(EXPORT_DIR, exportDir).commit()
        load()
    }

    /** The whole page as JSON, for the settings export. */
    fun toJson(): JSONObject = JSONObject().apply {
        val p = prefs ?: return@apply
        // The backup directory is a grant of this install and means nothing on another.
        p.all.forEach { (k, v) -> if (k != EXPORT_DIR && k != DASH_SCREEN && k != DASH_APPS && k != PREVIEW_HEIGHTS && k != CAR_KEY_CODES && k != CAR_KEY_HOLDS && k != EXTRA_CHANNELS && (v is Int || v is String)) put(k, v) }
    }

    /**
     * Takes a page exported by [toJson]. A file is not trusted: only the keys this build knows are
     * read, each with the type it is stored with.
     */
    fun fromJson(json: JSONObject) {
        val p = prefs ?: return
        val e = p.edit()
        SkRole.entries.forEach { r -> "c_${r.key}".let { k -> if (json.has(k)) (json.opt(k) as? Number)?.let { e.putInt(k, it.toInt()) } else e.remove(k) } }
        SkSize.entries.forEach { s -> "s_${s.key}".let { k -> if (json.has(k)) (json.opt(k) as? Number)?.let { e.putInt(k, it.toInt().coerceIn(s.min, s.max)) } else e.remove(k) } }
        SkFont.entries.forEach { f -> "f_${f.key}".let { k -> (json.opt(k) as? String)?.let { e.putString(k, it) } ?: e.remove(k) } }
        BAR_ON_HOME.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        MIC_BUTTON.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        BAR_BELL.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        WHOLE_SCREEN.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        CLOCK_24.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, it.toInt() and SK_CLOCK_ALL) } ?: e.remove(k) }
        CAR_LINK.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        KANJI_CLOCK.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) } ?: e.remove(k) }
        KANJI_LAYOUT.let { k -> (json.opt(k) as? Number)?.let { e.putInt(k, it.toInt().coerceIn(0, SK_KANJI_FORMS - 1)) } ?: e.remove(k) }
        listOf(RECENT, ORDER, OPEN, LANGUAGE).forEach { k -> (json.opt(k) as? String)?.let { e.putString(k, it) } }
        (json.opt(FILTER_LAYOUT) as? String)?.let { e.putString(FILTER_LAYOUT, it) } ?: e.remove(FILTER_LAYOUT)
        // Read and written again: only key codes with named tasks pass.
        (json.opt(CAR_KEY_TASKS) as? String)?.let { SkCarKeys.encode(SkCarKeys.decode(it)) }?.takeIf { it.isNotEmpty() }?.let { e.putString(CAR_KEY_TASKS, it) } ?: e.remove(CAR_KEY_TASKS)
        // Read and written again: only what an arrangement can hold passes.
        (json.opt(DASHBOARD) as? String)?.let { e.putString(DASHBOARD, SkDash.encode(SkDash.decode(it))) } ?: e.remove(DASHBOARD)
        (json.opt(LAYOUTS) as? String)?.let { SkDash.decodeLayouts(it) }?.let { e.putString(LAYOUTS, SkDash.encodeLayouts(it)) } ?: e.remove(LAYOUTS)
        p.all.keys.filter { it.startsWith(FILTER_FLAG) }.forEach { e.remove(it) }
        json.keys().asSequence().filter { it.startsWith(FILTER_FLAG) && it.length < 64 }.forEach { k ->
            (json.opt(k) as? Number)?.let { e.putInt(k, if (it.toInt() != 0) 1 else 0) }
        }
        e.commit()
        load()
        stockClockChanged()
    }
}
