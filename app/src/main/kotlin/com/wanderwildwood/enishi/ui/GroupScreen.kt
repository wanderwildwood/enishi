package com.wanderwildwood.enishi.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.text_field.TextFieldMMD
import com.wanderwildwood.enishi.R
import com.wanderwildwood.enishi.data.Group
import com.wanderwildwood.enishi.data.Person
import com.wanderwildwood.enishi.data.search
import kotlinx.coroutines.launch

/**
 * Whether a group may be called [name]: something, and not what another group is already called
 * (two rows reading the same on the Groups tab cannot be told apart). [self] is the group being
 * renamed, which may keep its own name.
 */
internal fun groupNameOk(name: String, groups: List<Group>, self: Long? = null): Boolean {
    val wanted = name.trim()
    return wanted.isNotEmpty() && groups.none { it.id != self && it.title.trim().equals(wanted, ignoreCase = true) }
}

/** Who a group can still take: kept where the group is kept, and not in it already. */
internal fun canJoin(people: List<Person>, keptThere: Set<Long>, members: Set<Long>): List<Person> =
    people.filter { it.id in keptThere && it.id !in members }

/**
 * Names a group: a new one, or one that exists — which can also be deleted from here, on a second
 * tap. The people in a deleted group stay.
 */
@Composable
internal fun GroupNameDialog(
    title: String,
    start: String,
    groups: List<Group>,
    self: Long? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    // The cursor waits after the name, so a rename goes on from its end rather than its start.
    var field by remember { mutableStateOf(TextFieldValue(start, TextRange(start.length))) }
    val name = field.text
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    EInkDialog(onDismiss = onDismiss) {
        ArmedScope {
            Column {
                TextMMD(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                TextFieldMMD(
                    value = field,
                    onValueChange = { field = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    singleLine = true,
                    placeholder = { TextMMD(text = stringResource(R.string.group_name_hint), style = helperStyle()) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                )
                if (name.isNotBlank() && !groupNameOk(name, groups, self)) {
                    TextMMD(text = stringResource(R.string.group_name_taken), style = helperStyle(), modifier = Modifier.padding(top = 6.dp))
                }
                if (onDelete != null) {
                    Spacer(Modifier.height(14.dp))
                    val (armed, press) = rememberArmed(self, onConfirmed = onDelete)
                    FootButton(
                        stringResource(if (armed) R.string.group_delete_armed else R.string.group_delete),
                        Modifier.fillMaxWidth(),
                        onClick = press,
                    )
                }
                Spacer(Modifier.height(14.dp))
                DialogButtons(
                    cancel = stringResource(R.string.group_cancel),
                    confirm = stringResource(R.string.save),
                    onCancel = onDismiss,
                    onConfirm = { onSave(name.trim()) },
                    confirmEnabled = groupNameOk(name, groups, self) && name.trim() != start,
                )
            }
        }
    }
}

/**
 * Everyone in one group, from the Groups tab: the group's name in the bar, with a + to put people
 * in and a pencil to rename or delete it, and its people as the list draws them. A long press on
 * anyone starts choosing several, to take them out of the group; they stay in the address book.
 * Read again whenever the contacts change, so a person put in or taken out elsewhere shows here.
 */
@Composable
fun GroupScreen(model: BookModel, groupId: Long, onBack: () -> Unit, onAdd: () -> Unit, onOpen: (Person) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val group = model.groups.firstOrNull { it.id == groupId }
    var members by remember(groupId) { mutableStateOf<Set<Long>?>(null) }
    // Counted up after a change made here, so the list is read again without waiting to be told.
    var changed by remember { mutableStateOf(0) }
    LaunchedEffect(groupId, model.people, model.groups, changed) {
        members = model.io { it.members(groupId) }.getOrNull() ?: emptySet()
    }
    var chosen by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var naming by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val choosing = chosen.isNotEmpty()
    BackHandler(enabled = choosing) { chosen = emptySet() }
    val state = rememberLazyListState()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            if (choosing) {
                Bar(
                    title = { BarTitle(pluralStringResource(R.plurals.chosen_title, chosen.size, chosen.size)) },
                    navigationIcon = { BarButton(Icons.Close, stringResource(R.string.cd_close)) { chosen = emptySet() } },
                )
            } else {
                Bar(
                    title = { BarTitle(group?.title ?: "") },
                    navigationIcon = { BarButton(Icons.Back, stringResource(R.string.cd_back), onBack) },
                    actions = {
                        if (group != null) {
                            BarButton(Icons.Add, stringResource(R.string.cd_group_add), onAdd)
                            BarButton(Icons.Edit, stringResource(R.string.cd_group_edit), 24.dp) { naming = true }
                        }
                    },
                )
            }
        },
        bottomBar = {
            Column {
                notice?.let { NoticeStrip(it) { notice = null } }
                if (choosing) {
                    HorizontalDividerMMD()
                    FootButton(stringResource(R.string.group_remove), Modifier.fillMaxWidth().padding(10.dp)) {
                        val going = chosen
                        chosen = emptySet()
                        scope.launch {
                            val done = model.io { book -> going.forEach { book.removeFromGroup(groupId, it) } }
                            if (done.isFailure) notice = context.getString(R.string.group_failed)
                            changed++
                            model.refresh()
                        }
                    }
                }
            }
        },
    ) { padding ->
        val body = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface)
        val ids = members ?: return@Scaffold
        val people = model.people.filter { it.id in ids }
        if (people.isEmpty()) Quiet(stringResource(R.string.group_empty), body)
        else PeopleList(
            people = people,
            state = state,
            modifier = body,
            chosen = if (choosing) chosen else null,
            onLongPress = { p -> chosen = toggled(chosen, p.id) },
            onOpen = { p -> if (choosing) chosen = toggled(chosen, p.id) else onOpen(p) },
        )
    }

    if (naming && group != null) {
        GroupNameDialog(
            title = stringResource(R.string.group_edit_title),
            start = group.title,
            groups = model.groups,
            self = group.id,
            onDelete = {
                naming = false
                scope.launch {
                    if (model.io { it.deleteGroup(group.id) }.isSuccess) {
                        model.refresh()
                        onBack()
                    } else notice = context.getString(R.string.group_failed)
                }
            },
            onDismiss = { naming = false },
        ) { name ->
            naming = false
            scope.launch {
                if (model.io { it.renameGroup(group.id, name) }.isFailure) notice = context.getString(R.string.group_failed)
                model.refresh()
            }
        }
    }
}

/**
 * Putting people in a group: everyone who can join and has not, a box beside each, and Add in
 * the bar once someone is ticked. A group belongs to one place contacts are kept, and only
 * people kept there can join it; when that leaves some out, the first line says so. The
 * magnifier opens a line to type part of a name in.
 */
@Composable
fun GroupAddScreen(model: BookModel, groupId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val group = model.groups.firstOrNull { it.id == groupId }
    var able by remember(groupId) { mutableStateOf<List<Person>?>(null) }
    LaunchedEffect(group, model.people) {
        val g = group ?: return@LaunchedEffect
        able = model.io { canJoin(model.people, it.keptIn(g.account), it.members(g.id)) }.getOrNull() ?: emptyList()
    }
    var ticked by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = searching) { searching = false; query = "" }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Bar(
                title = { BarTitle(stringResource(R.string.group_add_title, group?.title ?: "")) },
                navigationIcon = { BarButton(Icons.Close, stringResource(R.string.cd_close), onBack) },
                actions = {
                    BarButton(Icons.Search, stringResource(R.string.cd_search)) { searching = !searching; query = "" }
                    BarWord(stringResource(R.string.group_add), ready = ticked.isNotEmpty()) {
                        val g = group ?: return@BarWord
                        scope.launch {
                            val refused = model.io { it.addToGroup(g, ticked) }.getOrNull()
                            model.refresh()
                            if (refused == null || refused > 0) notice = context.getString(R.string.group_failed) else onBack()
                        }
                    }
                },
            )
        },
        bottomBar = { notice?.let { NoticeStrip(it) { notice = null } } },
    ) { padding ->
        val body = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface)
        val all = able ?: return@Scaffold
        val g = group ?: return@Scaffold
        val leftOut = all.size + g.size < model.people.size
        val only = if (leftOut) stringResource(R.string.group_add_only, Labels.account(context, g.account)) else null
        if (all.isEmpty()) {
            Quiet(only ?: stringResource(R.string.group_add_none), body)
            return@Scaffold
        }
        val shown = remember(query, all, model.findable) { if (query.isBlank()) all else search(query, all, model.findable).map { it.person } }
        Column(body) {
            if (searching) {
                BareField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), hint = stringResource(R.string.cd_search), focusNow = true)
            }
            PeopleList(
                people = shown,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                above = if (only != null && !searching) {
                    { TextMMD(text = only, style = helperStyle(), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) }
                } else null,
                chosen = ticked,
                onOpen = { p -> ticked = toggled(ticked, p.id) },
            )
        }
    }
}
