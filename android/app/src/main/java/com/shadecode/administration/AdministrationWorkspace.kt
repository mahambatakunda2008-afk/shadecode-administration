package com.shadecode.administration

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val AdminInk = Color(0xFF111827)
private val AdminMuted = Color(0xFF64748B)
private val AdminAccent = Color(0xFF2563EB)
private val MemberRoles = listOf("student", "teacher", "tutor", "parent", "guardian", "staff", "administrator")

@Composable
fun AdministrationWorkspace(
    session: UserSession,
    institutions: List<InstitutionMembership>,
    onInstitutionCreated: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember { AdminDataRepository(context) }
    val scope = rememberCoroutineScope()
    var selectedInstitutionId by remember { mutableStateOf(institutions.firstOrNull()?.institutionId) }
    val selectedInstitution = institutions.firstOrNull { it.institutionId == selectedInstitutionId }
    val canManage = selectedInstitution?.role == "administrator"
    val canPublish = selectedInstitution?.role == "administrator" || selectedInstitution?.role == "staff"

    var members by remember { mutableStateOf<List<AdminMember>>(emptyList()) }
    var groups by remember { mutableStateOf<List<AdminGroup>>(emptyList()) }
    var announcements by remember { mutableStateOf<List<SchoolAnnouncement>>(emptyList()) }
    var groupMembers by remember { mutableStateOf<List<AdminMember>>(emptyList()) }
    var selectedGroupId by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var directoryQuery by remember { mutableStateOf("") }
    var candidates by remember { mutableStateOf<List<DirectoryCandidate>>(emptyList()) }
    var selectedRole by remember { mutableStateOf("student") }
    var groupName by remember { mutableStateOf("") }
    var groupType by remember { mutableStateOf("class") }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementBody by remember { mutableStateOf("") }
    var newInstitutionName by remember { mutableStateOf("") }
    var newInstitutionType by remember { mutableStateOf("school") }
    var newInstitutionCountry by remember { mutableStateOf("ZW") }

    suspend fun reload(institutionId: String) {
        members = repository.loadMembers(session, institutionId)
        groups = repository.loadGroups(session, institutionId)
        announcements = repository.loadAnnouncements(session, institutionId)
        if (selectedGroupId == null || groups.none { it.id == selectedGroupId }) selectedGroupId = groups.firstOrNull()?.id
    }

    LaunchedEffect(institutions) {
        if (selectedInstitutionId == null && institutions.isNotEmpty()) {
            selectedInstitutionId = institutions.first().institutionId
        }
    }

    LaunchedEffect(session.userId, selectedInstitutionId) {
        val institutionId = selectedInstitutionId
        if (institutionId == null) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        try { reload(institutionId) }
        catch (e: Exception) { error = e.message ?: "Unable to load institution data." }
        finally { loading = false }
    }

    LaunchedEffect(selectedGroupId, selectedInstitutionId) {
        val groupId = selectedGroupId
        if (groupId == null) {
            groupMembers = emptyList()
        } else {
            try { groupMembers = repository.loadGroupMembers(session, groupId) }
            catch (e: Exception) { error = e.message ?: "Unable to load group members." }
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFFF5F7FA)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.Domain, contentDescription = null, tint = AdminAccent, modifier = Modifier.size(30.dp))
                Column(Modifier.weight(1f)) {
                    Text("Administration", color = AdminInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text(selectedInstitution?.name ?: "Shadecode School Platform", color = AdminMuted, fontSize = 12.sp)
                }
                TextButton(onClick = onSignOut) { Text("Sign out") }
            }

            if (institutions.size > 1) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    institutions.forEach { institution ->
                        FilterChip(
                            selected = selectedInstitutionId == institution.institutionId,
                            onClick = { selectedInstitutionId = institution.institutionId },
                            label = { Text(institution.name) }
                        )
                    }
                }
            }

            if (error != null) Text(error!!, color = Color(0xFFB91C1C), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            if (institutions.isEmpty()) {
                Text("Set up your institution", color = AdminInk, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                Text(
                    "Create the school or organisation you administer. Your verified account becomes its first administrator. No payment setup or hosting account is required.",
                    color = AdminMuted, fontSize = 13.sp, lineHeight = 19.sp
                )
                OutlinedTextField(
                    newInstitutionName,
                    { newInstitutionName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Institution name") },
                    singleLine = true
                )
                Text("Institution type", color = AdminInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("school","college","university","polytechnic","training","vocational","tvet","organization").forEach { type ->
                        FilterChip(selected = newInstitutionType == type, onClick = { newInstitutionType = type }, label = { Text(type) })
                    }
                }
                OutlinedTextField(
                    newInstitutionCountry,
                    { newInstitutionCountry = it.uppercase().take(2) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Country code (ISO-2)") },
                    singleLine = true
                )
                Text("Email verification is required. Each account can create one institution.", color = AdminMuted, fontSize = 12.sp)
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                repository.createInstitution(session, newInstitutionName, newInstitutionType, newInstitutionCountry)
                                newInstitutionName = ""
                                onInstitutionCreated()
                            } catch (e: Exception) {
                                error = e.message ?: "Institution could not be created."
                            } finally { busy = false }
                        }
                    },
                    enabled = !busy && newInstitutionName.trim().length >= 2 && newInstitutionCountry.length == 2
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Create institution")
                }
            } else {
                TabRow(selectedTabIndex = tab, modifier = Modifier.padding(top = 12.dp)) {
                    listOf("People", "Groups", "Announcements").forEachIndexed { index, label ->
                        Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
                    }
                }
    
                if (loading) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = AdminAccent)
                        Text("Loading institution", color = AdminMuted, modifier = Modifier.padding(top = 12.dp))
                    }
                } else {
                    when (tab) {
                        0 -> PeopleTab(
                            members = members,
                            query = directoryQuery,
                            onQuery = { directoryQuery = it },
                            candidates = candidates,
                            selectedRole = selectedRole,
                            onRole = { selectedRole = it },
                            canManage = canManage,
                            busy = busy,
                            onSearch = {
                                val id = selectedInstitutionId ?: return@PeopleTab
                                scope.launch {
                                    busy = true
                                    error = null
                                    try { candidates = repository.searchDirectory(session, id, directoryQuery) }
                                    catch (e: Exception) { error = e.message ?: "Directory search failed." }
                                    finally { busy = false }
                                }
                            },
                            onAdd = { candidate ->
                                val id = selectedInstitutionId ?: return@PeopleTab
                                scope.launch {
                                    busy = true
                                    error = null
                                    try {
                                        repository.addInstitutionMember(session, id, candidate.userId, selectedRole)
                                        candidates = candidates.filterNot { it.userId == candidate.userId }
                                        reload(id)
                                    } catch (e: Exception) { error = e.message ?: "Could not add member." }
                                    finally { busy = false }
                                }
                            }
                        )
                        1 -> GroupsTab(
                            groups = groups,
                            selectedGroupId = selectedGroupId,
                            onSelectGroup = { selectedGroupId = it },
                            groupMembers = groupMembers,
                            institutionMembers = members.filter { it.status == "active" && it.role in setOf("student", "teacher", "tutor", "parent", "guardian", "administrator", "staff") },
                            groupName = groupName,
                            onGroupName = { groupName = it },
                            groupType = groupType,
                            onGroupType = { groupType = it },
                            canManage = canManage,
                            busy = busy,
                            onCreateGroup = {
                                val id = selectedInstitutionId ?: return@GroupsTab
                                scope.launch {
                                    busy = true
                                    error = null
                                    try {
                                        val newId = repository.createGroup(session, id, groupName, groupType)
                                        groupName = ""
                                        reload(id)
                                        selectedGroupId = newId
                                    } catch (e: Exception) { error = e.message ?: "Could not create group." }
                                    finally { busy = false }
                                }
                            },
                            onAddToGroup = { member ->
                                val id = selectedInstitutionId ?: return@GroupsTab
                                val groupId = selectedGroupId ?: return@GroupsTab
                                scope.launch {
                                    busy = true
                                    error = null
                                    try {
                                        repository.addGroupMember(session, id, groupId, member)
                                        groupMembers = repository.loadGroupMembers(session, groupId)
                                    } catch (e: Exception) { error = e.message ?: "Could not add member to group." }
                                    finally { busy = false }
                                }
                            }
                        )
                        else -> AnnouncementsAdminTab(
                            announcements = announcements,
                            title = announcementTitle,
                            onTitle = { announcementTitle = it },
                            body = announcementBody,
                            onBody = { announcementBody = it },
                            canPublish = canPublish,
                            busy = busy,
                            onPublish = {
                                val id = selectedInstitutionId ?: return@AnnouncementsAdminTab
                                scope.launch {
                                    busy = true
                                    error = null
                                    try {
                                        repository.publishAnnouncement(session, id, announcementTitle, announcementBody)
                                        announcementTitle = ""
                                        announcementBody = ""
                                        announcements = repository.loadAnnouncements(session, id)
                                    } catch (e: Exception) { error = e.message ?: "Could not publish announcement." }
                                    finally { busy = false }
                                }
                            }
                        )
                    }
                }
                }
            }
        }
    }

@Composable
private fun PeopleTab(
    members: List<AdminMember>,
    query: String,
    onQuery: (String) -> Unit,
    candidates: List<DirectoryCandidate>,
    selectedRole: String,
    onRole: (String) -> Unit,
    canManage: Boolean,
    busy: Boolean,
    onSearch: () -> Unit,
    onAdd: (DirectoryCandidate) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(top = 10.dp)) {
        Text("School members · ${members.size}", color = AdminInk, fontWeight = FontWeight.SemiBold)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            members.forEach { member ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(member.displayName, color = AdminInk, fontWeight = FontWeight.Medium)
                            Text("${member.role} · ${member.status} · ${member.userId.take(8)}", color = AdminMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        if (canManage) {
            Text("Add an existing Shadecode account", color = AdminInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
            OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth(), label = { Text("Search email or name") }, singleLine = true)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MemberRoles.forEach { role ->
                    FilterChip(selected = selectedRole == role, onClick = { onRole(role) }, label = { Text(role) })
                }
            }
            Button(onClick = onSearch, enabled = !busy && query.trim().length >= 3, modifier = Modifier.padding(top = 6.dp)) { Text("Search accounts") }
            candidates.forEach { candidate ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(candidate.displayName, color = AdminInk, fontWeight = FontWeight.Medium)
                            Text(candidate.email, color = AdminMuted, fontSize = 11.sp)
                        }
                        TextButton(onClick = { onAdd(candidate) }, enabled = !busy) { Text("Add") }
                    }
                }
            }
        } else {
            Text("Read-only staff access. An institution administrator manages membership and roles.", color = AdminMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun GroupsTab(
    groups: List<AdminGroup>,
    selectedGroupId: String?,
    onSelectGroup: (String) -> Unit,
    groupMembers: List<AdminMember>,
    institutionMembers: List<AdminMember>,
    groupName: String,
    onGroupName: (String) -> Unit,
    groupType: String,
    onGroupType: (String) -> Unit,
    canManage: Boolean,
    busy: Boolean,
    onCreateGroup: () -> Unit,
    onAddToGroup: (AdminMember) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(top = 10.dp)) {
        if (canManage) {
            OutlinedTextField(groupName, onGroupName, modifier = Modifier.fillMaxWidth(), label = { Text("New class or group name") }, singleLine = true)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("class","department","cohort","course","programme","club","study_group").forEach { type ->
                    FilterChip(selected = groupType == type, onClick = { onGroupType(type) }, label = { Text(type.replace('_',' ')) })
                }
            }
            Button(onClick = onCreateGroup, enabled = !busy && groupName.trim().length >= 2, modifier = Modifier.padding(top = 6.dp)) { Text("Create group") }
        }
        if (groups.isEmpty()) {
            EmptyAdminPanel("No groups created", "Create classes, departments, cohorts or other school groups.")
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                groups.forEach { group ->
                    FilterChip(selected = selectedGroupId == group.id, onClick = { onSelectGroup(group.id) }, label = { Text(group.name) })
                }
            }
            Text("Group members · ${groupMembers.size}", color = AdminInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                groupMembers.forEach { member ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(member.displayName, color = AdminInk, fontWeight = FontWeight.Medium)
                                Text(member.role, color = AdminMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
                if (canManage) {
                    Text("Add existing school members", color = AdminInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                    institutionMembers.filterNot { member -> groupMembers.any { it.userId == member.userId } }.forEach { member ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(member.displayName, color = AdminInk, fontWeight = FontWeight.Medium)
                                    Text(member.role, color = AdminMuted, fontSize = 11.sp)
                                }
                                TextButton(onClick = { onAddToGroup(member) }, enabled = !busy) { Text("Add") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementsAdminTab(
    announcements: List<SchoolAnnouncement>,
    title: String,
    onTitle: (String) -> Unit,
    body: String,
    onBody: (String) -> Unit,
    canPublish: Boolean,
    busy: Boolean,
    onPublish: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(top = 10.dp)) {
        if (canPublish) {
            Text("School-wide announcement", color = AdminInk, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(title, onTitle, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), label = { Text("Title") }, singleLine = true)
            OutlinedTextField(body, onBody, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Message") }, minLines = 3)
            Button(onClick = onPublish, enabled = !busy && title.trim().length >= 3 && body.trim().isNotEmpty() && body.length <= 8000, modifier = Modifier.padding(top = 8.dp)) { Text("Publish to school") }
        }
        Text("Recent announcements", color = AdminInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp, bottom = 8.dp))
        if (announcements.isEmpty()) EmptyAdminPanel("No announcements", "Published school-wide announcements will appear here.")
        else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            announcements.forEach { announcement ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(announcement.title, color = AdminInk, fontWeight = FontWeight.SemiBold)
                        Text(announcement.body, color = AdminMuted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAdminPanel(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = AdminInk, fontWeight = FontWeight.SemiBold)
            Text(description, color = AdminMuted, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}
