package com.shadecode.administration

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.net.URLEncoder

data class SchoolAnnouncement(
    val id: String,
    val groupId: String?,
    val title: String,
    val body: String,
    val priority: String,
    val publishedAt: String?,
    val authorId: String
)

data class AdminMember(
    val userId: String,
    val role: String,
    val status: String,
    val displayName: String,
    val username: String?
)

data class AdminGroup(
    val id: String,
    val parentGroupId: String?,
    val name: String,
    val groupType: String
)

data class DirectoryCandidate(
    val userId: String,
    val email: String,
    val displayName: String,
    val username: String?
)

class AdminDataRepository(context: Context) {
    private val api = SupabaseRepository(context.applicationContext)


    suspend fun createInstitution(session: UserSession, name: String, type: String, countryCode: String): String {
        val raw = api.http(
            "/rest/v1/rpc/create_school_institution",
            "POST",
            JSONObject()
                .put("p_name", name.trim())
                .put("p_institution_type", type)
                .put("p_country_code", if (countryCode.isBlank()) JSONObject.NULL else countryCode.trim().uppercase()),
            BuildConfig.SUPABASE_PUBLISHABLE_KEY
        )
        return JSONTokener(raw).nextValue().toString().trim('"')
    }

    suspend fun loadMembers(session: UserSession, institutionId: String): List<AdminMember> {
        val rows = JSONArray(api.http(
            "/rest/v1/rpc/list_authorized_institution_members",
            "POST", JSONObject().put("p_institution_id", institutionId), session.accessToken
        ))
        return buildList {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                add(AdminMember(
                    userId = row.getString("user_id"),
                    role = row.optString("membership_role"),
                    status = row.optString("status"),
                    displayName = row.optString("display_name", "School member"),
                    username = row.optString("username").takeIf { it.isNotBlank() }
                ))
            }
        }
    }

    suspend fun loadGroups(session: UserSession, institutionId: String): List<AdminGroup> {
        val rows = JSONArray(api.http(
            "/rest/v1/rpc/list_authorized_institution_groups",
            "POST", JSONObject().put("p_institution_id", institutionId), session.accessToken
        ))
        return buildList {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                add(AdminGroup(
                    id = row.getString("id"),
                    parentGroupId = row.optString("parent_group_id").takeIf { it.isNotBlank() },
                    name = row.optString("name"),
                    groupType = row.optString("group_type", "class")
                ))
            }
        }
    }

    suspend fun searchDirectory(session: UserSession, institutionId: String, query: String): List<DirectoryCandidate> {
        val rows = JSONArray(api.http(
            "/rest/v1/rpc/search_institution_user_directory",
            "POST",
            JSONObject().put("p_institution_id", institutionId).put("p_query", query.trim()),
            session.accessToken
        ))
        return buildList {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                add(DirectoryCandidate(
                    userId = row.getString("user_id"),
                    email = row.optString("email"),
                    displayName = row.optString("display_name", "User"),
                    username = row.optString("username").takeIf { it.isNotBlank() }
                ))
            }
        }
    }

    suspend fun addInstitutionMember(
        session: UserSession,
        institutionId: String,
        userId: String,
        role: String
    ) {
        api.http(
            "/rest/v1/rpc/set_institution_member",
            "POST",
            JSONObject()
                .put("p_institution_id", institutionId)
                .put("p_user_id", userId)
                .put("p_membership_role", role)
                .put("p_status", "active"),
            session.accessToken
        )
    }

    suspend fun createGroup(
        session: UserSession,
        institutionId: String,
        name: String,
        groupType: String
    ): String {
        val raw = api.http(
            "/rest/v1/rpc/create_institution_group",
            "POST",
            JSONObject()
                .put("p_institution_id", institutionId)
                .put("p_name", name.trim())
                .put("p_group_type", groupType)
                .put("p_parent_group_id", JSONObject.NULL),
            session.accessToken
        )
        return JSONTokener(raw).nextValue().toString().trim('"')
    }

    suspend fun loadGroupMembers(session: UserSession, groupId: String): List<AdminMember> {
        val rows = JSONArray(api.http(
            "/rest/v1/rpc/list_authorized_group_members",
            "POST", JSONObject().put("p_group_id", groupId), session.accessToken
        ))
        return buildList {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                add(AdminMember(
                    userId = row.getString("user_id"),
                    role = row.optString("membership_role"),
                    status = "active",
                    displayName = row.optString("display_name", "School member"),
                    username = row.optString("username").takeIf { it.isNotBlank() }
                ))
            }
        }
    }

    suspend fun addGroupMember(
        session: UserSession,
        institutionId: String,
        groupId: String,
        member: AdminMember
    ) {
        api.http(
            "/rest/v1/rpc/set_institution_group_member",
            "POST",
            JSONObject()
                .put("p_institution_id", institutionId)
                .put("p_group_id", groupId)
                .put("p_user_id", member.userId)
                .put("p_membership_role", member.role)
                .put("p_status", "active"),
            session.accessToken
        )
    }

    suspend fun loadAnnouncements(session: UserSession, institutionId: String): List<SchoolAnnouncement> {
        val rows = JSONArray(api.http(
            "/rest/v1/rpc/list_authorized_school_announcements",
            "POST", JSONObject().put("p_institution_id", institutionId).put("p_group_id", JSONObject.NULL),
            session.accessToken
        ))
        return buildList {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                add(SchoolAnnouncement(
                    id = row.getString("id"),
                    groupId = row.optString("group_id").takeIf { it.isNotBlank() },
                    title = row.optString("title"),
                    body = row.optString("body"),
                    priority = row.optString("priority", "normal"),
                    publishedAt = row.optString("published_at").takeIf { it.isNotBlank() },
                    authorId = row.optString("author_id")
                ))
            }
        }
    }

    suspend fun publishAnnouncement(
        session: UserSession,
        institutionId: String,
        title: String,
        body: String,
        priority: String = "normal"
    ) {
        api.http(
            "/rest/v1/rpc/publish_school_announcement",
            "POST",
            JSONObject()
                .put("p_institution_id", institutionId)
                .put("p_title", title.trim())
                .put("p_body", body.trim())
                .put("p_group_id", JSONObject.NULL)
                .put("p_priority", priority),
            session.accessToken
        )
    }
}
