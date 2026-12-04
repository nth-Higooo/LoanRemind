package vn.amaz.loanremind.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile private var instance: LoanRemindDatabase? = null

    fun get(context: Context): LoanRemindDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, LoanRemindDatabase::class.java, "loan_remind.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
    }
}
