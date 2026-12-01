package vn.amaz.loanremind.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session_state")

class SessionPreferences(private val context: Context) {
    private val statementIdKey = stringPreferencesKey("current_statement_id")
    private val workflowStepKey = stringPreferencesKey("workflow_step")

    val currentStatementId: Flow<String?> = context.sessionDataStore.data.map { it[statementIdKey] }
    val workflowStep: Flow<Int> = context.sessionDataStore.data.map { it[workflowStepKey]?.toIntOrNull() ?: 1 }

    suspend fun save(statementId: String, workflowStep: Int) {
        context.sessionDataStore.edit {
            it[statementIdKey] = statementId
            it[workflowStepKey] = workflowStep.toString()
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
